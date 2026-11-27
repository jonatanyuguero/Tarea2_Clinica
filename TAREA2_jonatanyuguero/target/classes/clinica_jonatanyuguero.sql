DROP DATABASE IF EXISTS clinica_jonatanyuguero;
CREATE DATABASE clinica_jonatanyuguero CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE clinica_jonatanyuguero;

-- 1. EMPLEADOS Y ESPECIALIZACIÓN
CREATE TABLE empleado (
    id_empleado INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    nif_nie VARCHAR(15) NOT NULL UNIQUE,
    direccion VARCHAR(150) NOT NULL
);

CREATE TABLE secretariado (
    id_empleado INT PRIMARY KEY,
    anios_experiencia INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_sec_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado) ON DELETE CASCADE
);

CREATE TABLE enfermeria (
    id_empleado INT PRIMARY KEY,
    categoria CHAR(1) NOT NULL,
    CONSTRAINT chk_categoria CHECK (categoria IN ('A', 'B', 'C')),
    CONSTRAINT fk_enf_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado) ON DELETE CASCADE
);

CREATE TABLE cirujano (
    id_empleado INT PRIMARY KEY,
    CONSTRAINT fk_cir_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado) ON DELETE CASCADE
);

CREATE TABLE especialidad (
    id_especialidad INT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE cirujano_especialidad (
    id_empleado INT NOT NULL,
    id_especialidad INT NOT NULL,
    PRIMARY KEY (id_empleado, id_especialidad),
    CONSTRAINT fk_ce_cirujano FOREIGN KEY (id_empleado) REFERENCES cirujano(id_empleado) ON DELETE CASCADE,
    CONSTRAINT fk_ce_especialidad FOREIGN KEY (id_especialidad) REFERENCES especialidad(id_especialidad) ON DELETE RESTRICT
);

-- 2. USUARIOS / CREDENCIALES (Admin va en application.properties)
CREATE TABLE usuario (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    perfil ENUM('SECRETARIADO', 'ENFERMERIA', 'CIRUGIA') NOT NULL,
    id_empleado INT NOT NULL UNIQUE,
    CONSTRAINT fk_usuario_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id_empleado) ON DELETE CASCADE
);

-- 3. PACIENTES E HISTORIAL
CREATE TABLE paciente (
    id_paciente INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    direccion VARCHAR(150) NOT NULL,
    nif_nie VARCHAR(15) NOT NULL UNIQUE
);

CREATE TABLE historial (
    num_historia INT AUTO_INCREMENT PRIMARY KEY,
    descripcion TEXT,
    id_paciente INT NOT NULL UNIQUE,
    CONSTRAINT fk_historial_paciente FOREIGN KEY (id_paciente) REFERENCES paciente(id_paciente) ON DELETE CASCADE
);

-- Relación con los IDs de alergias almacenadas en ficheros binarios
CREATE TABLE historial_alergia (
    num_historia INT NOT NULL,
    id_alergia INT NOT NULL,
    PRIMARY KEY (num_historia, id_alergia),
    CONSTRAINT fk_ha_historial FOREIGN KEY (num_historia) REFERENCES historial(num_historia) ON DELETE CASCADE
);

-- 4. TRATAMIENTOS Y CITAS (Esquema completo de la clínica)
CREATE TABLE tratamiento (
    id_tratamiento INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    fecha_inicio DATE NOT NULL,
    consentimiento BOOLEAN NOT NULL DEFAULT FALSE,
    informe_global TEXT,
    id_paciente INT NOT NULL,
    CONSTRAINT fk_trat_paciente FOREIGN KEY (id_paciente) REFERENCES paciente(id_paciente) ON DELETE CASCADE
);

CREATE TABLE cita (
    id_cita INT AUTO_INCREMENT PRIMARY KEY,
    fecha_hora DATETIME NOT NULL,
    anotacion TEXT NOT NULL,
    tipo ENUM('REVISION', 'INTERVENCION') NOT NULL,
    id_tratamiento INT NOT NULL,
    id_enfermero INT NOT NULL,
    CONSTRAINT fk_cita_tratamiento FOREIGN KEY (id_tratamiento) REFERENCES tratamiento(id_tratamiento) ON DELETE CASCADE,
    CONSTRAINT fk_cita_enfermero FOREIGN KEY (id_enfermero) REFERENCES enfermeria(id_empleado)
);

CREATE TABLE intervencion (
    id_cita INT PRIMARY KEY,
    duracion_minutos INT NOT NULL,
    CONSTRAINT fk_int_cita FOREIGN KEY (id_cita) REFERENCES cita(id_cita) ON DELETE CASCADE
);

CREATE TABLE intervencion_cirujano (
    id_cita INT NOT NULL,
    id_cirujano INT NOT NULL,
    PRIMARY KEY (id_cita, id_cirujano),
    CONSTRAINT fk_ic_intervencion FOREIGN KEY (id_cita) REFERENCES intervencion(id_cita) ON DELETE CASCADE,
    CONSTRAINT fk_ic_cirujano FOREIGN KEY (id_cirujano) REFERENCES cirujano(id_empleado)
);

-- DATOS INICIALES: 8 ESPECIALIDADES OFICIALES
INSERT INTO especialidad (id_especialidad, nombre) VALUES
(1, 'Odontología'),
(2, 'Fisioterapia'),
(3, 'Ginecología'),
(4, 'Cirugía plástica'),
(5, 'Digestivo'),
(6, 'Cirugía pediátrica'),
(7, 'Radiología'),
(8, 'Geriatría');

-- DATOS DE PRUEBA (1 Secretariado, 1 Enfermería, 1 Cirugía)
INSERT INTO empleado (nombre_completo, telefono, email, nif_nie, direccion) VALUES
('Luis de Blas', '600111222', 'luis@clinica.es', '11111111A', 'C/ Uría 1, Oviedo'),
('Patricia González', '600333444', 'patri@clinica.es', '22222222B', 'C/ Corrida 5, Gijón'),
('Carlos Mendoza', '600555666', 'carlos@clinica.es', '33333333C', 'Av. Costa 12, Gijón');

INSERT INTO secretariado (id_empleado, anios_experiencia) VALUES (1, 5);
INSERT INTO enfermeria (id_empleado, categoria) VALUES (2, 'A');
INSERT INTO cirujano (id_empleado) VALUES (3);
INSERT INTO cirujano_especialidad (id_empleado, id_especialidad) VALUES (3, 1), (3, 4);

INSERT INTO usuario (nombre_usuario, password, perfil, id_empleado) VALUES
('luisdbb', 'miP@ss', 'SECRETARIADO', 1),
('patrigc', 'patri', 'ENFERMERIA', 2),
('carlosm', 'carlos123', 'CIRUGIA', 3);