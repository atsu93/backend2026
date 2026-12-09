CREATE TABLE profile_watched_media (
    profile_id VARCHAR(36) NOT NULL,
    media_id VARCHAR(36) NOT NULL,
    PRIMARY KEY (profile_id, media_id),
    CONSTRAINT fk_watched_profile
        FOREIGN KEY (profile_id) REFERENCES profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_watched_media
        FOREIGN KEY (media_id) REFERENCES media_items (id) ON DELETE CASCADE
);