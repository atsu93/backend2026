CREATE TABLE profiles (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    age INT NOT NULL,
    subscription_type VARCHAR(32) NOT NULL,
    balance DOUBLE PRECISION NOT NULL
);

CREATE TABLE media_items (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    age_rating VARCHAR(16) NOT NULL,
    is_premium BOOLEAN NOT NULL,
    views_count INT NOT NULL
);