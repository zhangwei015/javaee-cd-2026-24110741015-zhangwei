CREATE TABLE IF NOT EXISTS sys_user (
                                        id INT AUTO_INCREMENT PRIMARY KEY,
                                        username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL
    );

CREATE TABLE IF NOT EXISTS coach (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     user_id INT,
                                     license_type VARCHAR(10),
    years_of_experience INT
    );

CREATE TABLE IF NOT EXISTS appointment (
                                           id INT AUTO_INCREMENT PRIMARY KEY,
                                           student_id INT,
                                           coach_id INT,
                                           appoint_date VARCHAR(20),
    time_slot VARCHAR(20),
    status VARCHAR(20)
    );