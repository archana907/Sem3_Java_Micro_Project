-- Hospital Management System - MySQL 8 script
-- WARNING: re-running this script deletes and recreates the whole database.

DROP DATABASE IF EXISTS hospital_management;
CREATE DATABASE hospital_management CHARACTER SET utf8mb4;
USE hospital_management;

CREATE TABLE admin (
    admin_id  INT AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(50)  NOT NULL UNIQUE,
    password  VARCHAR(64)  NOT NULL,          -- SHA-256 hash
    full_name VARCHAR(100) NOT NULL
);

CREATE TABLE patients (
    patient_id      INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    age             INT          NOT NULL,
    gender          VARCHAR(10)  NOT NULL,
    phone           VARCHAR(15)  NOT NULL,
    address         VARCHAR(255) NOT NULL,
    medical_history TEXT,
    registered_on   DATE DEFAULT (CURRENT_DATE)
);

CREATE TABLE doctors (
    doctor_id      INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    phone          VARCHAR(15)  NOT NULL,
    availability   ENUM('Available','Unavailable') NOT NULL DEFAULT 'Available'
);

CREATE TABLE appointments (
    appointment_id   INT AUTO_INCREMENT PRIMARY KEY,
    patient_id       INT  NOT NULL,
    doctor_id        INT  NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status           ENUM('Booked','Cancelled') NOT NULL DEFAULT 'Booked',
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id)  REFERENCES doctors(doctor_id)   ON DELETE CASCADE
);

CREATE TABLE medical_records (
    record_id         INT AUTO_INCREMENT PRIMARY KEY,
    patient_id        INT  NOT NULL,
    diagnosis         VARCHAR(255) NOT NULL,
    medicines         VARCHAR(255),
    treatment         VARCHAR(255),
    consultation_date DATE NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE
);

CREATE TABLE bills (
    bill_id             INT AUTO_INCREMENT PRIMARY KEY,
    patient_id          INT NOT NULL,
    consultation_charge DECIMAL(10,2) NOT NULL DEFAULT 0,
    medicine_charge     DECIMAL(10,2) NOT NULL DEFAULT 0,
    other_charge        DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_amount        DECIMAL(10,2) NOT NULL,
    payment_status      ENUM('Paid','Unpaid') NOT NULL DEFAULT 'Unpaid',
    bill_date           DATE NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE
);

-- ---------- Sample data ----------
-- Default admin: username = admin, password = admin123
INSERT INTO admin (username, password, full_name)
VALUES ('admin', SHA2('admin123', 256), 'System Administrator');

INSERT INTO patients (name, age, gender, phone, address, medical_history) VALUES
('Rahul Sharma', 34, 'Male',   '9876543210', '12 MG Road, Bengaluru',   'Diabetes type 2'),
('Priya Nair',   28, 'Female', '9123456780', '45 Beach Road, Chennai',  'Asthma'),
('Amit Verma',   52, 'Male',   '9988776655', '8 Park Street, Kolkata',  'Hypertension'),
('Sneha Reddy',  19, 'Female', '9001122334', '21 Lake View, Hyderabad', 'None'),
('Karan Singh',  41, 'Male',   '9812345670', '3 Civil Lines, Delhi',    'Allergic to penicillin');

INSERT INTO doctors (name, specialization, phone, availability) VALUES
('Dr. Anjali Mehta', 'Cardiology',       '9000000001', 'Available'),
('Dr. Suresh Kumar', 'General Medicine', '9000000002', 'Available'),
('Dr. Farah Khan',   'Pediatrics',       '9000000003', 'Unavailable'),
('Dr. Rohan Das',    'Orthopedics',      '9000000004', 'Available');

INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES
(1, 2, '2026-12-01', '10:00:00', 'Booked'),
(2, 1, '2026-12-02', '11:30:00', 'Booked'),
(3, 1, '2026-11-20', '09:00:00', 'Cancelled');

INSERT INTO medical_records (patient_id, diagnosis, medicines, treatment, consultation_date) VALUES
(1, 'High blood sugar',  'Metformin 500mg',      'Diet control and exercise',  '2026-11-10'),
(2, 'Seasonal asthma',   'Salbutamol inhaler',   'Avoid dust, follow-up in 2 weeks', '2026-11-12'),
(3, 'Hypertension',      'Amlodipine 5mg',       'Low-salt diet',              '2026-11-15');

INSERT INTO bills (patient_id, consultation_charge, medicine_charge, other_charge, total_amount, payment_status, bill_date) VALUES
(1, 500.00, 350.00, 100.00, 950.00,  'Paid',   '2026-11-10'),
(2, 600.00, 420.00,   0.00, 1020.00, 'Unpaid', '2026-11-12');
