"""Hindi Voice Receptionist: Sarvam STT → Gemini (with booking tools) → Sarvam TTS

Run:  uv run bot.py   then open http://localhost:7860/client
"""

import asyncio
import os

from pipecat.frames.frames import EndFrame, FunctionCallResultProperties, TTSSpeakFrame
from pipecat.processors.aggregators.llm_response_universal import (
    LLMContextAggregatorPair,
    LLMUserAggregatorParams,
)
from dotenv import load_dotenv
from loguru import logger
from pipecat.frames.frames import LLMRunFrame
from pipecat.pipeline.pipeline import Pipeline
from pipecat.pipeline.worker import PipelineWorker
from pipecat.processors.aggregators.llm_context import LLMContext
from pipecat.processors.aggregators.llm_response_universal import (
    LLMContextAggregatorPair,
)
from pipecat.runner.types import RunnerArguments
from pipecat.runner.utils import create_transport
from pipecat.services.google.llm import GoogleLLMService
from pipecat.services.llm_service import FunctionCallParams
from pipecat.services.sarvam.stt import SarvamSTTService
from pipecat.services.sarvam.tts import SarvamTTSService
from pipecat.transcriptions.language import Language
from pipecat.transports.base_transport import BaseTransport
from pipecat.workers.runner import WorkerRunner

import backend
from prompt import build_system_prompt

load_dotenv(override=True)


# ---------- Tools (same 4 as chat.py, but async) ----------


def _wrap(result):
    # Gemini wants an object as a tool result, not a bare list
    return {"result": result} if isinstance(result, list) else result


async def check_availability(params: FunctionCallParams, date: str, service_id: str):
    """Get free appointment slots for a service on a date.

    Args:
        date: Date in YYYY-MM-DD format, e.g. 2026-12-21.
        service_id: The service_id from the services list.
    """
    logger.info(f"[tool] check_availability {date}")
    result = await asyncio.to_thread(backend.get_availability, date, service_id)
    await params.result_callback(_wrap(result))


async def book_appointment(
    params: FunctionCallParams,
    service_id: str,
    starts_at: str,
    customer_name: str,
    customer_phone: str,
):
    """Book an appointment. Only call after the caller clearly said yes to the read-back.

    Args:
        service_id: The service_id from the services list.
        starts_at: Exact 'start' value returned by check_availability.
        customer_name: Caller's name.
        customer_phone: Caller's phone number with country code, e.g. +919876543210.
    """
    logger.info(f"[tool] book_appointment {starts_at} {customer_name}")
    result = await asyncio.to_thread(
        backend.book, service_id, starts_at, customer_name, customer_phone
    )
    await params.result_callback(_wrap(result))


async def find_my_appointments(params: FunctionCallParams, customer_phone: str):
    """Find the caller's upcoming appointments by phone number.

    Args:
        customer_phone: Phone number with country code, e.g. +919876543210.
    """
    logger.info(f"[tool] find_my_appointments {customer_phone}")
    result = await asyncio.to_thread(backend.find_by_phone, customer_phone)
    await params.result_callback(_wrap(result))


async def cancel_appointment(params: FunctionCallParams, appointment_id: str):
    """Cancel an appointment. Only call after the caller clearly confirmed.

    Args:
        appointment_id: The id from find_my_appointments.
    """
    logger.info(f"[tool] cancel_appointment {appointment_id}")
    result = await asyncio.to_thread(backend.cancel, appointment_id)
    await params.result_callback(_wrap(result))


# ---------- The call ----------


