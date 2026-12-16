DROP DATABASE IF EXISTS sendero_control;
CREATE DATABASE sendero_control CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sendero_control;

CREATE TABLE visitante (
    rut             VARCHAR(10)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT pk_visitante PRIMARY KEY (rut)
) ENGINE = InnoDB;

CREATE TABLE permiso (
    codigo            VARCHAR(7)                                   NOT NULL,
    zona              ENUM('PRINCIPIANTE', 'INTERMEDIA', 'PROFESIONAL') NOT NULL,
    fecha_ingreso     DATE                                         NOT NULL,
    cantidad_personas TINYINT UNSIGNED                             NOT NULL,
    guardaparque      VARCHAR(80)                                  NOT NULL,
    turno             ENUM('MANANA', 'TARDE')                      NOT NULL,
    estado            ENUM('REGISTRADO', 'EN_SENDERO', 'RETORNADO') NOT NULL DEFAULT 'REGISTRADO',
    rut_visitante     VARCHAR(10)                                  NOT NULL,
    CONSTRAINT pk_permiso PRIMARY KEY (codigo),
    INDEX idx_permiso_visitante (rut_visitante),
    INDEX idx_permiso_zona_estado (zona, estado),
    CONSTRAINT fk_permiso_visitante FOREIGN KEY (rut_visitante)
        REFERENCES visitante (rut) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE permiso_principiante (
    codigo         VARCHAR(7)            NOT NULL,
    duracion_horas TINYINT UNSIGNED      NOT NULL,
    dificultad     ENUM('BAJA', 'MEDIA') NOT NULL,
    CONSTRAINT pk_permiso_principiante PRIMARY KEY (codigo),
    CONSTRAINT fk_principiante_permiso FOREIGN KEY (codigo)
        REFERENCES permiso (codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE permiso_intermedio (
    codigo          VARCHAR(7)             NOT NULL,
    noches          TINYINT UNSIGNED       NOT NULL,
    camping         ENUM('A', 'B', 'C')    NOT NULL,
    equipo_revisado TINYINT(1)             NOT NULL DEFAULT 0,
    CONSTRAINT pk_permiso_intermedio PRIMARY KEY (codigo),
    CONSTRAINT fk_intermedio_permiso FOREIGN KEY (codigo)
        REFERENCES permiso (codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE permiso_profesional (
    codigo           VARCHAR(7) NOT NULL,
    dias_expedicion  TINYINT UNSIGNED NOT NULL,
    guia_certificado TINYINT(1) NOT NULL,
    equipo_revisado  TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT pk_permiso_profesional PRIMARY KEY (codigo),
    CONSTRAINT fk_profesional_permiso FOREIGN KEY (codigo)
        REFERENCES permiso (codigo) ON DELETE CASCADE
) ENGINE = InnoDB;

CREATE TABLE recaudacion (
    id               TINYINT UNSIGNED NOT NULL,
    valor_eliminados BIGINT UNSIGNED  NOT NULL DEFAULT 0,
    CONSTRAINT pk_recaudacion PRIMARY KEY (id)
) ENGINE = InnoDB;

INSERT INTO recaudacion (id, valor_eliminados) VALUES (1, 0);

INSERT INTO visitante (rut, nombre_completo, telefono) VALUES
('15234876-2', 'Camila Fuentes Rojas', '912345678'),
('18765432-7', 'Diego Araya Muñoz', '987654321'),
('20456789-1', 'Valentina Soto Pérez', '934567812'),
('12987654-9', 'Tomás Herrera Vidal', '956781234'),
('17345120-2', 'Josefa Navarro Lagos', '945612378');

INSERT INTO permiso (codigo, zona, fecha_ingreso, cantidad_personas, guardaparque, turno, estado, rut_visitante) VALUES
('ED-0001', 'PRINCIPIANTE', CURDATE(), 4, 'Ricardo Molina', 'MANANA', 'EN_SENDERO', '15234876-2'),
('ED-0002', 'PRINCIPIANTE', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 2, 'Ricardo Molina', 'TARDE', 'REGISTRADO', '20456789-1'),
('ED-0003', 'PRINCIPIANTE', CURDATE(), 6, 'Paula Cifuentes', 'MANANA', 'RETORNADO', '17345120-2'),
('ED-0004', 'PRINCIPIANTE', DATE_ADD(CURDATE(), INTERVAL 10 DAY), 3, 'Paula Cifuentes', 'TARDE', 'REGISTRADO', '15234876-2'),
('C-0001', 'INTERMEDIA', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 3, 'Paula Cifuentes', 'MANANA', 'REGISTRADO', '18765432-7'),
('C-0002', 'INTERMEDIA', CURDATE(), 5, 'Ricardo Molina', 'TARDE', 'EN_SENDERO', '15234876-2'),
('AP-0001', 'PROFESIONAL', DATE_ADD(CURDATE(), INTERVAL 15 DAY), 2, 'Paula Cifuentes', 'MANANA', 'REGISTRADO', '12987654-9'),
('AP-0002', 'PROFESIONAL', CURDATE(), 3, 'Ricardo Molina', 'MANANA', 'EN_SENDERO', '18765432-7');

INSERT INTO permiso_principiante (codigo, duracion_horas, dificultad) VALUES
('ED-0001', 3, 'BAJA'),
('ED-0002', 6, 'MEDIA'),
('ED-0003', 2, 'BAJA'),
('ED-0004', 4, 'MEDIA');

INSERT INTO permiso_intermedio (codigo, noches, camping, equipo_revisado) VALUES
('C-0001', 2, 'B', 0),
('C-0002', 1, 'A', 1);

INSERT INTO permiso_profesional (codigo, dias_expedicion, guia_certificado, equipo_revisado) VALUES
('AP-0001', 4, 0, 0),
('AP-0002', 2, 1, 1);
