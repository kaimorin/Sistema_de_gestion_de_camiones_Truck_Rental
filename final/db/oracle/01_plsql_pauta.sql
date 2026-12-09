-- ============================================================
-- TRUCK RENTAL - PL/SQL para la pauta BDY1103 (Oracle)
-- ============================================================
-- Base: TRUCK_RENTAL.sql del ZIP original (funciones, procedimientos,
--       package y triggers) + lo que el ZIP no traia y la pauta exige:
--         * RECORD y VARRAY
--         * cursor explicito con parametros y loops anidados
--         * excepciones predefinidas y definidas por el usuario
--
-- IMPORTANTE
--  * Orden de ejecucion en Oracle (SQL*Plus / SQL Developer):
--      1) db/original/utf8/2.1.5 Creacion y poblado de tablas...sql
--      2) db/original/utf8/insercion_de_datos.sql
--      3) este archivo: @01_plsql_pauta.sql
--  * Crea (o recrea) LOG_ARRIENDO, que el DDL del ZIP no traia y que
--    los triggers necesitan.
--  * La aplicacion de este proyecto corre sobre MySQL 8. Este archivo
--    es la evidencia PL/SQL de la pauta, no lo ejecuta el backend.
--  * No se pudo ejecutar en este entorno porque no hay Oracle instalado.
-- ============================================================

SET SERVEROUTPUT ON;

-- LOG_ARRIENDO no venia en el DDL original y los triggers lo necesitan.
-- (En MySQL se creo el equivalente en db/mysql/01_schema.sql)
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE LOG_ARRIENDO CASCADE CONSTRAINTS';
EXCEPTION
    WHEN OTHERS THEN NULL;
END;
/

CREATE TABLE LOG_ARRIENDO (
    id_log      NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nivel       VARCHAR2(10) NOT NULL,
    operacion   VARCHAR2(10) NOT NULL,
    id_arriendo NUMBER(7),
    fecha       TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    usuario     VARCHAR2(30) DEFAULT USER
);

-- ============================================================
-- 1. FUNCIONES Y PROCEDIMIENTOS (del ZIP)
--    IE2.1.1 procedimientos con/sin parametros
--    IE2.1.2 funciones con/sin parametros
-- ============================================================

-- Funcion CON parametros
CREATE OR REPLACE FUNCTION FN_VALOR_ARRIENDO (p_patente VARCHAR2, p_dias NUMBER)
RETURN NUMBER IS
    v_valor_dia CAMION.valor_arriendo_dia%TYPE;
BEGIN
    SELECT valor_arriendo_dia
      INTO v_valor_dia
      FROM CAMION
     WHERE nro_patente = p_patente;

    RETURN v_valor_dia * NVL(p_dias, 0);
EXCEPTION
    WHEN NO_DATA_FOUND THEN
        RETURN 0;
END;
/

-- Funcion SIN parametros (corregida: AVG(COUNT(*)) no es valido en Oracle)
CREATE OR REPLACE FUNCTION FN_PROMEDIO_ARRIENDOS RETURN NUMBER IS
    v_prom NUMBER;
BEGIN
    SELECT NVL(AVG(cnt), 0)
      INTO v_prom
      FROM (SELECT COUNT(*) AS cnt
              FROM ARRIENDO_CAMION
             GROUP BY numrun_cli);

    RETURN v_prom;
END;
/

-- Procedimiento CON parametros (1 anio o todos si p_anno es NULL)
CREATE OR REPLACE PROCEDURE SP_HISTORIAL_CAMIONES (p_anno NUMBER DEFAULT NULL) IS
BEGIN
    IF p_anno IS NOT NULL THEN
        DELETE FROM HIST_ARRIENDO_ANUAL_CAMION WHERE anno_proceso = p_anno;
    ELSE
        DELETE FROM HIST_ARRIENDO_ANUAL_CAMION;
    END IF;

    INSERT INTO HIST_ARRIENDO_ANUAL_CAMION
        (anno_proceso, nro_patente, valor_arriendo_dia,
         valor_garactia_dia, total_veces_arrendado)
    SELECT EXTRACT(YEAR FROM a.fecha_ini_arriendo),
           c.nro_patente,
           c.valor_arriendo_dia,
           c.valor_garantia_dia,
           COUNT(a.id_arriendo)
      FROM CAMION c
      JOIN ARRIENDO_CAMION a ON a.nro_patente = c.nro_patente
     WHERE p_anno IS NULL
        OR EXTRACT(YEAR FROM a.fecha_ini_arriendo) = p_anno
     GROUP BY EXTRACT(YEAR FROM a.fecha_ini_arriendo),
              c.nro_patente,
              c.valor_arriendo_dia,
              c.valor_garantia_dia;

    DBMS_OUTPUT.PUT_LINE('Historial procesado: ' || SQL%ROWCOUNT || ' registros.');
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('ERROR SP_HISTORIAL_CAMIONES: ' || SQLERRM);
END;
/

