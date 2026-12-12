-- Needed for the "no double booking" rule below
CREATE EXTENSION IF NOT EXISTS btree_gist;

-- One row = one person who booked at a business
CREATE TABLE customer (
                          id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          business_id  UUID         NOT NULL REFERENCES business(id),
                          name         VARCHAR(100) NOT NULL,
                          phone        VARCHAR(20)  NOT NULL,
                          created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
                          UNIQUE (business_id, phone)      -- same phone = same customer (per business)
);

-- One row = one booking
CREATE TABLE appointment (
                             id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                             business_id      UUID        NOT NULL REFERENCES business(id),
                             service_item_id  UUID        NOT NULL REFERENCES service_item(id),
                             customer_id      UUID        NOT NULL REFERENCES customer(id),
                             starts_at        TIMESTAMPTZ NOT NULL,
                             ends_at          TIMESTAMPTZ NOT NULL,
                             status           VARCHAR(20) NOT NULL DEFAULT 'BOOKED'
                                 CHECK (status IN ('BOOKED', 'CANCELLED', 'COMPLETED', 'NO_SHOW')),
                             created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
                             CHECK (ends_at > starts_at),

    -- THE important line: two BOOKED appointments of the same business can never overlap
                             CONSTRAINT no_double_booking EXCLUDE USING gist (
        business_id WITH =,
        tstzrange(starts_at, ends_at) WITH &&
    ) WHERE (status = 'BOOKED')
);

CREATE INDEX idx_appointment_business_time ON appointment(business_id, starts_at);