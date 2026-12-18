-- Base de datos de Etherware (MariaDB/MySQL)
-- Ejecutar con un usuario que tenga privilegio CREATE DATABASE:
--   mysql -u root -p < database/sql/00_database.sql
CREATE DATABASE IF NOT EXISTS etherware
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
