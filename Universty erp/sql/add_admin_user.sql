-- Add admin user to auth_db
USE auth_db;

INSERT INTO users (username, password_hash, role, status) 
VALUES ('admin', '65536:K7tJRIH/Vy1k5dmXFXjjWQ==:ZW6Q1a4jypYgVyubI6pj+UjlpiBTTY5vveVY8is0dRI=', 'ADMIN', 'ACTIVE');

-- Login credentials:
-- Username: admin
-- Password: Harshit@1108
