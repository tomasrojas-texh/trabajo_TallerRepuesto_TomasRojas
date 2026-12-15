-- Migración para una base que YA tiene la tabla REPUESTO (versión sin Bateria).
-- Agrega las columnas de Bateria y actualiza las restricciones. Los datos existentes se conservan.
-- Ejecutar como SYS contra el PDB (XEPDB1).

ALTER TABLE taller.repuesto ADD (
    marca         VARCHAR2(50),
    es_sellada    NUMBER(1),
    voltaje       NUMBER(3),
    capacidad_ah  NUMBER(6,2)
);

ALTER TABLE taller.repuesto DROP CONSTRAINT ck_rep_tipo;
ALTER TABLE taller.repuesto DROP CONSTRAINT ck_rep_subtipo;

ALTER TABLE taller.repuesto ADD CONSTRAINT ck_rep_tipo
    CHECK (tipo IN ('FILTRO', 'NEUMATICO', 'BATERIA'));

ALTER TABLE taller.repuesto ADD CONSTRAINT ck_rep_subtipo CHECK (
    (tipo = 'FILTRO'
        AND es_reutilizable IN (0, 1)
        AND tipo_filtro IN ('Aceite', 'Aire', 'Combustible')
        AND es_radial IS NULL AND rodado IS NULL
        AND marca IS NULL AND es_sellada IS NULL AND voltaje IS NULL AND capacidad_ah IS NULL)
    OR
    (tipo = 'NEUMATICO'
        AND es_radial IN (0, 1)
        AND rodado IN ('Aro 14', 'Aro 15', 'Aro 16')
        AND es_reutilizable IS NULL AND tipo_filtro IS NULL
        AND marca IS NULL AND es_sellada IS NULL AND voltaje IS NULL AND capacidad_ah IS NULL)
    OR
    (tipo = 'BATERIA'
        AND marca IS NOT NULL
        AND es_sellada IN (0, 1)
        AND voltaje BETWEEN 6 AND 48
        AND capacidad_ah > 0
        AND es_reutilizable IS NULL AND tipo_filtro IS NULL
        AND es_radial IS NULL AND rodado IS NULL)
);
EXIT;
