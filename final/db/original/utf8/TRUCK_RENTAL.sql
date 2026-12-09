/*
FUNCIONES
*/
SET SERVEROUTPUT ON;

-- CON parÃ¡metros
CREATE OR REPLACE FUNCTION FN_VALOR_ARRIENDO (p_patente VARCHAR2, p_dias NUMBER) RETURN NUMBER IS
    v_valor_dia CAMION.valor_arriendo_dia%TYPE;
BEGIN
    SELECT valor_arriendo_dia INTO v_valor_dia FROM CAMION WHERE nro_patente = p_patente;
    RETURN v_valor_dia * NVL(p_dias, 0);
EXCEPTION
    WHEN NO_DATA_FOUND THEN RETURN 0;
END;
/

-- SIN parÃ¡metros
CREATE OR REPLACE FUNCTION FN_PROMEDIO_ARRIENDOS RETURN NUMBER IS
    v_prom NUMBER;
BEGIN
    SELECT AVG(COUNT(*)) INTO v_prom FROM ARRIENDO_CAMION GROUP BY numrun_cli;
    RETURN v_prom;
END;
/

/*
PROCEDIMIENTOS
*/

-- CON parÃ¡metros (procesar 1 aÃ±o o TODOS los aÃ±os a la vez)
CREATE OR REPLACE PROCEDURE SP_HISTORIAL_CAMIONES (p_anno NUMBER DEFAULT NULL) IS
BEGIN
    IF p_anno IS NOT NULL THEN
        DELETE FROM HIST_ARRIENDO_ANUAL_CAMION WHERE anno_proceso = p_anno;
    ELSE
        DELETE FROM HIST_ARRIENDO_ANUAL_CAMION;
    END IF;

    INSERT INTO HIST_ARRIENDO_ANUAL_CAMION
        (anno_proceso, nro_patente, valor_arriendo_dia, valor_garactia_dia, total_veces_arrendado)
    SELECT EXTRACT(YEAR FROM a.fecha_ini_arriendo),
           c.nro_patente, c.valor_arriendo_dia, c.valor_garantia_dia, COUNT(a.id_arriendo)
    FROM CAMION c
    JOIN ARRIENDO_CAMION a ON a.nro_patente = c.nro_patente
    WHERE p_anno IS NULL OR EXTRACT(YEAR FROM a.fecha_ini_arriendo) = p_anno
    GROUP BY EXTRACT(YEAR FROM a.fecha_ini_arriendo), c.nro_patente, c.valor_arriendo_dia, c.valor_garantia_dia;

    DBMS_OUTPUT.PUT_LINE('Historial procesado: ' || SQL%ROWCOUNT || ' registros insertados.');
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('ERROR: ' || SQLERRM);
END;
/

-- SIN parÃ¡metros
CREATE OR REPLACE PROCEDURE SP_CLIENTES_BAJO_PROMEDIO IS
    v_prom NUMBER := FN_PROMEDIO_ARRIENDOS;
    v_anno NUMBER := EXTRACT(YEAR FROM SYSDATE);
BEGIN
    DELETE FROM CLIENTES_ARRIENDOS_MENOS_PROM WHERE anno_proceso = v_anno;

    INSERT INTO CLIENTES_ARRIENDOS_MENOS_PROM (anno_proceso, nombre_cliente, total_arriendos)
    SELECT v_anno, SUBSTR(c.pnombre_cli || ' ' || c.appaterno_cli, 1, 50), COUNT(*)
    FROM CLIENTE c
    JOIN ARRIENDO_CAMION a ON a.numrun_cli = c.numrun_cli
    GROUP BY c.numrun_cli, c.pnombre_cli, c.appaterno_cli
    HAVING COUNT(*) < v_prom;

    DBMS_OUTPUT.PUT_LINE('Clientes bajo el promedio: ' || SQL%ROWCOUNT);
    COMMIT;
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE('ERROR: ' || SQLERRM);
END;
/

/*
PACKAGE
*/

--(PÃºblico)
CREATE OR REPLACE PACKAGE PKG_TRUCK_RENTAL IS
    FUNCTION fn_comision (p_patente VARCHAR2, p_dias NUMBER) RETURN NUMBER;
    PROCEDURE sp_detalle_arriendos (p_patente VARCHAR2);
    PROCEDURE sp_procesar_todo;
END PKG_TRUCK_RENTAL;
/

