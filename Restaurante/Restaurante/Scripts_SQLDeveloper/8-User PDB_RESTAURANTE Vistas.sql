-- 8. VISTAS NORMALES Y MATERIALIZADAS

--Vistas Normales
--1
CREATE OR REPLACE VIEW vw_detalle_pedidos_completo AS
SELECT 
    p.id_pedido,
    m.id_mesa,
    e.nombre || ' ' || e.apellido AS mesero_asignado,
    pl.nombre AS plato,
    dp.cantidad,
    dp.precio_unitario,
    (dp.cantidad * dp.precio_unitario) AS subtotal_linea,
    p.fecha,
    p.estado
FROM pedidos p
JOIN mesas m ON p.id_mesa = m.id_mesa
JOIN empleados e ON m.id_empleado = e.id_empleado
JOIN detalle_pedido dp ON p.id_pedido = dp.id_pedido
JOIN platos pl ON dp.id_plato = pl.id_plato;

--2
CREATE OR REPLACE VIEW vw_carga_empleados_mesas AS
SELECT 
    e.id_empleado,
    e.nombre || ' ' || e.apellido AS empleado,
    e.puesto,
    COUNT(m.id_mesa) AS total_mesas
FROM empleados e
LEFT JOIN mesas m ON e.id_empleado = m.id_empleado
GROUP BY e.id_empleado, e.nombre, e.apellido, e.puesto;

--3
CREATE OR REPLACE VIEW vw_resumen_estado_pedidos AS
SELECT 
    estado,
    COUNT(*) AS total_pedidos
FROM pedidos
GROUP BY estado;



--Vistas Materializadas
--1
CREATE MATERIALIZED VIEW mv_resumen_ventas_plato
BUILD IMMEDIATE REFRESH COMPLETE ON DEMAND AS
SELECT 
    pl.nombre AS plato,
    SUM(dp.cantidad) AS total_unidades_vendidas,
    SUM(dp.cantidad * dp.precio_unitario) AS ingreso_total
FROM detalle_pedido dp
JOIN platos pl ON dp.id_plato = pl.id_plato
GROUP BY pl.nombre;


--2
CREATE MATERIALIZED VIEW MV_AUDITORIA_RESUMEN
BUILD IMMEDIATE
REFRESH COMPLETE ON DEMAND
AS
SELECT
    NOMBRE_TABLA,
    COUNT(*) AS TOTAL_MOVIMIENTOS
FROM HISTORIAL
GROUP BY NOMBRE_TABLA;

COMMIT;