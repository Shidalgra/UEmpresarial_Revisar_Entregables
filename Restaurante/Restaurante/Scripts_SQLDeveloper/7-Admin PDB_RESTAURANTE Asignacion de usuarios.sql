--Usuarios
CREATE USER usr_gerente IDENTIFIED BY Gerente2026 PROFILE pf_gerencia;
CREATE USER usr_caja IDENTIFIED BY Caja2026 PROFILE pf_operativo;
CREATE USER usr_temp_borrar IDENTIFIED BY Temp2026 PROFILE pf_invitado;

GRANT rol_administrador TO usr_gerente;
GRANT rol_cajero TO usr_caja;
GRANT rol_mesero TO usr_temp_borrar;

-- Sentencia de borrado limpio solicitada por la rúbrica
REVOKE rol_mesero FROM usr_temp_borrar;
DROP USER usr_temp_borrar CASCADE;
