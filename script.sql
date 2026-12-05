-- ============================================================
-- Clínica Santa María - Base de datos (MySQL)
-- OJO: esta versión reemplaza el esquema anterior (agrega la
-- tabla PERSONA). Si ya tenías la base, ejecuta primero:
--     DROP DATABASE IF EXISTS clinica;
-- ============================================================
CREATE DATABASE IF NOT EXISTS clinica CHARACTER SET utf8mb4;
USE clinica;

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL,                  -- ADMIN, RECEPCIONISTA
    estado BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE especialidad (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

-- Datos personales UNA sola vez. Una persona puede ser médico, paciente o ambos.
CREATE TABLE persona (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni VARCHAR(8) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(9),
    email VARCHAR(100)
);

CREATE TABLE medico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    persona_id INT NOT NULL UNIQUE,            -- 1 persona = como máximo 1 registro de médico
    cmp VARCHAR(9) NOT NULL UNIQUE,
    especialidad_id INT NOT NULL,
    capacidad_diaria INT NOT NULL DEFAULT 8,   -- máximo de citas por día
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_capacidad CHECK (capacidad_diaria BETWEEN 1 AND 40),
    FOREIGN KEY (persona_id) REFERENCES persona(id),
    FOREIGN KEY (especialidad_id) REFERENCES especialidad(id)
);

CREATE TABLE paciente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    persona_id INT NOT NULL UNIQUE,            -- 1 persona = como máximo 1 registro de paciente
    fecha_nacimiento DATE,
    direccion VARCHAR(150),
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (persona_id) REFERENCES persona(id)
);

CREATE TABLE horario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    medico_id INT NOT NULL,
    dia_semana TINYINT NOT NULL,               -- 1=Lunes ... 7=Domingo
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    FOREIGN KEY (medico_id) REFERENCES medico(id)
);

CREATE TABLE cita (
    id INT AUTO_INCREMENT PRIMARY KEY,
    paciente_id INT NOT NULL,
    medico_id INT NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    observaciones VARCHAR(255),
    estado VARCHAR(15) NOT NULL DEFAULT 'PROGRAMADA',  -- PROGRAMADA, ATENDIDA, CANCELADA
    FOREIGN KEY (paciente_id) REFERENCES paciente(id),
    FOREIGN KEY (medico_id) REFERENCES medico(id)
);

-- Datos iniciales (la contraseña se cifra sola en el primer login)
INSERT INTO usuario (username, password, nombre, rol) VALUES
    ('admin', 'admin123', 'Administrador', 'ADMIN'),
    ('recep01', 'recep123', 'Recepcionista', 'RECEPCIONISTA');

INSERT INTO especialidad (nombre) VALUES
    ('Medicina General'), ('Pediatría'), ('Cardiología'),
    ('Dermatología'), ('Ginecología');
