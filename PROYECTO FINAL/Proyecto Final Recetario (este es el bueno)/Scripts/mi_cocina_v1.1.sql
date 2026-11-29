-- =====================================================================
--  Base de datos: mi cocina v1.1  (Proyecto Final POO - Recetario)
--  Motor: SQLite (base local de la app Android)
--  Generado a partir del CDM "PROYECTO FINAL" corregido (v1.1)
-- =====================================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS EQUIPOS_PASOS;
DROP TABLE IF EXISTS INGREDIENTES_X_RECETAS;
DROP TABLE IF EXISTS PASOS;
DROP TABLE IF EXISTS RECETAS;
DROP TABLE IF EXISTS EQUIPOS_COCINA;
DROP TABLE IF EXISTS INGREDIENTES;
DROP TABLE IF EXISTS UNIDADES_MEDIDA;
DROP TABLE IF EXISTS PAISES;

-- ---------------------------------------------------------------------
--  PAISES
-- ---------------------------------------------------------------------
CREATE TABLE PAISES (
    GEN_Id              INTEGER PRIMARY KEY AUTOINCREMENT,
    GEN_PaisDeOrigen    CHAR(30),
    GEN_RegionDeOrigen  CHAR(30)
);

-- ---------------------------------------------------------------------
--  RECETAS   (Origina: un pais origina 0..n recetas)
-- ---------------------------------------------------------------------
CREATE TABLE RECETAS (
    REC_Id               INTEGER PRIMARY KEY AUTOINCREMENT,
    GEN_Id               INTEGER NOT NULL,
    REC_Nombre           VARCHAR(40),
    REC_Descripcion      TEXT,
    REC_Dificultad       VARCHAR(20),
    REC_Fecha            DATE,            -- formato dd/MM/yyyy (RN-09)
    REC_TiempoEstimado   INTEGER,
    REC_Img              BLOB,            -- Bitmap
    REC_NumeroPorciones  INTEGER NOT NULL CHECK (REC_NumeroPorciones > 0),   -- RN-02, RN-07
    REC_EsDelUsuario     BOOLEAN NOT NULL DEFAULT 0,   -- 1 = creada por el usuario, 0 = precargada (RN-04)
    REC_Valoracion       SMALLINT NOT NULL DEFAULT 0 CHECK (REC_Valoracion IN (-1, 0, 1)),  -- RN-08
    REC_EsFavorita       BOOLEAN NOT NULL DEFAULT 0,
    FOREIGN KEY (GEN_Id) REFERENCES PAISES (GEN_Id)
);

-- ---------------------------------------------------------------------
--  INGREDIENTES
-- ---------------------------------------------------------------------
CREATE TABLE INGREDIENTES (
    ING_Id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    ING_Nombre               VARCHAR(50),
    ING_Tipo                 VARCHAR(50),
    ING_GramosProteinas      FLOAT,
    ING_GramosGrasas         FLOAT,
    ING_GramosCarbohidratos  FLOAT,
    ING_UnidadMedida         CHAR(20)
);

-- ---------------------------------------------------------------------
--  UNIDADES_MEDIDA   (para convertir cualquier unidad a gramos)
-- ---------------------------------------------------------------------
CREATE TABLE UNIDADES_MEDIDA (
    UME_Id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    UME_Codigo              CHAR(3)      NOT NULL UNIQUE,
    UME_Nombre              VARCHAR(30)  NOT NULL,
    UME_EquivalenciaGramos  DECIMAL(7,2) NOT NULL   -- cuantos gramos equivale 1 unidad
);

