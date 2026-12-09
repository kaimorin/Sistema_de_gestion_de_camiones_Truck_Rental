-- ============================================================
-- TRUCK RENTAL - Esquema MySQL 8
-- Portado desde Oracle (2.1.5 Creación y poblado de tablas)
-- ============================================================
CREATE DATABASE IF NOT EXISTS truck_rental
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE truck_rental;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS log_arriendo;
DROP TABLE IF EXISTS bonif_arriendos_mensual;
DROP TABLE IF EXISTS clientes_arriendos_menos_prom;
DROP TABLE IF EXISTS hist_arriendo_anual_camion;
DROP TABLE IF EXISTS arriendo_camion;
DROP TABLE IF EXISTS camion;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS empleado;
DROP TABLE IF EXISTS comision;
DROP TABLE IF EXISTS monto_multas;
DROP TABLE IF EXISTS comuna;
DROP TABLE IF EXISTS marca;
DROP TABLE IF EXISTS tipo_camion;
DROP TABLE IF EXISTS tipo_salud;
DROP TABLE IF EXISTS categoria_cliente;
DROP TABLE IF EXISTS estado_civil;
DROP TABLE IF EXISTS categoria_empleado;
DROP TABLE IF EXISTS informacion_sii;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------------------------------------------
-- Catálogos
-- ------------------------------------------------------------
CREATE TABLE tipo_salud (
  id_tipo_sal  VARCHAR(3)   NOT NULL,
  descripcion  VARCHAR(100) NOT NULL,
  pct_sueldo   DECIMAL(3,1) NOT NULL,
  CONSTRAINT pk_tipo_salud PRIMARY KEY (id_tipo_sal)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categoria_empleado (
  id_categoria_emp   INT         NOT NULL,
  desc_categoria_emp VARCHAR(30) NOT NULL,
  CONSTRAINT pk_categoria_empleado PRIMARY KEY (id_categoria_emp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE estado_civil (
  id_estado_civil    INT         NOT NULL,
  nombre_estado_civil VARCHAR(25) NOT NULL,
  CONSTRAINT pk_estado_civil PRIMARY KEY (id_estado_civil)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categoria_cliente (
  id_categoria_cli     INT         NOT NULL AUTO_INCREMENT,
  nombre_categoria_cli VARCHAR(20) NOT NULL,
  CONSTRAINT pk_categoria_cliente PRIMARY KEY (id_categoria_cli)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 AUTO_INCREMENT=600;

CREATE TABLE comuna (
  id_comuna     INT         NOT NULL AUTO_INCREMENT,
  nombre_comuna VARCHAR(30) NOT NULL,
  CONSTRAINT pk_comuna PRIMARY KEY (id_comuna),
  CONSTRAINT un_comuna_nombre UNIQUE (nombre_comuna)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 AUTO_INCREMENT=80;

CREATE TABLE marca (
  id_marca     INT         NOT NULL,
  nombre_marca VARCHAR(20) NOT NULL,
  CONSTRAINT pk_marca PRIMARY KEY (id_marca)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tipo_camion (
  id_tipo_camion     VARCHAR(1)  NOT NULL,
  nombre_tipo_camion VARCHAR(40) NOT NULL,
  CONSTRAINT pk_tipo_camion PRIMARY KEY (id_tipo_camion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE comision (
  id_comision       INT NOT NULL AUTO_INCREMENT,
  dia_ini_arriendo  INT NOT NULL,
  dia_fin_arriendo  INT NOT NULL,
  porc_comision     INT NOT NULL,
  CONSTRAINT pk_comision PRIMARY KEY (id_comision)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE monto_multas (
  id_multa        INT NOT NULL AUTO_INCREMENT,
  dia_ini_atraso  INT NOT NULL,
  dia_fin_atraso  INT NOT NULL,
  monto_multa     INT NOT NULL,
  CONSTRAINT pk_monto_multas PRIMARY KEY (id_multa)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Personas
-- ------------------------------------------------------------
CREATE TABLE empleado (
  numrun_emp      BIGINT      NOT NULL,
  dvrun_emp       VARCHAR(1)  NOT NULL,
  appaterno_emp   VARCHAR(30) NOT NULL,
  apmaterno_emp   VARCHAR(30) NOT NULL,
  pnombre_emp     VARCHAR(25) NOT NULL,
  snombre_emp     VARCHAR(25) NULL,
  direccion_emp   VARCHAR(60) NOT NULL,
  sexo            CHAR(1)     NOT NULL,
  celular_emp     BIGINT      NULL,
  fono_fijo_emp   BIGINT      NULL,
  fecha_nac       DATE        NOT NULL,
  fecha_contrato  DATE        NOT NULL,
  sueldo_base     INT         NOT NULL,
  id_comuna       INT         NULL,
  id_tipo_sal     VARCHAR(3)  NOT NULL,
  id_estado_civil INT         NOT NULL,
  id_categoria_emp INT        NOT NULL,
  CONSTRAINT pk_empleado PRIMARY KEY (numrun_emp),
  CONSTRAINT chk_empleado_sexo CHECK (sexo IN ('F','M')),
  CONSTRAINT fk_empleado_comuna FOREIGN KEY (id_comuna) REFERENCES comuna (id_comuna),
  CONSTRAINT fk_empleado_tipo_salud FOREIGN KEY (id_tipo_sal) REFERENCES tipo_salud (id_tipo_sal),
  CONSTRAINT fk_empleado_estado_civil FOREIGN KEY (id_estado_civil) REFERENCES estado_civil (id_estado_civil),
  CONSTRAINT fk_empleado_categoria FOREIGN KEY (id_categoria_emp) REFERENCES categoria_empleado (id_categoria_emp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cliente (
  numrun_cli       BIGINT      NOT NULL,
  dvrun_cli        VARCHAR(1)  NOT NULL,
  appaterno_cli    VARCHAR(30) NOT NULL,
  apmaterno_cli    VARCHAR(30) NOT NULL,
  pnombre_cli      VARCHAR(30) NOT NULL,
  snombre_cli      VARCHAR(30) NULL,
  direccion        VARCHAR(60) NOT NULL,
  celular_cli      BIGINT      NULL,
  fono_fijo_cli    BIGINT      NULL,
  renta            INT         NOT NULL,
  fecha_nac_cli    DATE        NULL,
  id_comuna        INT         NULL,
  id_categoria_cli INT         NOT NULL,
  id_estado_civil  INT         NOT NULL,
  CONSTRAINT pk_cliente PRIMARY KEY (numrun_cli),
  CONSTRAINT fk_cliente_comuna FOREIGN KEY (id_comuna) REFERENCES comuna (id_comuna),
  CONSTRAINT fk_cliente_categoria FOREIGN KEY (id_categoria_cli) REFERENCES categoria_cliente (id_categoria_cli),
  CONSTRAINT fk_cliente_estado_civil FOREIGN KEY (id_estado_civil) REFERENCES estado_civil (id_estado_civil)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Flota
-- ------------------------------------------------------------
CREATE TABLE camion (
  nro_patente        VARCHAR(6)  NOT NULL,
  color              VARCHAR(15) NOT NULL,
  motor              VARCHAR(5)  NOT NULL,
  anio               INT         NULL,
  valor_arriendo_dia INT         NOT NULL,
  valor_garantia_dia INT         NULL,
  id_tipo_camion     VARCHAR(1)  NOT NULL,
  numrun_emp         BIGINT      NULL,
  id_marca           INT         NOT NULL,
  CONSTRAINT pk_camion PRIMARY KEY (nro_patente),
  CONSTRAINT fk_camion_tipo FOREIGN KEY (id_tipo_camion) REFERENCES tipo_camion (id_tipo_camion),
  CONSTRAINT fk_camion_empleado FOREIGN KEY (numrun_emp) REFERENCES empleado (numrun_emp),
  CONSTRAINT fk_camion_marca FOREIGN KEY (id_marca) REFERENCES marca (id_marca)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE arriendo_camion (
  id_arriendo        INT         NOT NULL AUTO_INCREMENT,
  nro_patente        VARCHAR(6)  NOT NULL,
  numrun_cli         BIGINT      NOT NULL,
  fecha_ini_arriendo DATE        NOT NULL,
  dias_solicitados   INT         NULL,
  fecha_devolucion   DATE        NULL,
  CONSTRAINT pk_arriendo_camion PRIMARY KEY (id_arriendo),
  CONSTRAINT fk_arriendo_cliente FOREIGN KEY (numrun_cli) REFERENCES cliente (numrun_cli),
  CONSTRAINT fk_arriendo_camion FOREIGN KEY (nro_patente) REFERENCES camion (nro_patente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ------------------------------------------------------------
-- Tablas de proceso / auditoría
-- ------------------------------------------------------------
CREATE TABLE hist_arriendo_anual_camion (
  anno_proceso           INT        NOT NULL,
  nro_patente            VARCHAR(6) NOT NULL,
  valor_arriendo_dia     INT        NOT NULL,
  valor_garactia_dia     INT        NULL,
  total_veces_arrendado  INT        NOT NULL,
  CONSTRAINT pk_hist_arriendo_anual PRIMARY KEY (anno_proceso, nro_patente),
  CONSTRAINT fk_hist_arriendo_camion FOREIGN KEY (nro_patente) REFERENCES camion (nro_patente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE clientes_arriendos_menos_prom (
  correlativo    BIGINT      NOT NULL AUTO_INCREMENT,
  anno_proceso   INT         NOT NULL,
  nombre_cliente VARCHAR(50) NOT NULL,
  total_arriendos INT        NOT NULL,
  CONSTRAINT pk_clientes_menos_prom PRIMARY KEY (correlativo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE bonif_arriendos_mensual (
  anno_mes            INT        NOT NULL,
  numrun_emp          BIGINT     NOT NULL,
  nombre_empleado     VARCHAR(50) NOT NULL,
  sueldo_base         INT        NOT NULL,
  total_arriendos_mensual INT    NOT NULL,
  bonif_por_arriendos INT        NOT NULL,
  CONSTRAINT pk_bonif_arriendos_mensual PRIMARY KEY (anno_mes, numrun_emp),
  CONSTRAINT fk_bonif_empleado FOREIGN KEY (numrun_emp) REFERENCES empleado (numrun_emp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE informacion_sii (
  numrun_emp             BIGINT      NOT NULL,
  dvrun_emp              VARCHAR(1)  NOT NULL,
  anno_tributario        INT         NOT NULL,
  nombre_emp             VARCHAR(50) NOT NULL,
  meses_trabajados_anno  DECIMAL(4,1) NOT NULL,
  annos_trabajados       INT         NOT NULL,
  sueldo_base_mensual    BIGINT      NOT NULL,
  sueldo_base_anual      BIGINT      NOT NULL,
  bono_por_annos_anual   BIGINT      NOT NULL,
  movilizacion_anual     BIGINT      NOT NULL,
  colacion_anual         BIGINT      NOT NULL,
  sueldo_bruto_anual     BIGINT      NOT NULL,
  renta_imponible_anual  BIGINT      NOT NULL,
  CONSTRAINT pk_informacion_sii PRIMARY KEY (numrun_emp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Log de auditoría: en Oracle lo llenan los triggers. En MySQL los
-- triggers son solo de fila; el nivel SENTENCIA lo escribe el backend.
CREATE TABLE log_arriendo (
  id_log      BIGINT      NOT NULL AUTO_INCREMENT,
  nivel       VARCHAR(10) NOT NULL,
  operacion   VARCHAR(10) NOT NULL,
  id_arriendo INT         NULL,
  fecha       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_log_arriendo PRIMARY KEY (id_log)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