-- Procedimiento SIN parametros
CREATE OR REPLACE PROCEDURE SP_CLIENTES_BAJO_PROMEDIO IS
    v_prom NUMBER := FN_PROMEDIO_ARRIENDOS();
    v_anno NUMBER := EXTRACT(YEAR FROM SYSDATE);
BEGIN
    DELETE FROM CLIENTES_ARRIENDOS_MENOS_PROM WHERE anno_proceso = v_anno;

    INSERT INTO CLIENTES_ARRIENDOS_MENOS_PROM
        (anno_proceso, nombre_cliente, total_arriendos)
    SELECT v_anno,
           SUBSTR(c.pnombre_cli || ' ' || c.appaterno_cli, 1, 50),
           COUNT(*)
      FROM CLIENTE c
      JOIN ARRIENDO_CAMION a ON a.numrun_cli = c.numrun_cli
     GROUP BY c.numrun_cli, c.pnombre_cli, c.appaterno_cli
    HAVING COUNT(*) < v_prom;

    DBMS_OUTPUT.PUT_LINE('Clientes bajo el promedio: ' || SQL%ROWCOUNT);
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('ERROR SP_CLIENTES_BAJO_PROMEDIO: ' || SQLERRM);
END;
/

-- ============================================================
-- 2. PACKAGE publico/privado (del ZIP)
--    IE2.2.1 packages con parte publica y privada
-- ============================================================

CREATE OR REPLACE PACKAGE PKG_TRUCK_RENTAL IS
    FUNCTION  fn_comision (p_patente VARCHAR2, p_dias NUMBER) RETURN NUMBER;
    PROCEDURE sp_detalle_arriendos (p_patente VARCHAR2);
    PROCEDURE sp_procesar_todo;
END PKG_TRUCK_RENTAL;
/

CREATE OR REPLACE PACKAGE BODY PKG_TRUCK_RENTAL IS

    -- Constructor PRIVADO: solo se usa dentro del package
    FUNCTION fn_porc_comision (p_dias NUMBER) RETURN NUMBER IS
        v_porc COMISION.porc_comision%TYPE;
    BEGIN
        SELECT porc_comision
          INTO v_porc
          FROM COMISION
         WHERE p_dias BETWEEN dia_ini_arriendo AND dia_fin_arriendo;
        RETURN v_porc;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            RETURN 0;
    END fn_porc_comision;

    -- Implementacion PUBLICA
    FUNCTION fn_comision (p_patente VARCHAR2, p_dias NUMBER) RETURN NUMBER IS
    BEGIN
        RETURN ROUND(FN_VALOR_ARRIENDO(p_patente, p_dias)
                     * fn_porc_comision(p_dias) / 100);
    END fn_comision;

    PROCEDURE sp_detalle_arriendos (p_patente VARCHAR2) IS
    BEGIN
        DBMS_OUTPUT.PUT_LINE('Detalle Camion: ' || p_patente);
        FOR a IN (SELECT id_arriendo, dias_solicitados
                    FROM ARRIENDO_CAMION
                   WHERE nro_patente = p_patente) LOOP
            DBMS_OUTPUT.PUT_LINE('Arriendo ' || a.id_arriendo ||
                                 ' | Comision: $' ||
                                 fn_comision(p_patente, a.dias_solicitados));
        END LOOP;
    END sp_detalle_arriendos;

    PROCEDURE sp_procesar_todo IS
    BEGIN
        SP_HISTORIAL_CAMIONES();
        SP_CLIENTES_BAJO_PROMEDIO();
    END sp_procesar_todo;

END PKG_TRUCK_RENTAL;
/

-- ============================================================
-- 3. RECORD y VARRAY
--    IE1.1.1 tipos de datos compuestos
-- ============================================================

CREATE OR REPLACE PROCEDURE SP_RESUMEN_CAMIONES IS
    TYPE r_camion IS RECORD (
        nro_patente     CAMION.nro_patente%TYPE,
        total_arriendos NUMBER,
        ingreso_total   NUMBER
    );
    TYPE t_camiones IS VARRAY(100) OF r_camion;

    v_camiones t_camiones := t_camiones();
    v_idx      PLS_INTEGER := 0;
