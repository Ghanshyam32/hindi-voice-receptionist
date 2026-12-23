-- One row = one owner login, linked to one business
CREATE TABLE owner_user (
                            id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                            business_id    UUID         NOT NULL REFERENCES business(id),
                            email          VARCHAR(150) NOT NULL UNIQUE,
                            password_hash  VARCHAR(100) NOT NULL,
                            created_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);