async def run_bot(transport: BaseTransport, runner_args: RunnerArguments) -> None:
    logger.info("Starting bot")

    # Load shop info once, when the call starts
    ctx = await asyncio.to_thread(backend.get_context)
    if "error" in ctx:
        logger.error(f"Backend error: {ctx}. Is Spring Boot running?")
        return

    # Ears: Hindi speech → text
    stt = SarvamSTTService(
        api_key=os.environ["SARVAM_API_KEY"],
        settings=SarvamSTTService.Settings(model="saaras:v4", language=Language.HI_IN),
    )

    # Mouth: text → Hindi speech (Kavya)
    tts = SarvamTTSService(
        api_key=os.environ["SARVAM_API_KEY"],
        settings=SarvamTTSService.Settings(
            model="bulbul:v3",
            voice="kavya",
            language=Language.HI,
            pace=1.1,
        ),
    )

    # Brain: Gemini with our Hindi receptionist prompt
    llm = GoogleLLMService(
        api_key=os.environ["GOOGLE_API_KEY"],
        settings=GoogleLLMService.Settings(
            model=os.getenv("GEMINI_MODEL") or "gemini-flash-latest",
            system_instruction=build_system_prompt(ctx),
        ),
    )

    # # The conversation memory, plus the tools Gemini may call
    # context = LLMContext(
    #     tools=[
    #         check_availability,
    #         book_appointment,
    #         find_my_appointments,
    #         cancel_appointment,
    #         end_call,
    #     ],
    # )
    # user_aggregator, assistant_aggregator = LLMContextAggregatorPair(context)

    # # ---- Silence handling: caller hasn't spoken for a while ----
    # async def handle_user_idle(processor, retry_count) -> bool:
    #     if retry_count == 1:
    #         await processor.push_frame(TTSSpeakFrame("हैलो? आप सुन पा रहे हैं?"))
    #         return True  # True = keep watching
    #     if retry_count == 2:
    #         await processor.push_frame(
    #             TTSSpeakFrame("जी, आपकी आवाज़ नहीं आ रही है। एक बार फिर से बोलिए?")
    #         )
    #         return True
    #     # 3rd time: say goodbye and hang up
    #     await processor.push_frame(
    #         TTSSpeakFrame(
    #             "लगता है आवाज़ नहीं आ रही। आप बाद में call कर लीजिए, धन्यवाद।"
    #         )
    #     )
    #     await worker.queue_frames([EndFrame()])
    #     return False  # False = stop watching

    # The conversation memory. end_call is added later, once it exists.
    context = LLMContext(
        tools=[
            check_availability,
            book_appointment,
            find_my_appointments,
            cancel_appointment,
        ],
    )

    # The user aggregator now also watches for silence (8 seconds)
    user_aggregator, assistant_aggregator = LLMContextAggregatorPair(
        context,
        user_params=LLMUserAggregatorParams(user_idle_timeout=8.0),
    )

    # ---- Silence handling ----
    idle_count = 0  # how many times in a row the caller was silent

    @user_aggregator.event_handler("on_user_turn_idle")
    async def on_user_turn_idle(aggregator):
        nonlocal idle_count
        idle_count += 1
        if idle_count == 1:
            await worker.queue_frames([TTSSpeakFrame("हैलो? आप सुन पा रहे हैं?")])
        elif idle_count == 2:
            await worker.queue_frames(
                [TTSSpeakFrame("जी, आपकी आवाज़ नहीं आ रही है। एक बार फिर से बोलिए?")]
            )
        else:
            await worker.queue_frames(
                [
                    TTSSpeakFrame(
                        "लगता है आवाज़ नहीं आ रही। आप बाद में call कर लीजिए, धन्यवाद।"
                    ),
                    EndFrame(),
                ]
            )

    @user_aggregator.event_handler("on_user_turn_started")
    async def on_user_turn_started(aggregator, *args):
        nonlocal idle_count
        idle_count = 0  # caller spoke, so reset the counter

    # user_idle = UserIdleProcessor(callback=handle_user_idle, timeout=8.0)

    # The conveyor belt
    pipeline = Pipeline(
        [
            transport.input(),  # 🎤 audio in from the browser
            stt,  # 👂 Hindi speech → text
            user_aggregator,  # add what the caller said to the conversation
            llm,  # 🧠 Gemini decides what to say / which tool to call
            tts,  # 👄 text → Kavya's voice
            transport.output(),  # 🔊 audio out to the browser
            assistant_aggregator,  # add what Kavya said to the conversation
        ]
    )

    worker = PipelineWorker(pipeline, observers=[])

    async def end_call(params: FunctionCallParams, goodbye_message: str):
        """End the phone call. Use when the caller has nothing else to ask, or says bye.

        Args:
            goodbye_message: The last line to say, in Hindi, e.g. "धन्यवाद, आपका दिन शुभ हो!"
        """
        logger.info("[tool] end_call")
        await params.result_callback(
            {"status": "ending"},
            properties=FunctionCallResultProperties(
                run_llm=False
            ),  # don't generate another reply
        )
        await params.llm.push_frame(TTSSpeakFrame(goodbye_message))
        await worker.queue_frames([EndFrame()])

    context.set_tools(
        [
            check_availability,
            book_appointment,
            find_my_appointments,
            cancel_appointment,
            end_call,
        ]
    )

    runner = WorkerRunner(handle_sigint=runner_args.handle_sigint)
    await runner.add_workers(worker)

    @worker.rtvi.event_handler("on_client_ready")
    async def on_client_ready(rtvi):
        # The call has started: make her greet first
        context.add_message(
            {"role": "developer", "content": "Call शुरू हुई है। Greeting बोलो।"}
        )
        await worker.queue_frames([LLMRunFrame()])

    @transport.event_handler("on_client_connected")
    async def on_client_connected(transport, client):
        logger.info("Client connected")

    @transport.event_handler("on_client_disconnected")
    async def on_client_disconnected(transport, client):
        logger.info("Client disconnected")
        await runner.cancel()

    await runner.run()


async def bot(runner_args: RunnerArguments):
    """Main bot entry point."""
    transport = await create_transport(runner_args)
    await run_bot(transport, runner_args)


if __name__ == "__main__":
    from pipecat.runner.run import main

    main()