BEGIN
    FOR c IN (SELECT a.nro_patente,
                     COUNT(*) AS total,
                     SUM(c.valor_arriendo_dia * NVL(a.dias_solicitados, 0)) AS ingreso
                FROM ARRIENDO_CAMION a
                JOIN CAMION c ON c.nro_patente = a.nro_patente
               GROUP BY a.nro_patente, c.valor_arriendo_dia
               ORDER BY a.nro_patente) LOOP
        v_idx := v_idx + 1;
        v_camiones.EXTEND;
        v_camiones(v_idx).nro_patente     := c.nro_patente;
        v_camiones(v_idx).total_arriendos := c.total;
        v_camiones(v_idx).ingreso_total   := c.ingreso;
    END LOOP;

    DBMS_OUTPUT.PUT_LINE('--- RESUMEN POR CAMION (VARRAY de RECORD) ---');
    FOR i IN 1 .. v_camiones.COUNT LOOP
        DBMS_OUTPUT.PUT_LINE(RPAD(v_camiones(i).nro_patente, 8) ||
                             ' arriendos=' || v_camiones(i).total_arriendos ||
                             ' ingreso=$'  || v_camiones(i).ingreso_total);
    END LOOP;
EXCEPTION
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERROR SP_RESUMEN_CAMIONES: ' || SQLERRM);
END;
/

-- ============================================================
-- 4. CURSOR EXPLICITO CON PARAMETROS + LOOPS ANIDADOS
--    IE1.2.1 cursores complejos con parametros y mas de un loop
-- ============================================================

CREATE OR REPLACE PROCEDURE SP_DETALLE_POR_ANIO (p_anno NUMBER) IS
    -- Cursor externo: recorre todos los camiones
    CURSOR c_camion IS
        SELECT nro_patente
          FROM CAMION
         ORDER BY nro_patente;

    -- Cursor interno CON parametro: arriendos de un camion en un anio
    CURSOR c_arriendo (p_patente CAMION.nro_patente%TYPE) IS
        SELECT id_arriendo, dias_solicitados
          FROM ARRIENDO_CAMION
         WHERE nro_patente = p_patente
           AND EXTRACT(YEAR FROM fecha_ini_arriendo) = p_anno
         ORDER BY id_arriendo;

    v_total NUMBER;
BEGIN
    DBMS_OUTPUT.PUT_LINE('--- DETALLE ANIO ' || p_anno || ' ---');

    FOR r_cam IN c_camion LOOP
        v_total := 0;
        FOR r_arr IN c_arriendo(r_cam.nro_patente) LOOP
            v_total := v_total + FN_VALOR_ARRIENDO(
                r_cam.nro_patente, r_arr.dias_solicitados);
        END LOOP;

        IF v_total > 0 THEN
            DBMS_OUTPUT.PUT_LINE(r_cam.nro_patente || ' total=$' || v_total);
        END IF;
    END LOOP;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        DBMS_OUTPUT.PUT_LINE('Sin datos para el anio ' || p_anno);
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERROR SP_DETALLE_POR_ANIO: ' || SQLERRM);
END;
/

-- ============================================================
-- 5. EXCEPCIONES PREDEFINIDAS Y DE USUARIO
--    IE1.3.1 control de excepciones
-- ============================================================

CREATE OR REPLACE FUNCTION FN_NOMBRE_CLIENTE (p_run NUMBER) RETURN VARCHAR2 IS
    v_nombre VARCHAR2(70);
BEGIN
    SELECT pnombre_cli || ' ' || appaterno_cli
      INTO v_nombre
      FROM CLIENTE
     WHERE numrun_cli = p_run;

    RETURN v_nombre;
EXCEPTION
    WHEN NO_DATA_FOUND THEN          -- predefinida
        RETURN 'SIN CLIENTE';
    WHEN TOO_MANY_ROWS THEN          -- predefinida
        RETURN 'RUN DUPLICADO';
END;
/

CREATE OR REPLACE PROCEDURE SP_VALIDAR_DIAS (p_dias NUMBER) IS
    e_dias_invalidos EXCEPTION;       -- definida por el usuario
BEGIN
    IF p_dias IS NULL OR p_dias <= 0 THEN
        RAISE e_dias_invalidos;
    END IF;

    DBMS_OUTPUT.PUT_LINE('Dias validos: ' || p_dias);
EXCEPTION
    WHEN e_dias_invalidos THEN
        RAISE_APPLICATION_ERROR(-20001,
            'Los dias solicitados deben ser mayores a 0');
    WHEN OTHERS THEN
        DBMS_OUTPUT.PUT_LINE('ERROR SP_VALIDAR_DIAS: ' || SQLERRM);
END;
/

-- ============================================================
-- 6. TRIGGERS NIVEL SENTENCIA Y NIVEL FILA (del ZIP)
--    IE2.3.1 triggers de sentencia y de fila
-- ============================================================