-- ---------------------------------------------------------------------
--  PASOS   (Tiene: una receta tiene 1..n pasos)
-- ---------------------------------------------------------------------
CREATE TABLE PASOS (
    INS_Id            INTEGER PRIMARY KEY AUTOINCREMENT,
    REC_Id            INTEGER NOT NULL,
    INS_Descripcion   TEXT      NOT NULL,
    INS_URL           CHAR(255) NOT NULL,
    INS_NumeroDePaso  INTEGER   NOT NULL,
    FOREIGN KEY (REC_Id) REFERENCES RECETAS (REC_Id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
--  EQUIPOS_COCINA
-- ---------------------------------------------------------------------
CREATE TABLE EQUIPOS_COCINA (
    IMP_Id      INTEGER PRIMARY KEY AUTOINCREMENT,
    IMP_Nombre  CHAR(50),
    IMP_Tipo    CHAR(50)
);

-- ---------------------------------------------------------------------
--  INGREDIENTES_X_RECETAS   (Contiene / Posee / Mide)
-- ---------------------------------------------------------------------
CREATE TABLE INGREDIENTES_X_RECETAS (
    REC_Id        INTEGER      NOT NULL,
    ING_Id        INTEGER      NOT NULL,
    UME_Id        INTEGER      NOT NULL,
    ixr_Cantidad  DECIMAL(5,2) NOT NULL CHECK (ixr_Cantidad > 0),   -- RN-02
    PRIMARY KEY (REC_Id, ING_Id),           -- RN-03: no se repite un ingrediente en la receta
    FOREIGN KEY (REC_Id) REFERENCES RECETAS (REC_Id) ON DELETE CASCADE,
    FOREIGN KEY (ING_Id) REFERENCES INGREDIENTES (ING_Id),
    FOREIGN KEY (UME_Id) REFERENCES UNIDADES_MEDIDA (UME_Id)
);

-- ---------------------------------------------------------------------
--  EQUIPOS_PASOS   (n a m entre PASOS y EQUIPOS_COCINA)
-- ---------------------------------------------------------------------
CREATE TABLE EQUIPOS_PASOS (
    INS_Id         INTEGER NOT NULL,
    IMP_Id         INTEGER NOT NULL,
    EOP_Cantidad   INTEGER NOT NULL,
    EOP_UM_Tiempo  CHAR(3) NOT NULL,
    PRIMARY KEY (INS_Id, IMP_Id),
    FOREIGN KEY (INS_Id) REFERENCES PASOS (INS_Id) ON DELETE CASCADE,
    FOREIGN KEY (IMP_Id) REFERENCES EQUIPOS_COCINA (IMP_Id)
);

-- =====================================================================
--  DATOS DE PRUEBA
-- =====================================================================

INSERT INTO PAISES (GEN_PaisDeOrigen, GEN_RegionDeOrigen) VALUES
('Ecuador',   'Sierra'),
('Peru',      'Costa'),
('Mexico',    'Centro'),
('Espana',    'Valencia'),
('Venezuela', 'Andes'),
('Colombia',  'Antioquia');

INSERT INTO RECETAS (GEN_Id, REC_Nombre, REC_Descripcion, REC_Dificultad, REC_Fecha, REC_TiempoEstimado, REC_Img, REC_NumeroPorciones, REC_EsDelUsuario, REC_Valoracion, REC_EsFavorita) VALUES
(1, 'Locro de papa',      'Sopa espesa de papa con queso y aguacate', 'Facil',   '01/11/2026', 45, NULL, 4, 0,  1, 1),
(2, 'Ensalada de quinua', 'Ensalada fresca y ligera',                 'Facil',   '10/11/2026', 20, NULL, 2, 1,  0, 1),
(3, 'Tacos al pastor',    'Tacos de cerdo adobado con pina',          'Media',   '05/11/2026', 60, NULL, 4, 0,  1, 0),
(4, 'Paella',             'Arroz con mariscos y azafran',             'Dificil', '07/11/2026', 90, NULL, 6, 0, -1, 0),
(5, 'Arepas',             'Arepas de maiz rellenas de queso',         'Facil',   '08/11/2026', 30, NULL, 5, 1,  0, 0),
(6, 'Bandeja paisa',      'Plato tipico con frejol, arroz y carne',   'Media',   '09/11/2026', 80, NULL, 3, 0,  0, 0);

-- Macronutrientes por cada 100 g (RN-05)
INSERT INTO INGREDIENTES (ING_Nombre, ING_Tipo, ING_GramosProteinas, ING_GramosGrasas, ING_GramosCarbohidratos, ING_UnidadMedida) VALUES
('Papa',            'Tuberculo', 2.0,  0.1, 17.0, 'gramos'),
('Quinua',          'Cereal',    4.4,  1.9, 21.3, 'gramos'),
('Queso fresco',    'Lacteo',   18.0, 20.0,  3.0, 'gramos'),
('Tomate',          'Verdura',   0.9,  0.2,  3.9, 'gramos'),
('Arroz',           'Cereal',    2.7,  0.3, 28.0, 'gramos'),
('Aceite de oliva', 'Grasa',     0.0, 100.0, 0.0, 'mililitros'),
('Harina de maiz',  'Cereal',    7.0,  3.9, 79.0, 'gramos'),
('Carne de cerdo',  'Carne',    27.0, 14.0,  0.0, 'gramos');

-- Equivalencia aproximada a gramos (para liquidos se toma 1 ml = 1 g)
INSERT INTO UNIDADES_MEDIDA (UME_Codigo, UME_Nombre, UME_EquivalenciaGramos) VALUES
('g',   'gramos',        1.00),
('kg',  'kilogramos', 1000.00),
('ml',  'mililitros',    1.00),
('l',   'litros',     1000.00),
('cdt', 'cucharaditas',  5.00),
('cda', 'cucharadas',   15.00),
('tz',  'tazas',       240.00),
('und', 'unidades',    100.00);

INSERT INTO PASOS (REC_Id, INS_Descripcion, INS_URL, INS_NumeroDePaso) VALUES
(1, 'Pelar y picar las papas en cubos.',              'https://youtu.be/locro-paso1', 1),
(1, 'Cocinar las papas hasta que se deshagan.',       'https://youtu.be/locro-paso2', 2),
(1, 'Agregar el queso y servir con aguacate.',        'https://youtu.be/locro-paso3', 3),
(2, 'Lavar y cocinar la quinua 15 min.',              'https://youtu.be/quinua-paso1', 1),
(2, 'Picar el tomate y mezclar todo.',                'https://youtu.be/quinua-paso2', 2),
(3, 'Adobar la carne y asarla.',                      'https://youtu.be/tacos-paso1', 1),
(4, 'Sofreir y cocinar el arroz con el caldo.',       'https://youtu.be/paella-paso1', 1),
(5, 'Amasar la harina con agua y sal y formar bolas.','https://youtu.be/arepas-paso1', 1),
(5, 'Asar las arepas en el sarten.',                  'https://youtu.be/arepas-paso2', 2);

INSERT INTO EQUIPOS_COCINA (IMP_Nombre, IMP_Tipo) VALUES
('Olla',       'Coccion'),
('Sarten',     'Coccion'),
('Cuchillo',   'Corte'),
('Licuadora',  'Electrico'),
('Horno',      'Electrico'),
('Tabla',      'Corte');

-- UME_Id: 1 g, 2 kg, 3 ml, 4 l, 5 cdt, 6 cda, 7 tz, 8 und
INSERT INTO INGREDIENTES_X_RECETAS (REC_Id, ING_Id, UME_Id, ixr_Cantidad) VALUES
(1, 1, 1, 800.00),
(1, 3, 1, 200.00),
(2, 2, 1, 150.00),
(2, 4, 1, 120.00),
(2, 6, 6,   1.00),
(3, 8, 1, 500.00),
(4, 5, 7,   2.00),
(4, 6, 6,   3.00),
(5, 7, 7,   2.00),
(5, 3, 1, 150.00);

-- EOP_UM_Tiempo: min = minutos, h = horas, s = segundos
INSERT INTO EQUIPOS_PASOS (INS_Id, IMP_Id, EOP_Cantidad, EOP_UM_Tiempo) VALUES
(1, 3,  5, 'min'),
(1, 6,  5, 'min'),
(2, 1, 25, 'min'),
(4, 1, 15, 'min'),
(5, 3,  5, 'min'),
(6, 2, 20, 'min'),
(7, 2, 30, 'min'),
(9, 2, 10, 'min');
