-- One row = one opening window on one weekday
CREATE TABLE working_hours (
                               id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                               business_id  UUID NOT NULL REFERENCES business(id),
                               day_of_week  INT  NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),  -- 1 = Monday ... 7 = Sunday
                               open_time    TIME NOT NULL,
                               close_time   TIME NOT NULL,
                               CHECK (close_time > open_time)
);

CREATE INDEX idx_working_hours_business ON working_hours(business_id);