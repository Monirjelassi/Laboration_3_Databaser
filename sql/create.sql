DROP DATABASE IF EXISTS gymdb;
CREATE DATABASE gymdb;
USE gymdb;

CREATE TABLE instructor
(
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    phone VARCHAR(20)  NOT NULL
);

CREATE TABLE workout_class
(
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    weekday       VARCHAR(10)  NOT NULL,
    start_time    TIME         NOT NULL,
    max_spots     INT          NOT NULL,
    instructor_id INT          NOT NULL,
    CONSTRAINT chk_max_spots CHECK (max_spots > 0),
    CONSTRAINT fk_class_instructor FOREIGN KEY (instructor_id) REFERENCES instructor (id)
);

INSERT INTO instructor (name, phone)
VALUES ('Henok Goitom', '070-111 11 11'),
       ('John Guidetti', '070-222 22 22');

INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id)
VALUES ('Yoga', 'MONDAY', '18:00:00', 15, 1),
       ('Zumba', 'MONDAY', '19:00:00', 25, 1),
       ('Spinning', 'TUESDAY', '07:00:00', 20, 1),
       ('Yoga', 'WEDNESDAY', '17:30:00', 15, 1);
