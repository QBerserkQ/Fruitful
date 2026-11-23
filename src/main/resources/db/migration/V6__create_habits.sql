CREATE TABLE habits (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT       NOT NULL REFERENCES users (id),
    title           VARCHAR(100) NOT NULL,
    description     VARCHAR(500),
    source_post_id  BIGINT       REFERENCES posts (id) ON DELETE SET NULL,
    archived_at     TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_habits_user_active ON habits (user_id) WHERE archived_at IS NULL;

CREATE TABLE habit_check_ins (
    id          BIGSERIAL PRIMARY KEY,
    habit_id    BIGINT      NOT NULL REFERENCES habits (id) ON DELETE CASCADE,
    check_date  DATE        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_habit_check_in UNIQUE (habit_id, check_date)
);