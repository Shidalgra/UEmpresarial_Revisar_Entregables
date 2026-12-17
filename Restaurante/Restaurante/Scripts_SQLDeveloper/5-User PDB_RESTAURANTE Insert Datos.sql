--DATOS DE PRUEBA

--Empleados
INSERT INTO EMPLEADOS (NOMBRE, APELLIDO, CORREO, TELEFONO, PUESTO, USUARIO, PASS_HASH)
VALUES ('Carlos', 'Mendoza', 'carlos.mendoza@rest.com', '8888-1111', 'Gerente', 'carlos', '1234');

INSERT INTO EMPLEADOS (NOMBRE, APELLIDO, CORREO, TELEFONO, PUESTO, USUARIO, PASS_HASH)
VALUES ('Ana', 'Gómez', 'ana.gomez@rest.com', '8888-2222', 'Cajero', 'ana', '1234');

INSERT INTO EMPLEADOS (NOMBRE, APELLIDO, CORREO, TELEFONO, PUESTO, USUARIO, PASS_HASH)
VALUES ('Luis', 'Ramírez', 'luis.ramirez@rest.com', '8888-3333', 'Mesero', 'luis', '1234');

INSERT INTO EMPLEADOS (NOMBRE, APELLIDO, CORREO, TELEFONO, PUESTO, USUARIO, PASS_HASH)
VALUES ('María', 'Fernández', 'maria.fernandez@rest.com', '8888-4444', 'Mesero', 'maria', '1234');

INSERT INTO EMPLEADOS (NOMBRE, APELLIDO, CORREO, TELEFONO, PUESTO, USUARIO, PASS_HASH)
VALUES ('Jorge', 'Salas', 'jorge.salas@rest.com', '8888-5555', 'Mesero', 'jorge', '1234');

--Mesas
INSERT INTO mesas (id_empleado) VALUES (3);
INSERT INTO mesas (id_empleado) VALUES (3);
INSERT INTO mesas (id_empleado) VALUES (4);
INSERT INTO mesas (id_empleado) VALUES (4);
INSERT INTO mesas (id_empleado) VALUES (5);

--Platos
INSERT INTO platos (nombre, precio) VALUES ('Casado Tico con Res', 5500.00);
INSERT INTO platos (nombre, precio) VALUES ('Arroz con Pollo', 4800.00);
INSERT INTO platos (nombre, precio) VALUES ('Ceviche de Pescado', 6200.00);
INSERT INTO platos (nombre, precio) VALUES ('Jugo Natural de Cas', 1800.00);
INSERT INTO platos (nombre, precio) VALUES ('Tres Leches', 2500.00);

--Pedidos
INSERT INTO pedidos (id_mesa, fecha, estado) VALUES (1, SYSDATE - 2, 'COMPLETADO');
INSERT INTO pedidos (id_mesa, fecha, estado) VALUES (2, SYSDATE - 1, 'COMPLETADO');
INSERT INTO pedidos (id_mesa, fecha, estado) VALUES (3, SYSDATE, 'EN_PROCESO');
INSERT INTO pedidos (id_mesa, fecha, estado) VALUES (4, SYSDATE, 'PENDIENTE');
INSERT INTO pedidos (id_mesa, fecha, estado) VALUES (5, SYSDATE, 'PENDIENTE');

--Detalle_Pedido
INSERT INTO detalle_pedido (id_pedido, id_plato, cantidad) VALUES (1, 1, 2);
INSERT INTO detalle_pedido (id_pedido, id_plato, cantidad) VALUES (1, 4, 2);
INSERT INTO detalle_pedido (id_pedido, id_plato, cantidad) VALUES (2, 3, 1);
INSERT INTO detalle_pedido (id_pedido, id_plato, cantidad) VALUES (2, 2, 1);
INSERT INTO detalle_pedido (id_pedido, id_plato, cantidad) VALUES (3, 5, 3);

