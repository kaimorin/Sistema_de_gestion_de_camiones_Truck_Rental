-- ============================================================
-- TRUCK RENTAL - Funciones, procedimientos y triggers (MySQL 8)
-- Equivalente a TRUCK_RENTAL.sql de Oracle.
--
-- NOTA: MySQL no tiene paquetes ni triggers de nivel SENTENCIA.
--   * PKG_TRUCK_RENTAL se descompone en funciones/procedimientos.
--   * El log nivel SENTENCIA lo registra el backend (ArriendoService).
-- ============================================================
USE truck_rental;

DROP PROCEDURE IF EXISTS sp_procesar_todo;
DROP PROCEDURE IF EXISTS sp_clientes_bajo_promedio;
DROP PROCEDURE IF EXISTS sp_historial_camiones;
DROP PROCEDURE IF EXISTS sp_detalle_arriendos;
DROP FUNCTION IF EXISTS fn_comision;
DROP FUNCTION IF EXISTS fn_porc_comision;
DROP FUNCTION IF EXISTS fn_promedio_arriendos;
DROP FUNCTION IF EXISTS fn_valor_arriendo;
DROP TRIGGER IF EXISTS trg_arriendo_bi;
DROP TRIGGER IF EXISTS trg_arriendo_bu;
DROP TRIGGER IF EXISTS trg_arriendo_ai;
DROP TRIGGER IF EXISTS trg_arriendo_au;
DROP TRIGGER IF EXISTS trg_arriendo_ad;

DELIMITER //

-- ------------------------------------------------------------
-- FUNCIONES
-- ------------------------------------------------------------

-- Equivalente a FN_VALOR_ARRIENDO (con parámetros)
CREATE FUNCTION fn_valor_arriendo(p_patente VARCHAR(6), p_dias INT)
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE v_valor INT DEFAULT 0;
    SELECT valor_arriendo_dia INTO v_valor
      FROM camion
     WHERE nro_patente = p_patente
     LIMIT 1;
    RETURN v_valor * IFNULL(p_dias, 0);
END//

-- Equivalente a FN_PROMEDIO_ARRIENDOS (sin parámetros)
CREATE FUNCTION fn_promedio_arriendos()
RETURNS DECIMAL(10,2)
READS SQL DATA
BEGIN
    DECLARE v_prom DECIMAL(10,2) DEFAULT 0;
    SELECT IFNULL(AVG(cnt), 0) INTO v_prom
      FROM (SELECT COUNT(*) AS cnt
              FROM arriendo_camion
             GROUP BY numrun_cli) t;
    RETURN v_prom;
END//

-- Equivalente al "constructor privado" fn_porc_comision del package
CREATE FUNCTION fn_porc_comision(p_dias INT)
RETURNS INT
READS SQL DATA
BEGIN
    DECLARE v_porc INT DEFAULT 0;
    SELECT porc_comision INTO v_porc
      FROM comision
     WHERE p_dias BETWEEN dia_ini_arriendo AND dia_fin_arriendo
     LIMIT 1;
    RETURN v_porc;
END//

-- Equivalente a PKG_TRUCK_RENTAL.fn_comision (público)
CREATE FUNCTION fn_comision(p_patente VARCHAR(6), p_dias INT)
RETURNS INT
READS SQL DATA
BEGIN
    RETURN ROUND(fn_valor_arriendo(p_patente, p_dias) * fn_porc_comision(p_dias) / 100);
END//

-- ------------------------------------------------------------
-- PROCEDIMIENTOS
-- ------------------------------------------------------------

-- Equivalente a SP_HISTORIAL_CAMIONES (1 año o todos si p_anno = NULL)
CREATE PROCEDURE sp_historial_camiones(IN p_anno INT)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_anno IS NULL THEN
        DELETE FROM hist_arriendo_anual_camion;
    ELSE
        DELETE FROM hist_arriendo_anual_camion WHERE anno_proceso = p_anno;
    END IF;

    INSERT INTO hist_arriendo_anual_camion
        (anno_proceso, nro_patente, valor_arriendo_dia, valor_garactia_dia, total_veces_arrendado)
    SELECT YEAR(a.fecha_ini_arriendo),
           c.nro_patente,
           c.valor_arriendo_dia,
           c.valor_garantia_dia,
           COUNT(a.id_arriendo)
      FROM camion c
      JOIN arriendo_camion a ON a.nro_patente = c.nro_patente
     WHERE p_anno IS NULL OR YEAR(a.fecha_ini_arriendo) = p_anno
     GROUP BY YEAR(a.fecha_ini_arriendo), c.nro_patente,
              c.valor_arriendo_dia, c.valor_garantia_dia;

    COMMIT;