-- Cuerpo (Privado + ImplementaciÃ³n)
CREATE OR REPLACE PACKAGE BODY PKG_TRUCK_RENTAL IS

    -- Constructor Privado
    FUNCTION fn_porc_comision (p_dias NUMBER) RETURN NUMBER IS
        v_porc COMISION.porc_comision%TYPE;
    BEGIN
        SELECT porc_comision INTO v_porc FROM COMISION
        WHERE p_dias BETWEEN dia_ini_arriendo AND dia_fin_arriendo;
        RETURN v_porc;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN RETURN 0;
    END;

    -- ImplementaciÃ³n PÃºblica
    FUNCTION fn_comision (p_patente VARCHAR2, p_dias NUMBER) RETURN NUMBER IS
    BEGIN
        RETURN ROUND(FN_VALOR_ARRIENDO(p_patente, p_dias) * fn_porc_comision(p_dias) / 100);
    END;

    PROCEDURE sp_detalle_arriendos (p_patente VARCHAR2) IS
    BEGIN
        DBMS_OUTPUT.PUT_LINE('Detalle Camion: ' || p_patente);
        FOR a IN (SELECT id_arriendo, dias_solicitados FROM ARRIENDO_CAMION WHERE nro_patente = p_patente) LOOP
            DBMS_OUTPUT.PUT_LINE('Arriendo ' || a.id_arriendo || ' | Comision: $' || fn_comision(p_patente, a.dias_solicitados));
        END LOOP;
    END;

    PROCEDURE sp_procesar_todo IS
    BEGIN
        -- Al llamarlo sin parÃ¡metros asume NULL y procesa automÃ¡ticamente TODOS los aÃ±os
        SP_HISTORIAL_CAMIONES(); 
        SP_CLIENTES_BAJO_PROMEDIO();
    END;

END PKG_TRUCK_RENTAL;
/

/*
TRIGGERS
*/
SET SERVEROUTPUT ON;

-- Nivel SENTENCIA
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

-- Nivel FILA (Con regla de negocio y auditorÃ­a)
CREATE OR REPLACE TRIGGER TRG_ARRIENDO_FILA
BEFORE INSERT OR UPDATE OR DELETE ON ARRIENDO_CAMION
FOR EACH ROW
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

    IF (INSERTING OR UPDATING) AND :NEW.dias_solicitados <= 0 THEN
        RAISE_APPLICATION_ERROR(-20001, 'Los dias solicitados deben ser mayores a 0');
    END IF;

    INSERT INTO LOG_ARRIENDO (nivel, operacion, id_arriendo)
    VALUES ('FILA', v_op, NVL(:NEW.id_arriendo, :OLD.id_arriendo));
END;
/

/*
Pruebas:
*/

-- FunciÃ³n con parÃ¡metros (Valor de arriendo para los primeros 5 registros)
SELECT nro_patente, 
       dias_solicitados, 
       FN_VALOR_ARRIENDO(nro_patente, dias_solicitados) AS valor_calculado
FROM ARRIENDO_CAMION
FETCH FIRST 5 ROWS ONLY;

-- FunciÃ³n sin parÃ¡metros (Promedio global)
SELECT FN_PROMEDIO_ARRIENDOS() AS promedio_global FROM DUAL;

-- Procedimiento con parÃ¡metros (Procesar solo el aÃ±o pasado)
EXEC SP_HISTORIAL_CAMIONES(EXTRACT(YEAR FROM SYSDATE) - 1);
SELECT * FROM HIST_ARRIENDO_ANUAL_CAMION FETCH FIRST 5 ROWS ONLY;

-- Procedimiento sin parÃ¡metros (Clientes bajo promedio)
EXEC SP_CLIENTES_BAJO_PROMEDIO;
SELECT * FROM CLIENTES_ARRIENDOS_MENOS_PROM FETCH FIRST 5 ROWS ONLY;

-- Procedimiento pÃºblico: Detalle en consola de un camiÃ³n especÃ­fico
EXEC PKG_TRUCK_RENTAL.sp_detalle_arriendos('AA1001');

-- Procedimiento pÃºblico masivo (ProcesarÃ¡ todo el historial de aÃ±os automÃ¡ticamente por el DEFAULT NULL)
EXEC PKG_TRUCK_RENTAL.sp_procesar_todo;

-- A. Prueba de InserciÃ³n exitosa (GatillarÃ¡ trigger de fila y de sentencia)
INSERT INTO ARRIENDO_CAMION (id_arriendo, nro_patente, numrun_cli, fecha_ini_arriendo, dias_solicitados) 
VALUES (SEQ_ARRIENDO.NEXTVAL, 'AA1001', 10639521, SYSDATE, 5);

-- B. Prueba de ActualizaciÃ³n exitosa
UPDATE ARRIENDO_CAMION 
SET dias_solicitados = 7 
WHERE id_arriendo = (SELECT MAX(id_arriendo) FROM ARRIENDO_CAMION);

-- C. Prueba de EliminaciÃ³n exitosa
DELETE FROM ARRIENDO_CAMION 
WHERE id_arriendo = (SELECT MAX(id_arriendo) FROM ARRIENDO_CAMION);

-- D. VerificaciÃ³n del log de auditorÃ­a (Deben aparecer 3 registros a nivel FILA y 3 a nivel SENTENCIA)
SELECT * FROM LOG_ARRIENDO ORDER BY id_log;

-- Ejecutar esta lÃ­nea arrojarÃ¡ intencionalmente el error ORA-20001
INSERT INTO ARRIENDO_CAMION (id_arriendo, nro_patente, numrun_cli, fecha_ini_arriendo, dias_solicitados) 
VALUES (SEQ_ARRIENDO.NEXTVAL, 'AA1001', 10639521, SYSDATE, 0);