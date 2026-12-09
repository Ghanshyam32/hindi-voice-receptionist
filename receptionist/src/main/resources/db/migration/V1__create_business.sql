-- One row = one shop/clinic that uses our receptionist
CREATE TABLE business (
                          id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                          name        VARCHAR(150) NOT NULL,
                          phone       VARCHAR(20)  NOT NULL,
                          address     TEXT,
                          timezone    VARCHAR(50)  NOT NULL DEFAULT 'Asia/Kolkata',
                          created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);