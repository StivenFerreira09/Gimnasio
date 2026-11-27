-- Sistema de Gestion de Gimnasio
-- DDL compatible con MySQL 8.0.16 o superior.
-- Base de datos compartida por los microservicios: cada microservicio
-- escribe solo en sus propias tablas (documento de base de datos, seccion 33).
-- Orden: (1) 19 tablas por niveles, (2) 6 triggers, (3) datos semilla.

CREATE DATABASE IF NOT EXISTS gimnasio
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE gimnasio;

-- ============================================================
-- Nivel 1: tablas raiz
-- ============================================================

CREATE TABLE rol (
    id_rol BIGINT AUTO_INCREMENT,
    nombre ENUM('Administrador', 'Recepcionista', 'Entrenador', 'Cliente') NOT NULL,
    descripcion VARCHAR(255) NULL,
    CONSTRAINT pk_rol PRIMARY KEY (id_rol),
    CONSTRAINT uq_rol_nombre UNIQUE (nombre)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE permiso (
    id_permiso BIGINT AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NULL,
    CONSTRAINT pk_permiso PRIMARY KEY (id_permiso),
    CONSTRAINT uq_permiso_nombre UNIQUE (nombre)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE tipo_membresia (
    id_tipo_membresia BIGINT AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    duracion INT NOT NULL,
    unidad_duracion ENUM('Dias', 'Meses') NOT NULL,
    CONSTRAINT pk_tipo_membresia PRIMARY KEY (id_tipo_membresia),
    CONSTRAINT uq_tipo_membresia_nombre UNIQUE (nombre),
    CONSTRAINT chk_tipo_membresia_precio CHECK (precio >= 0),
    CONSTRAINT chk_tipo_membresia_duracion CHECK (duracion > 0)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE beneficio (
    id_beneficio BIGINT AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NULL,
    estado ENUM('Activo', 'Inactivo') NOT NULL DEFAULT 'Activo',
    CONSTRAINT pk_beneficio PRIMARY KEY (id_beneficio),
    CONSTRAINT uq_beneficio_nombre UNIQUE (nombre)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE actividad (
    id_actividad BIGINT AUTO_INCREMENT,
    nombre_actividad VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    capacidad_maxima INT NOT NULL,
    estado ENUM('Activa', 'Inactiva') NOT NULL DEFAULT 'Activa',
    CONSTRAINT pk_actividad PRIMARY KEY (id_actividad),
    CONSTRAINT chk_actividad_capacidad CHECK (capacidad_maxima > 0)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE espacio (
    id_espacio BIGINT AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    capacidad INT NOT NULL,
    CONSTRAINT pk_espacio PRIMARY KEY (id_espacio),
    CONSTRAINT chk_espacio_capacidad CHECK (capacidad > 0)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE configuracion (
    id_configuracion BIGINT NOT NULL,
    dias_aviso_vencimiento INT NOT NULL,
    CONSTRAINT pk_configuracion PRIMARY KEY (id_configuracion),
    CONSTRAINT chk_configuracion_unica CHECK (id_configuracion = 1),
    CONSTRAINT chk_configuracion_dias CHECK (dias_aviso_vencimiento >= 1)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ============================================================
-- Nivel 2: seguridad y relaciones entre catalogos
-- ============================================================

CREATE TABLE rol_permiso (
    id_rol BIGINT NOT NULL,
    id_permiso BIGINT NOT NULL,
    CONSTRAINT pk_rol_permiso PRIMARY KEY (id_rol, id_permiso),
    CONSTRAINT fk_rol_permiso_rol
        FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_rol_permiso_permiso
        FOREIGN KEY (id_permiso) REFERENCES permiso (id_permiso)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- El correo identifica la cuenta para iniciar sesion (RN-51).
-- contrasena queda NULL hasta que el usuario la crea con el enlace (RN-56).
CREATE TABLE usuario (
    id_usuario BIGINT AUTO_INCREMENT,
    id_rol BIGINT NOT NULL,
    correo VARCHAR(150) NOT NULL,
    contrasena VARCHAR(255) NULL,
    nombre VARCHAR(150) NOT NULL,
    documento VARCHAR(20) NOT NULL,
    telefono VARCHAR(20) NULL,
    estado ENUM('Activo', 'Inactivo') NOT NULL DEFAULT 'Activo',
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT uq_usuario_documento UNIQUE (documento),
    CONSTRAINT fk_usuario_rol
        FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_usuario_nombre (nombre)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE tipo_membresia_actividad (
    id_tipo_membresia BIGINT NOT NULL,
    id_actividad BIGINT NOT NULL,
    limite INT NULL,
    periodo_limite ENUM('Semana', 'Mes', 'Vigencia') NULL,
    CONSTRAINT pk_tipo_membresia_actividad
        PRIMARY KEY (id_tipo_membresia, id_actividad),
    CONSTRAINT chk_tma_limite_periodo CHECK (
        (limite IS NULL AND periodo_limite IS NULL)
        OR (limite IS NOT NULL AND periodo_limite IS NOT NULL)
    ),
    CONSTRAINT chk_tma_limite_positivo CHECK (limite IS NULL OR limite > 0),
    CONSTRAINT fk_tma_tipo_membresia
        FOREIGN KEY (id_tipo_membresia)
        REFERENCES tipo_membresia (id_tipo_membresia)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tma_actividad
        FOREIGN KEY (id_actividad) REFERENCES actividad (id_actividad)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE tipo_membresia_beneficio (
    id_tipo_membresia BIGINT NOT NULL,
    id_beneficio BIGINT NOT NULL,
    cantidad VARCHAR(50) NULL,
    CONSTRAINT pk_tipo_membresia_beneficio
        PRIMARY KEY (id_tipo_membresia, id_beneficio),
    CONSTRAINT fk_tmb_tipo_membresia
        FOREIGN KEY (id_tipo_membresia)
        REFERENCES tipo_membresia (id_tipo_membresia)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_tmb_beneficio
        FOREIGN KEY (id_beneficio) REFERENCES beneficio (id_beneficio)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ============================================================
-- Nivel 3: subtipos de usuario y tokens de contrasena
-- ============================================================

CREATE TABLE cliente (
    id_usuario BIGINT NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id_usuario),
    CONSTRAINT fk_cliente_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE entrenador (
    id_usuario BIGINT NOT NULL,
    CONSTRAINT pk_entrenador PRIMARY KEY (id_usuario),
    CONSTRAINT fk_entrenador_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- Enlace de creacion de contrasena (RN-56) y codigo de recuperacion (RN-53).
-- Solo se guarda el hash del valor, nunca el valor en claro (RNF-11).
CREATE TABLE token_contrasena (
    id_token BIGINT AUTO_INCREMENT,
    id_usuario BIGINT NOT NULL,
    tipo ENUM('Creacion', 'Recuperacion') NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    fecha_expiracion DATETIME NOT NULL,
    intentos_fallidos INT NOT NULL DEFAULT 0,
    fecha_uso DATETIME NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_token_contrasena PRIMARY KEY (id_token),
    CONSTRAINT chk_token_intentos CHECK (intentos_fallidos BETWEEN 0 AND 3),
    CONSTRAINT fk_token_contrasena_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_token_contrasena_hash (token_hash)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ============================================================
-- Nivel 4: operacion principal
-- ============================================================

CREATE TABLE horario_entrenador (
    id_horario_entrenador BIGINT AUTO_INCREMENT,
    id_entrenador BIGINT NOT NULL,
    dia_semana ENUM(
        'Lunes', 'Martes', 'Miercoles', 'Jueves',
        'Viernes', 'Sabado', 'Domingo'
    ) NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    CONSTRAINT pk_horario_entrenador PRIMARY KEY (id_horario_entrenador),
    CONSTRAINT chk_horario_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT fk_horario_entrenador_entrenador
        FOREIGN KEY (id_entrenador) REFERENCES entrenador (id_usuario)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_horario_entrenador_dia (id_entrenador, dia_semana)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE membresia (
    id_membresia BIGINT AUTO_INCREMENT,
    id_cliente BIGINT NOT NULL,
    id_tipo_membresia BIGINT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_vencimiento DATE NOT NULL,
    estado ENUM('Activa', 'Vencida', 'Reemplazada') NOT NULL DEFAULT 'Activa',
    CONSTRAINT pk_membresia PRIMARY KEY (id_membresia),
    CONSTRAINT chk_membresia_fechas CHECK (fecha_vencimiento > fecha_inicio),
    CONSTRAINT fk_membresia_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente (id_usuario)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_membresia_tipo_membresia
        FOREIGN KEY (id_tipo_membresia)
        REFERENCES tipo_membresia (id_tipo_membresia)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_membresia_estado_vencimiento (estado, fecha_vencimiento)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE programacion (
    id_programacion BIGINT AUTO_INCREMENT,
    id_actividad BIGINT NOT NULL,
    id_espacio BIGINT NOT NULL,
    id_entrenador BIGINT NOT NULL,
    dia_semana ENUM(
        'Lunes', 'Martes', 'Miercoles', 'Jueves',
        'Viernes', 'Sabado', 'Domingo'
    ) NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    estado ENUM('Programada', 'Cancelada') NOT NULL DEFAULT 'Programada',
    CONSTRAINT pk_programacion PRIMARY KEY (id_programacion),
    CONSTRAINT chk_programacion_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT fk_programacion_actividad
        FOREIGN KEY (id_actividad) REFERENCES actividad (id_actividad)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_programacion_espacio
        FOREIGN KEY (id_espacio) REFERENCES espacio (id_espacio)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_programacion_entrenador
        FOREIGN KEY (id_entrenador) REFERENCES entrenador (id_usuario)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_programacion_espacio_dia
        (id_espacio, dia_semana, hora_inicio),
    INDEX idx_programacion_entrenador_dia
        (id_entrenador, dia_semana, hora_inicio)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ============================================================
-- Nivel 5: inscripciones y avisos de vencimiento
-- ============================================================

CREATE TABLE inscripcion (
    id_inscripcion BIGINT AUTO_INCREMENT,
    id_cliente BIGINT NOT NULL,
    id_programacion BIGINT NOT NULL,
    fecha_inscripcion DATE NOT NULL,
    estado ENUM('Activa', 'Cancelada') NOT NULL DEFAULT 'Activa',
    CONSTRAINT pk_inscripcion PRIMARY KEY (id_inscripcion),
    CONSTRAINT fk_inscripcion_cliente
        FOREIGN KEY (id_cliente) REFERENCES cliente (id_usuario)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_inscripcion_programacion
        FOREIGN KEY (id_programacion) REFERENCES programacion (id_programacion)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_inscripcion_programacion_estado (id_programacion, estado),
    INDEX idx_inscripcion_cliente_estado_fecha
        (id_cliente, estado, fecha_inscripcion)
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- Un solo aviso de vencimiento por membresia (RN-58).
CREATE TABLE aviso_vencimiento (
    id_aviso BIGINT AUTO_INCREMENT,
    id_membresia BIGINT NOT NULL,
    fecha_envio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_aviso_vencimiento PRIMARY KEY (id_aviso),
    CONSTRAINT uq_aviso_vencimiento_membresia UNIQUE (id_membresia),
    CONSTRAINT fk_aviso_vencimiento_membresia
        FOREIGN KEY (id_membresia) REFERENCES membresia (id_membresia)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

-- ============================================================
-- Triggers
-- ============================================================

DELIMITER $$

-- Correspondencia rol <-> subtipo (RN-31), seccion 25.

CREATE TRIGGER trg_cliente_bi
BEFORE INSERT ON cliente
FOR EACH ROW
BEGIN
    DECLARE v_rol VARCHAR(20);

    SELECT r.nombre
      INTO v_rol
      FROM usuario u
      JOIN rol r ON r.id_rol = u.id_rol
     WHERE u.id_usuario = NEW.id_usuario;

    IF v_rol IS NULL OR v_rol <> 'Cliente' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Solo un usuario con rol Cliente puede estar en cliente (RN-31)';
    END IF;
END$$

CREATE TRIGGER trg_entrenador_bi
BEFORE INSERT ON entrenador
FOR EACH ROW
BEGIN
    DECLARE v_rol VARCHAR(20);

    SELECT r.nombre
      INTO v_rol
      FROM usuario u
      JOIN rol r ON r.id_rol = u.id_rol
     WHERE u.id_usuario = NEW.id_usuario;

    IF v_rol IS NULL OR v_rol <> 'Entrenador' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Solo un usuario con rol Entrenador puede estar en entrenador (RN-31)';
    END IF;
END$$

CREATE TRIGGER trg_usuario_ai
AFTER INSERT ON usuario
FOR EACH ROW
BEGIN
    DECLARE v_rol VARCHAR(20);

    SELECT nombre INTO v_rol FROM rol WHERE id_rol = NEW.id_rol;

    IF v_rol = 'Cliente' THEN
        INSERT INTO cliente (id_usuario) VALUES (NEW.id_usuario);
    ELSEIF v_rol = 'Entrenador' THEN
        INSERT INTO entrenador (id_usuario) VALUES (NEW.id_usuario);
    END IF;
END$$

CREATE TRIGGER trg_usuario_au
AFTER UPDATE ON usuario
FOR EACH ROW
BEGIN
    DECLARE v_rol VARCHAR(20);

    IF NEW.id_rol <> OLD.id_rol THEN
        -- Si el subtipo anterior tiene historial, las FK RESTRICT
        -- hacen fallar el DELETE y se revierte todo el cambio de rol.
        DELETE FROM cliente WHERE id_usuario = OLD.id_usuario;
        DELETE FROM entrenador WHERE id_usuario = OLD.id_usuario;

        SELECT nombre INTO v_rol FROM rol WHERE id_rol = NEW.id_rol;

        IF v_rol = 'Cliente' THEN
            INSERT INTO cliente (id_usuario) VALUES (NEW.id_usuario);
        ELSEIF v_rol = 'Entrenador' THEN
            INSERT INTO entrenador (id_usuario) VALUES (NEW.id_usuario);
        END IF;
    END IF;
END$$

-- Unicidad condicional (RN-38, RN-42), seccion 29.3.

CREATE TRIGGER trg_membresia_bi
BEFORE INSERT ON membresia
FOR EACH ROW
BEGIN
    DECLARE v_cliente BIGINT;
    DECLARE v_vigentes INT;

    IF NEW.estado <> 'Reemplazada' THEN
        SELECT id_usuario
          INTO v_cliente
          FROM cliente
         WHERE id_usuario = NEW.id_cliente
           FOR UPDATE;

        SELECT COUNT(*)
          INTO v_vigentes
          FROM membresia
         WHERE id_cliente = NEW.id_cliente
           AND estado <> 'Reemplazada';

        IF v_vigentes > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El cliente ya tiene una membresia no reemplazada (RN-38)';
        END IF;
    END IF;
END$$

CREATE TRIGGER trg_inscripcion_bi
BEFORE INSERT ON inscripcion
FOR EACH ROW
BEGIN
    DECLARE v_cliente BIGINT;
    DECLARE v_activas INT;

    IF NEW.estado = 'Activa' THEN
        SELECT id_usuario
          INTO v_cliente
          FROM cliente
         WHERE id_usuario = NEW.id_cliente
           FOR UPDATE;

        SELECT COUNT(*)
          INTO v_activas
          FROM inscripcion
         WHERE id_cliente = NEW.id_cliente
           AND id_programacion = NEW.id_programacion
           AND estado = 'Activa';

        IF v_activas > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'El cliente ya tiene una inscripcion activa en esta programacion (RN-42)';
        END IF;
    END IF;
END$$

DELIMITER ;

-- ============================================================
-- Datos semilla (seccion 31)
-- ============================================================

INSERT INTO rol (nombre, descripcion) VALUES
    ('Administrador', 'Administra y supervisa todo el sistema'),
    ('Recepcionista', 'Opera clientes, membresias y consultas del dia a dia'),
    ('Entrenador', 'Consulta sus actividades programadas y horarios'),
    ('Cliente', 'Consulta su membresia y gestiona sus inscripciones');

-- 34 permisos: uno por funcionalidad de negocio.
INSERT INTO permiso (nombre, descripcion) VALUES
    ('CLIENTE_REGISTRAR', 'Registrar clientes (RF-01)'),
    ('CLIENTE_CONSULTAR', 'Consultar el listado y el detalle de clientes (RF-02)'),
    ('CLIENTE_BUSCAR', 'Buscar clientes por nombre o documento (RF-03)'),
    ('CLIENTE_EDITAR', 'Editar los datos de un cliente (RF-04)'),
    ('CLIENTE_CAMBIAR_ESTADO', 'Activar o desactivar un cliente (RF-05)'),
    ('MEMBRESIA_CONSULTAR_CLIENTE', 'Consultar la membresía de un cliente (el cliente solo la propia, RN-36) (RF-06)'),
    ('TIPO_MEMBRESIA_CREAR', 'Crear tipos de membresía (RF-07)'),
    ('TIPO_MEMBRESIA_CONSULTAR', 'Consultar el catálogo de membresías (RF-08)'),
    ('MEMBRESIA_ASIGNAR', 'Asignar una membresía a un cliente (RF-09)'),
    ('MEMBRESIA_CONSULTAR_ESTADO', 'Consultar membresías activas, vencidas y próximas a vencer (RF-10)'),
    ('MEMBRESIA_RENOVAR', 'Renovar la membresía de un cliente (RF-11)'),
    ('BENEFICIO_GESTIONAR', 'Gestionar el catálogo de beneficios (RF-29)'),
    ('TIPO_MEMBRESIA_CONFIGURAR', 'Configurar actividades y beneficios de un tipo de membresía (RF-30)'),
    ('PROGRAMACION_CREAR', 'Programar una actividad (RF-12)'),
    ('PROGRAMACION_ASIGNAR_ENTRENADOR', 'Asignar o cambiar el entrenador de una programación (RF-13)'),
    ('PROGRAMACION_CONSULTAR', 'Consultar las actividades programadas disponibles (RF-14)'),
    ('INSCRIPCION_CREAR', 'Inscribirse en una actividad programada (RF-15)'),
    ('INSCRIPCION_CANCELAR', 'Cancelar la propia inscripción (RF-16)'),
    ('INSCRIPCION_CONSULTAR_PROGRAMACION', 'Consultar los clientes inscritos en una programación (RF-17)'),
    ('AGENDA_ENTRENADOR_CONSULTAR', 'Consultar las programaciones y horarios propios del entrenador (RF-18)'),
    ('INSCRIPCION_CONSULTAR_PROPIAS', 'Consultar las propias inscripciones (RF-19)'),
    ('ACTIVIDAD_GESTIONAR', 'Gestionar el catálogo de actividades (RF-31)'),
    ('ESPACIO_GESTIONAR', 'Gestionar los espacios del gimnasio (RF-32)'),
    ('PROGRAMACION_CANCELAR', 'Cancelar una actividad programada (RF-33)'),
    ('ENTRENADOR_REGISTRAR', 'Registrar entrenadores (RF-20)'),
    ('ENTRENADOR_EDITAR', 'Editar la información de un entrenador (RF-21)'),
    ('ENTRENADOR_CONSULTAR', 'Consultar entrenadores y su detalle (RF-22)'),
    ('ENTRENADOR_CONSULTAR_ASIGNADO', 'Consultar el entrenador asignado a una programación (RF-23)'),
    ('HORARIO_ENTRENADOR_DEFINIR', 'Definir el horario fijo de un entrenador (RF-34)'),
    ('ENTRENADOR_CAMBIAR_ESTADO', 'Activar o desactivar un entrenador (RF-35)'),
    ('DASHBOARD_CONSULTAR', 'Consultar el panel de control (RF-24)'),
    ('CONFIGURACION_AVISO_VENCIMIENTO', 'Configurar los días de aviso de vencimiento (RF-36)'),
    ('ROL_PERMISO_ADMINISTRAR', 'Asignar roles a usuarios y configurar los permisos de cada rol (RF-37)'),
    ('USUARIO_ADMINISTRATIVO_REGISTRAR', 'Registrar usuarios Administrador o Recepcionista (RF-39)');

-- Asignacion inicial: 52 filas (Administrador 30, Recepcionista 15, Entrenador 1, Cliente 6).
INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
  FROM rol r
  JOIN permiso p ON p.nombre IN (
      'CLIENTE_REGISTRAR',
      'CLIENTE_CONSULTAR',
      'CLIENTE_BUSCAR',
      'CLIENTE_EDITAR',
      'CLIENTE_CAMBIAR_ESTADO',
      'MEMBRESIA_CONSULTAR_CLIENTE',
      'TIPO_MEMBRESIA_CREAR',
      'TIPO_MEMBRESIA_CONSULTAR',
      'MEMBRESIA_ASIGNAR',
      'MEMBRESIA_CONSULTAR_ESTADO',
      'MEMBRESIA_RENOVAR',
      'BENEFICIO_GESTIONAR',
      'TIPO_MEMBRESIA_CONFIGURAR',
      'PROGRAMACION_CREAR',
      'PROGRAMACION_ASIGNAR_ENTRENADOR',
      'PROGRAMACION_CONSULTAR',
      'INSCRIPCION_CONSULTAR_PROGRAMACION',
      'ACTIVIDAD_GESTIONAR',
      'ESPACIO_GESTIONAR',
      'PROGRAMACION_CANCELAR',
      'ENTRENADOR_REGISTRAR',
      'ENTRENADOR_EDITAR',
      'ENTRENADOR_CONSULTAR',
      'ENTRENADOR_CONSULTAR_ASIGNADO',
      'HORARIO_ENTRENADOR_DEFINIR',
      'ENTRENADOR_CAMBIAR_ESTADO',
      'DASHBOARD_CONSULTAR',
      'CONFIGURACION_AVISO_VENCIMIENTO',
      'ROL_PERMISO_ADMINISTRAR',
      'USUARIO_ADMINISTRATIVO_REGISTRAR'
  )
 WHERE r.nombre = 'Administrador';

INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
  FROM rol r
  JOIN permiso p ON p.nombre IN (
      'CLIENTE_REGISTRAR',
      'CLIENTE_CONSULTAR',
      'CLIENTE_BUSCAR',
      'CLIENTE_EDITAR',
      'MEMBRESIA_CONSULTAR_CLIENTE',
      'TIPO_MEMBRESIA_CONSULTAR',
      'MEMBRESIA_ASIGNAR',
      'MEMBRESIA_CONSULTAR_ESTADO',
      'MEMBRESIA_RENOVAR',
      'PROGRAMACION_CONSULTAR',
      'INSCRIPCION_CONSULTAR_PROGRAMACION',
      'ENTRENADOR_REGISTRAR',
      'ENTRENADOR_CONSULTAR',
      'ENTRENADOR_CONSULTAR_ASIGNADO',
      'HORARIO_ENTRENADOR_DEFINIR'
  )
 WHERE r.nombre = 'Recepcionista';

INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
  FROM rol r
  JOIN permiso p ON p.nombre IN (
      'AGENDA_ENTRENADOR_CONSULTAR'
  )
 WHERE r.nombre = 'Entrenador';

INSERT INTO rol_permiso (id_rol, id_permiso)
SELECT r.id_rol, p.id_permiso
  FROM rol r
  JOIN permiso p ON p.nombre IN (
      'MEMBRESIA_CONSULTAR_CLIENTE',
      'PROGRAMACION_CONSULTAR',
      'INSCRIPCION_CREAR',
      'INSCRIPCION_CANCELAR',
      'INSCRIPCION_CONSULTAR_PROPIAS',
      'ENTRENADOR_CONSULTAR_ASIGNADO'
  )
 WHERE r.nombre = 'Cliente';

-- Dias de aviso de vencimiento: sugerencia inicial (RN-49, RN-54).
INSERT INTO configuracion (id_configuracion, dias_aviso_vencimiento) VALUES (1, 7);

-- Primer administrador (RES-11). Es la unica cuenta que se crea con contrasena.
-- Reemplace los valores entre < > y quite los comentarios. La contrasena debe
-- ser el hash generado por el backend (bcrypt o Argon2), nunca texto plano (RNF-01).
-- INSERT INTO usuario (id_rol, correo, contrasena, nombre, documento)
-- SELECT id_rol, '<correo_del_administrador>', '<hash_generado_por_el_backend>',
--        'Administrador inicial', '<documento>'
--   FROM rol WHERE nombre = 'Administrador';