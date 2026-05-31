CREATE TABLE users (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name        VARCHAR(100) NOT NULL,
    email            VARCHAR(255) UNIQUE NOT NULL,
    password_hash    VARCHAR(255) NOT NULL,
    sport            VARCHAR(50)  NOT NULL,
    position         VARCHAR(100) NOT NULL,
    experience_level VARCHAR(20)  NOT NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_experience_level CHECK (experience_level IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED'))
);

CREATE TABLE sessions (
    id               UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id          UUID           NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    image_url        VARCHAR(500)   NOT NULL,
    overall_score    NUMERIC(3, 1)  NOT NULL CHECK (overall_score >= 0 AND overall_score <= 10),
    strengths        JSONB          NOT NULL,
    areas_to_improve JSONB          NOT NULL,
    priority_fix     TEXT           NOT NULL,
    drill_suggestion TEXT           NOT NULL,
    confidence_level VARCHAR(10)    NOT NULL,
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_confidence_level CHECK (confidence_level IN ('LOW', 'MEDIUM', 'HIGH'))
);

CREATE INDEX idx_sessions_user_id_created ON sessions (user_id, created_at DESC);
