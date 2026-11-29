ALTER TABLE habits
    ADD COLUMN pin_position SMALLINT;

ALTER TABLE habits
    ADD CONSTRAINT chk_habits_pin_position
        CHECK (pin_position IN (1, 2));

CREATE UNIQUE INDEX uq_habits_user_pin_position
    ON habits (user_id, pin_position)
    WHERE pin_position IS NOT NULL;