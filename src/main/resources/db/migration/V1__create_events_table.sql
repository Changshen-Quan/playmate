CREATE TABLE events
(
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        title VARCHAR(255) NOT NULL,
                        category VARCHAR(255) NOT NULL,
                        location VARCHAR(255) NOT NULL,
                        capacity INT NOT NULL CHECK (capacity > 0)
);