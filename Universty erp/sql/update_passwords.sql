-- Update user passwords with correct hash for 'admin123'
USE auth_db;

UPDATE users SET password_hash = '65536:o762EglHu3PsggAlotLnfQ==:C8MAFi7Oo6ohPIJEAEhDuWUHn4AAt54LM+BFPwV2GzA=' WHERE username = 'admin';
UPDATE users SET password_hash = '65536:o762EglHu3PsggAlotLnfQ==:C8MAFi7Oo6ohPIJEAEhDuWUHn4AAt54LM+BFPwV2GzA=' WHERE username = 'teacher1';
UPDATE users SET password_hash = '65536:o762EglHu3PsggAlotLnfQ==:C8MAFi7Oo6ohPIJEAEhDuWUHn4AAt54LM+BFPwV2GzA=' WHERE username = 'student1';

SELECT user_id, username, role FROM users;
