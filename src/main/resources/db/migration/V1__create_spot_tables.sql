CREATE TABLE spots (
    id UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(2000),
    status VARCHAR(32) NOT NULL,
    audience VARCHAR(32) NOT NULL,
    author_id UUID NOT NULL,
    venue_id UUID NOT NULL,
    starts_at TIMESTAMP WITH TIME ZONE NOT NULL,
    ends_at TIMESTAMP WITH TIME ZONE NOT NULL,
    time_zone VARCHAR(64) NOT NULL,
    capacity INTEGER NOT NULL CHECK (capacity BETWEEN 2 AND 20),
    confirmed_count INTEGER NOT NULL DEFAULT 0 CHECK (confirmed_count >= 0 AND confirmed_count <= capacity),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_spot_status_start ON spots (status, starts_at, id);
CREATE INDEX idx_spot_venue_start ON spots (venue_id, starts_at);
CREATE INDEX idx_spot_author_start ON spots (author_id, starts_at);

CREATE TABLE spot_activities (
    spot_id UUID NOT NULL REFERENCES spots(id),
    activity_id UUID NOT NULL,
    PRIMARY KEY (spot_id, activity_id)
);

CREATE INDEX idx_spot_activity ON spot_activities (activity_id, spot_id);

CREATE TABLE spot_participants (
    id UUID PRIMARY KEY,
    spot_id UUID NOT NULL REFERENCES spots(id),
    user_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL,
    confirmed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uk_spot_participant UNIQUE (spot_id, user_id)
);
