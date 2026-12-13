SET NAMES utf8mb4;
USE lassocias;

CREATE TABLE IF NOT EXISTS proveedor (
                                         id        INT         NOT NULL AUTO_INCREMENT,
                                         rut       VARCHAR(12) NOT NULL,
    nombre    VARCHAR(60) NOT NULL,
    telefono  CHAR(9)     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_proveedor_rut       UNIQUE (rut),
    CONSTRAINT chk_proveedor_nombre   CHECK (CHAR_LENGTH(TRIM(nombre)) >= 3),
    CONSTRAINT chk_proveedor_telefono CHECK (CHAR_LENGTH(telefono) = 9)
    ) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS licor (
                                     id                 INT          NOT NULL AUTO_INCREMENT,
                                     tipo               VARCHAR(10)  NOT NULL,
    codigo             VARCHAR(8)   NOT NULL,
    nombre             VARCHAR(60)  NOT NULL,
    marca              VARCHAR(40)  NOT NULL,
    volumen_ml         INT          NOT NULL,
    grado_alcoholico   DECIMAL(4,1) NOT NULL,
    costo_base         INT          NOT NULL,
    estado             VARCHAR(15)  NOT NULL,
    proveedor_id       INT          NOT NULL,
    estilo             VARCHAR(10)  NULL,
    formato            VARCHAR(10)  NULL,
    cepa               VARCHAR(20)  NULL,
    anio_cosecha       INT          NULL,
    crianza            VARCHAR(15)  NULL,
    categoria          VARCHAR(10)  NULL,
    anios_anejamiento  INT          NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_licor_codigo    UNIQUE (codigo),
    CONSTRAINT fk_licor_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedor (id),
    CONSTRAINT chk_licor_tipo     CHECK (tipo IN ('Cerveza', 'Vino', 'Destilado')),
    CONSTRAINT chk_licor_codigo   CHECK (CHAR_LENGTH(codigo) = 8),
    CONSTRAINT chk_licor_nombre   CHECK (CHAR_LENGTH(TRIM(nombre)) >= 2),
    CONSTRAINT chk_licor_marca    CHECK (CHAR_LENGTH(TRIM(marca)) >= 2),
    CONSTRAINT chk_licor_volumen  CHECK (volumen_ml BETWEEN 50 AND 5000),
    CONSTRAINT chk_licor_grado    CHECK (grado_alcoholico BETWEEN 0.5 AND 70),
    CONSTRAINT chk_licor_costo    CHECK (costo_base BETWEEN 500 AND 500000),
    CONSTRAINT chk_licor_estado   CHECK (estado IN ('Por recibir', 'En bodega', 'En exhibición', 'Vendido')),
    CONSTRAINT chk_licor_cerveza  CHECK (tipo <> 'Cerveza' OR (estilo IS NOT NULL AND estilo IN ('Lager', 'Ale', 'Stout', 'IPA') AND formato IS NOT NULL AND formato IN ('Lata', 'Botella', 'Barril'))),
    CONSTRAINT chk_licor_vino     CHECK (tipo <> 'Vino' OR (cepa IS NOT NULL AND cepa IN ('Cabernet Sauvignon', 'Merlot', 'Carmenere', 'Sauvignon Blanc', 'Chardonnay') AND anio_cosecha IS NOT NULL AND anio_cosecha BETWEEN 1990 AND 2100 AND crianza IS NOT NULL AND crianza IN ('Joven', 'Reserva', 'Gran Reserva'))),
    CONSTRAINT chk_licor_destilado CHECK (tipo <> 'Destilado' OR (categoria IS NOT NULL AND categoria IN ('Pisco', 'Whisky', 'Ron', 'Vodka', 'Gin', 'Tequila') AND anios_anejamiento IS NOT NULL AND anios_anejamiento BETWEEN 0 AND 30))
    ) ENGINE = InnoDB;

REVOKE ALL PRIVILEGES ON lassocias.* FROM 'lassocias_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON lassocias.* TO 'lassocias_app'@'%';