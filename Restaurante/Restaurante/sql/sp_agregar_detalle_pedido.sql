-- ============================================================
-- STORED PROCEDURE: SP_AGREGAR_DETALLE_PEDIDO
-- Registra un plato dentro de un pedido (ingreso de venta).
-- Valida los datos y devuelve un mensaje: 'OK' o 'ERROR: ...'
-- Ejecutar conectado como USR_RESTAURANTE.
-- ============================================================
CREATE OR REPLACE PROCEDURE sp_agregar_detalle_pedido (
    p_id_pedido IN  detalle_pedido.id_pedido%TYPE,
    p_id_plato  IN  detalle_pedido.id_plato%TYPE,
    p_cantidad  IN  detalle_pedido.cantidad%TYPE,
    p_precio    IN  detalle_pedido.precio_unitario%TYPE,
    p_mensaje   OUT VARCHAR2
) AS
    v_existe NUMBER;
BEGIN
    -- Validaciones de los datos recibidos
    IF p_cantidad IS NULL OR p_cantidad <= 0 THEN
        p_mensaje := 'ERROR: La cantidad debe ser mayor que cero.';
        RETURN;
    END IF;

    IF p_precio IS NULL OR p_precio < 0 THEN
        p_mensaje := 'ERROR: El precio no puede ser negativo.';
        RETURN;
    END IF;

    -- El pedido debe existir
    SELECT COUNT(*) INTO v_existe
    FROM pedidos
    WHERE id_pedido = p_id_pedido;

    IF v_existe = 0 THEN
        p_mensaje := 'ERROR: El pedido no existe.';
        RETURN;
    END IF;

    -- El plato debe existir
    SELECT COUNT(*) INTO v_existe
    FROM platos
    WHERE id_plato = p_id_plato;

    IF v_existe = 0 THEN
        p_mensaje := 'ERROR: El plato no existe.';
        RETURN;
    END IF;

    -- El plato no debe estar repetido en el pedido
    SELECT COUNT(*) INTO v_existe
    FROM detalle_pedido
    WHERE id_pedido = p_id_pedido
      AND id_plato  = p_id_plato;

    IF v_existe > 0 THEN
        p_mensaje := 'ERROR: Ese plato ya está registrado en el pedido.';
        RETURN;
    END IF;

    -- Registrar la venta
    INSERT INTO detalle_pedido (id_pedido, id_plato, cantidad, precio_unitario)
    VALUES (p_id_pedido, p_id_plato, p_cantidad, p_precio);

    COMMIT;
    p_mensaje := 'OK';

EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        p_mensaje := 'ERROR: ' || SQLERRM;
END sp_agregar_detalle_pedido;
/

-- Prueba rápida (opcional), cambia los números por datos reales:
-- DECLARE
--     v_msg VARCHAR2(200);
-- BEGIN
--     sp_agregar_detalle_pedido(1, 1, 2, 50, v_msg);
--     DBMS_OUTPUT.PUT_LINE(v_msg);
-- END;
-- /
