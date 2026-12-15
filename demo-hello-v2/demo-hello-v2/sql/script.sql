-- Instalación desde cero. Ejecutar como SYS contra el PDB (en Oracle XE 21c: XEPDB1).
-- Si el usuario TALLER ya existe, ORA-01920 se puede ignorar.

CREATE USER taller IDENTIFIED BY taller123 QUOTA UNLIMITED ON USERS;
GRANT CREATE SESSION, CREATE TABLE TO taller;

-- Una sola tabla para todas las subclases (columna discriminadora TIPO)
CREATE TABLE taller.repuesto (
    id               NUMBER(19) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tipo             VARCHAR2(10)  NOT NULL,
    es_original      NUMBER(1)     NOT NULL,
    descripcion      VARCHAR2(200) NOT NULL,
    anio_compatible  NUMBER(4)     NOT NULL,
    precio           NUMBER(12,2)  NOT NULL,
    -- Filtro
    es_reutilizable  NUMBER(1),
    tipo_filtro      VARCHAR2(20),
    -- Neumatico
    es_radial        NUMBER(1),
    rodado           VARCHAR2(10),
    -- Bateria
    marca            VARCHAR2(50),
    es_sellada       NUMBER(1),
    voltaje          NUMBER(3),
    capacidad_ah     NUMBER(6,2),
    CONSTRAINT ck_rep_tipo     CHECK (tipo IN ('FILTRO', 'NEUMATICO', 'BATERIA')),
    CONSTRAINT ck_rep_original CHECK (es_original IN (0, 1)),
    CONSTRAINT ck_rep_anio     CHECK (anio_compatible BETWEEN 1950 AND 2100),
    CONSTRAINT ck_rep_precio   CHECK (precio > 0),
    CONSTRAINT ck_rep_subtipo  CHECK (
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
    )
);
EXIT;