END//

-- Equivalente a SP_CLIENTES_BAJO_PROMEDIO (sin parámetros)
CREATE PROCEDURE sp_clientes_bajo_promedio()
BEGIN
    DECLARE v_prom DECIMAL(10,2);
    DECLARE v_anno INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    SET v_anno = YEAR(CURDATE());
    SET v_prom = fn_promedio_arriendos();

    START TRANSACTION;

    DELETE FROM clientes_arriendos_menos_prom WHERE anno_proceso = v_anno;

    INSERT INTO clientes_arriendos_menos_prom
        (anno_proceso, nombre_cliente, total_arriendos)
    SELECT v_anno,
           SUBSTRING(CONCAT(c.pnombre_cli, ' ', c.appaterno_cli), 1, 50),
           COUNT(*)
      FROM cliente c
      JOIN arriendo_camion a ON a.numrun_cli = c.numrun_cli
     GROUP BY c.numrun_cli, c.pnombre_cli, c.appaterno_cli
    HAVING COUNT(*) < v_prom;

    COMMIT;
END//

-- Equivalente a PKG_TRUCK_RENTAL.sp_detalle_arriendos (devuelve result set)
CREATE PROCEDURE sp_detalle_arriendos(IN p_patente VARCHAR(6))
BEGIN
    SELECT a.id_arriendo,
           a.dias_solicitados,
           fn_comision(a.nro_patente, a.dias_solicitados) AS comision
      FROM arriendo_camion a
     WHERE a.nro_patente = p_patente
     ORDER BY a.id_arriendo;
END//

-- Equivalente a PKG_TRUCK_RENTAL.sp_procesar_todo
CREATE PROCEDURE sp_procesar_todo()
BEGIN
    CALL sp_historial_camiones(NULL);
    CALL sp_clientes_bajo_promedio();
END//

-- ------------------------------------------------------------
-- TRIGGERS
-- MySQL solo soporta triggers FOR EACH ROW.
-- ------------------------------------------------------------

-- Regla de negocio: días solicitados > 0 (BEFORE INSERT/UPDATE)
CREATE TRIGGER trg_arriendo_bi
BEFORE INSERT ON arriendo_camion
FOR EACH ROW
BEGIN
    IF NEW.dias_solicitados <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Los dias solicitados deben ser mayores a 0';
    END IF;
END//

CREATE TRIGGER trg_arriendo_bu
BEFORE UPDATE ON arriendo_camion
FOR EACH ROW
BEGIN
    IF NEW.dias_solicitados <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Los dias solicitados deben ser mayores a 0';
    END IF;
END//

-- Auditoría nivel FILA
CREATE TRIGGER trg_arriendo_ai
AFTER INSERT ON arriendo_camion
FOR EACH ROW
BEGIN
    INSERT INTO log_arriendo (nivel, operacion, id_arriendo)
    VALUES ('FILA', 'INSERT', NEW.id_arriendo);
END//

CREATE TRIGGER trg_arriendo_au
AFTER UPDATE ON arriendo_camion
FOR EACH ROW
BEGIN
    INSERT INTO log_arriendo (nivel, operacion, id_arriendo)
    VALUES ('FILA', 'UPDATE', NEW.id_arriendo);
END//

CREATE TRIGGER trg_arriendo_ad
AFTER DELETE ON arriendo_camion
FOR EACH ROW
BEGIN
    INSERT INTO log_arriendo (nivel, operacion, id_arriendo)
    VALUES ('FILA', 'DELETE', OLD.id_arriendo);
END//

DELIMITER ;
