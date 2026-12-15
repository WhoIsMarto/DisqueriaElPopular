SET NAMES utf8mb4;
USE disqueria;

CREATE TABLE IF NOT EXISTS cliente (
    rut              VARCHAR(10)  NOT NULL,
    nombre_completo  VARCHAR(100) NOT NULL,
    telefono         CHAR(9)      NOT NULL,
    PRIMARY KEY (rut),
    CONSTRAINT chk_cliente_nombre   CHECK (CHAR_LENGTH(TRIM(nombre_completo)) >= 3),
    CONSTRAINT chk_cliente_telefono CHECK (CHAR_LENGTH(telefono) = 9)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS lanzamiento (
    codigo        CHAR(6)      NOT NULL,
    tipo          VARCHAR(15)  NOT NULL,
    titulo        VARCHAR(100) NOT NULL,
    artista       VARCHAR(100) NOT NULL,
    anio_edicion  SMALLINT     NOT NULL,
    unidades      INT          NOT NULL,
    estado        VARCHAR(15)  NOT NULL DEFAULT 'Disponible',
    rut_cliente   VARCHAR(10)  NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_lanzamiento_cliente   FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT chk_lanzamiento_tipo     CHECK (tipo IN ('Vinilo', 'CD', 'Formato digital')),
    CONSTRAINT chk_lanzamiento_titulo   CHECK (CHAR_LENGTH(TRIM(titulo)) >= 1),
    CONSTRAINT chk_lanzamiento_artista  CHECK (CHAR_LENGTH(TRIM(artista)) >= 1),
    CONSTRAINT chk_lanzamiento_anio     CHECK (anio_edicion BETWEEN 1950 AND 2100),
    CONSTRAINT chk_lanzamiento_unidades CHECK (unidades BETWEEN 0 AND 9999),
    CONSTRAINT chk_lanzamiento_estado   CHECK (estado IN ('Disponible', 'Arrendado', 'En revisión', 'Dado de baja'))
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS vinilo (
    codigo            CHAR(6)      NOT NULL,
    gramaje           SMALLINT     NOT NULL,
    velocidad_rpm     SMALLINT     NOT NULL,
    detalle_revision  VARCHAR(200) NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_vinilo_lanzamiento FOREIGN KEY (codigo) REFERENCES lanzamiento (codigo) ON DELETE CASCADE,
    CONSTRAINT chk_vinilo_gramaje    CHECK (gramaje BETWEEN 120 AND 200),
    CONSTRAINT chk_vinilo_velocidad  CHECK (velocidad_rpm IN (33, 45, 78)),
    CONSTRAINT chk_vinilo_detalle    CHECK (detalle_revision IS NULL OR CHAR_LENGTH(TRIM(detalle_revision)) >= 3)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS cd (
    codigo            CHAR(6)      NOT NULL,
    tipo_estuche      VARCHAR(20)  NOT NULL,
    cantidad_discos   TINYINT      NOT NULL,
    detalle_revision  VARCHAR(200) NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_cd_lanzamiento FOREIGN KEY (codigo) REFERENCES lanzamiento (codigo) ON DELETE CASCADE,
    CONSTRAINT chk_cd_estuche    CHECK (tipo_estuche IN ('Jewel Case', 'Digipack', 'Edición especial')),
    CONSTRAINT chk_cd_discos     CHECK (cantidad_discos BETWEEN 1 AND 4),
    CONSTRAINT chk_cd_detalle    CHECK (detalle_revision IS NULL OR CHAR_LENGTH(TRIM(detalle_revision)) >= 3)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS formato_digital (
    codigo         CHAR(6)      NOT NULL,
    calidad_audio  VARCHAR(15)  NOT NULL,
    dias_licencia  TINYINT      NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_digital_lanzamiento FOREIGN KEY (codigo) REFERENCES lanzamiento (codigo) ON DELETE CASCADE,
    CONSTRAINT chk_digital_calidad    CHECK (calidad_audio IN ('MP3 320 kbps', 'FLAC', 'WAV')),
    CONSTRAINT chk_digital_dias       CHECK (dias_licencia BETWEEN 1 AND 30)
) ENGINE = InnoDB;

REVOKE ALL PRIVILEGES ON disqueria.* FROM 'disqueria_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON disqueria.* TO 'disqueria_app'@'%';
