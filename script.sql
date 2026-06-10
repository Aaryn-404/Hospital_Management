
CREATE DATABASE IF NOT EXISTS hospital_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hospital_db;
CREATE TABLE usuarios (
    id VARCHAR(50) PRIMARY KEY,
    clave VARCHAR(100) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    tipo ENUM('ADMIN', 'MEDICO', 'FARMACEUTA') NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE medicos (
    id VARCHAR(50) PRIMARY KEY,
    especialidad VARCHAR(200) NOT NULL,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);
CREATE TABLE farmaceuticos (
    id VARCHAR(50) PRIMARY KEY,
    activo BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (id) REFERENCES usuarios(id) ON DELETE CASCADE
);
CREATE TABLE pacientes (
    id VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE medicamentos (
    codigo VARCHAR(50) PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    presentacion VARCHAR(200) NOT NULL
);
CREATE TABLE recetas (
    id VARCHAR(50) PRIMARY KEY,
    fecha_confeccion DATE NOT NULL,
    fecha_retiro DATE NOT NULL,
    medico_id VARCHAR(50) NOT NULL,
    paciente_id VARCHAR(50) NOT NULL,
    estado ENUM('CONFECCIONADA', 'PROCESO', 'LISTA', 'ENTREGADA') NOT NULL,
    FOREIGN KEY (medico_id) REFERENCES usuarios(id),
    FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
);
CREATE TABLE items_receta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    receta_id VARCHAR(50) NOT NULL,
    medicamento_codigo VARCHAR(50) NOT NULL,
    cantidad INT NOT NULL,
    indicaciones TEXT NOT NULL,
    duracion_tratamiento INT NOT NULL,
    FOREIGN KEY (receta_id) REFERENCES recetas(id) ON DELETE CASCADE,
    FOREIGN KEY (medicamento_codigo) REFERENCES medicamentos(codigo)
);
CREATE TABLE mensajes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    remitente_id VARCHAR(50) NOT NULL,
    destinatario_id VARCHAR(50) NOT NULL,
    mensaje TEXT NOT NULL,
    fecha_envio TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    leido BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (remitente_id) REFERENCES usuarios(id),
    FOREIGN KEY (destinatario_id) REFERENCES usuarios(id)
);
INSERT INTO usuarios (id, clave, nombre, tipo) VALUES
('admin', 'admin', 'Administrador Principal', 'ADMIN'),
('med001', 'med001', 'Dr. Juan Pérez', 'MEDICO'),
('med002', 'med002', 'Dra. María García', 'MEDICO'),
('med003', 'med003', 'Dr. Carlos López', 'MEDICO'),
('farm001', 'farm001', 'Lic. Ana Martínez', 'FARMACEUTA'),
('farm002', 'farm002', 'Lic. Pedro Rodríguez', 'FARMACEUTA');
INSERT INTO medicos (id, especialidad) VALUES
('med001', 'Cardiología'),
('med002', 'Pediatría'),
('med003', 'Traumatología');
INSERT INTO farmaceuticos (id) VALUES
('farm001'),
('farm002');
INSERT INTO pacientes (id, nombre, fecha_nacimiento, telefono) VALUES
('pac001', 'Roberto Sánchez', '1980-05-15', '8888-9999'),
('pac002', 'Laura Mendoza', '1992-08-22', '7777-6666'),
('pac003', 'Carlos Rojas', '1975-03-10', '5555-4444');
INSERT INTO medicamentos (codigo, nombre, presentacion) VALUES
('MED001', 'Acetaminofén', 'Tabletas 500mg'),
('MED002', 'Ibuprofeno', 'Tabletas 400mg');