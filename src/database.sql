CREATE DATABASE IF NOT EXISTS javafixer_db;
USE javafixer_db;

CREATE TABLE IF NOT EXISTS error_solutions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    error_name VARCHAR(255) UNIQUE NOT NULL,
    solution_text TEXT NOT NULL
);

DELETE FROM error_solutions;

INSERT INTO error_solutions (error_name, solution_text) VALUES
('ArrayIndexOutOfBoundsException', 'Cause: array index wrong. Fix: check i < array.length'),
('NullReferenceException', 'Cause: object is null. Fix: create with new keyword and check if (obj != null)');
