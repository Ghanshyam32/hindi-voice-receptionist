-- One row = one thing a business offers (haircut, checkup, etc.)
CREATE TABLE service_item (
                              id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              business_id   UUID         NOT NULL REFERENCES business(id),
                              name          VARCHAR(100) NOT NULL,
                              name_hi       VARCHAR(100),
                              duration_min  INT          NOT NULL CHECK (duration_min > 0),
                              price_inr     INT          NOT NULL CHECK (price_inr >= 0),
                              active        BOOLEAN      NOT NULL DEFAULT true,
                              created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Makes "find all services of this business" fast
CREATE INDEX idx_service_item_business ON service_item(business_id);