-- Nivel SENTENCIA: una vez por cada INSERT/UPDATE/DELETE
CREATE OR REPLACE TRIGGER TRG_ARRIENDO_SENTENCIA
AFTER INSERT OR UPDATE OR DELETE ON ARRIENDO_CAMION
DECLARE
    v_op VARCHAR2(10);
BEGIN
    IF INSERTING THEN
        v_op := 'INSERT';
    ELSIF UPDATING THEN
        v_op := 'UPDATE';
    ELSE
        v_op := 'DELETE';
    END IF;

    INSERT INTO LOG_ARRIENDO (nivel, operacion)
    VALUES ('SENTENCIA', v_op);
END;
/

-- Nivel FILA: regla de negocio + auditoria
CREATE OR REPLACE TRIGGER TRG_ARRIENDO_FILA
BEFORE INSERT OR UPDATE OR DELETE ON ARRIENDO_CAMION
FOR EACH ROW
DECLARE
    v_op VARCHAR2(10);
    v_id NUMBER(7);
BEGIN
    IF INSERTING THEN
        v_op := 'INSERT';
        v_id := :NEW.id_arriendo;
    ELSIF UPDATING THEN
        v_op := 'UPDATE';
        v_id := :NEW.id_arriendo;
    ELSE
        v_op := 'DELETE';
        v_id := :OLD.id_arriendo;
    END IF;

    IF (INSERTING OR UPDATING) AND :NEW.dias_solicitados <= 0 THEN
        RAISE_APPLICATION_ERROR(-20001,
            'Los dias solicitados deben ser mayores a 0');
    END IF;

    INSERT INTO LOG_ARRIENDO (nivel, operacion, id_arriendo)
    VALUES ('FILA', v_op, v_id);
END;
/

-- ============================================================
-- 7. PRUEBAS PARA LA DEFENSA
-- ============================================================

-- 7.1 Objetos con y sin parametros + package
BEGIN
    DBMS_OUTPUT.PUT_LINE('Promedio global: ' || FN_PROMEDIO_ARRIENDOS());
    DBMS_OUTPUT.PUT_LINE('Valor 5 dias AA1001: ' ||
                         FN_VALOR_ARRIENDO('AA1001', 5));
    SP_RESUMEN_CAMIONES;
    SP_DETALLE_POR_ANIO(EXTRACT(YEAR FROM SYSDATE) - 2);
    DBMS_OUTPUT.PUT_LINE('Cliente 10639521: ' ||
                         FN_NOMBRE_CLIENTE(10639521));
    SP_VALIDAR_DIAS(5);
END;
/

-- 7.1.b Demos con SELECT (las mismas pruebas del ZIP)
SELECT nro_patente,
       dias_solicitados,
       FN_VALOR_ARRIENDO(nro_patente, dias_solicitados) AS valor_calculado
  FROM ARRIENDO_CAMION
 FETCH FIRST 5 ROWS ONLY;

SELECT FN_PROMEDIO_ARRIENDOS() AS promedio_global FROM DUAL;

EXEC SP_HISTORIAL_CAMIONES(EXTRACT(YEAR FROM SYSDATE) - 1);
SELECT * FROM HIST_ARRIENDO_ANUAL_CAMION FETCH FIRST 5 ROWS ONLY;

EXEC SP_CLIENTES_BAJO_PROMEDIO;
SELECT * FROM CLIENTES_ARRIENDOS_MENOS_PROM FETCH FIRST 5 ROWS ONLY;

EXEC PKG_TRUCK_RENTAL.sp_detalle_arriendos('AA1001');
EXEC PKG_TRUCK_RENTAL.sp_procesar_todo;

-- 7.2 Trigger de fila y de sentencia
INSERT INTO ARRIENDO_CAMION
    (id_arriendo, nro_patente, numrun_cli, fecha_ini_arriendo, dias_solicitados)
VALUES
    (SEQ_ARRIENDO.NEXTVAL, 'AA1001', 10639521, SYSDATE, 5);

UPDATE ARRIENDO_CAMION
   SET dias_solicitados = 7
 WHERE id_arriendo = (SELECT MAX(id_arriendo) FROM ARRIENDO_CAMION);

DELETE FROM ARRIENDO_CAMION
 WHERE id_arriendo = (SELECT MAX(id_arriendo) FROM ARRIENDO_CAMION);

SELECT nivel, operacion, id_arriendo
  FROM LOG_ARRIENDO
 ORDER BY id_log;

-- 7.3 Excepcion de usuario: debe fallar con ORA-20001
INSERT INTO ARRIENDO_CAMION
    (id_arriendo, nro_patente, numrun_cli, fecha_ini_arriendo, dias_solicitados)
VALUES
    (SEQ_ARRIENDO.NEXTVAL, 'AA1001', 10639521, SYSDATE, 0);
