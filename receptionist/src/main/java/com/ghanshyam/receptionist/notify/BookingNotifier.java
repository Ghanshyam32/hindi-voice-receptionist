package com.ghanshyam.receptionist.notify;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class BookingNotifier {

    private static final Logger log = LoggerFactory.getLogger(BookingNotifier.class);

    private final WhatsAppClient whatsApp;
    private final WhatsAppProperties props;

    public BookingNotifier(WhatsAppClient whatsApp, WhatsAppProperties props) {
        this.whatsApp = whatsApp;
        this.props = props;
    }

    @Async   // run in the background: booking doesn't wait for WhatsApp
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)   // only if the booking was really saved
    public void onBooked(AppointmentBookedEvent e) {
        if (!props.enabled()) {
            return;
        }
        try {
            String response = whatsApp.sendTemplate(
                    toWhatsAppNumber(e.customerPhone()),
                    List.of(
                            e.customerName(),                                 // {{1}}
                            e.businessName(),                                 // {{2}}
                            e.serviceName(),                                  // {{3}}
                            HindiDateTime.format(e.startsAt(), e.timezone())  // {{4}}
                    ));
            log.info("WhatsApp confirmation sent to {}: {}", e.customerPhone(), response);
        } catch (Exception ex) {
            // Never let WhatsApp problems break booking; just record them
            log.error("WhatsApp confirmation failed for {}: {}", e.customerPhone(), ex.getMessage());
        }
    }

    /** "+91 98765-43210" or "9876543210" → "919876543210" (the format Meta wants) */
    static String toWhatsAppNumber(String phone) {
        String digits = phone.replaceAll("\\D", "");      // keep digits only
        return digits.length() == 10 ? "91" + digits : digits;
    }
}