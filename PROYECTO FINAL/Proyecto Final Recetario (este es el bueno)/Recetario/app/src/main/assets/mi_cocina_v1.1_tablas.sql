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
