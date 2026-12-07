CREATE TABLE IF NOT EXISTS courses (code TEXT PRIMARY KEY, title TEXT, credit INTEGER);
CREATE TABLE IF NOT EXISTS lecturers (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT);
INSERT INTO courses (code, title, credit) VALUES ('CS101', 'Intro to Computer Science', 3);
INSERT INTO courses (code, title, credit) VALUES ('CS102', 'Data Structures', 4);
INSERT INTO lecturers (name) VALUES ('Dr. Smith');
INSERT INTO lecturers (name) VALUES ('Prof. Johnson');
