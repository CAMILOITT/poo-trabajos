-- =====================================================================
--  Base de datos: mi cocina v1.2  (Proyecto Final POO - Recetario)
--  Motor: SQLite (base local de la app Android)
--  Basado en el modelo conceptual corregido (PAISES, RECETAS, PASOS,
--  INGREDIENTES, UNIDADES_MEDIDA, INGREDIENTES_X_RECETAS,
--  EQUIPOS_COCINA, EQUIPOS_PASOS)
--
--  Cambios respecto a v1.1
--   - Obligatorios (NOT NULL) segun el modelo: REC_Nombre, REC_Fecha,
--     GEN_PaisDeOrigen, GEN_RegionDeOrigen, ING_Nombre, ING_Tipo,
--     los tres macronutrientes, ING_UnidadMedida, IMP_Nombre, IMP_Tipo
--   - INS_URL deja de ser obligatoria (pasos creados por el usuario)
--   - Valores unicos en nombres de pais, ingrediente y equipo
--   - Un paso no repite su numero dentro de la misma receta
--   - CHECK de valores validos (dificultad, macros, unidad, tiempos)
--   - REC_Fecha se guarda como yyyy-MM-dd para poder ordenar por fecha
--
--  Cambio agregado despues (app VERSION_BD = 3)
--   - REC_FechaFavorita: fecha y hora en que se marco como favorita
--     (yyyy-MM-dd HH:mm:ss), para mostrar primero la ultima favorita.
--     Es NULL si no es favorita o si vino precargada.
--
--  Cambio agregado despues (app VERSION_BD = 4)
--   - REC_ImgRecurso: nombre de la foto de res/drawable-nodpi que usa
--     una receta precargada (ej. img_locro_de_papa). Las del usuario
--     lo dejan en NULL y guardan su foto en REC_Img (BLOB).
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
    GEN_PaisDeOrigen    CHAR(30) NOT NULL UNIQUE,
    GEN_RegionDeOrigen  CHAR(30) NOT NULL
);

-- ---------------------------------------------------------------------
--  RECETAS   (Origina: un pais origina 0..n recetas)
-- ---------------------------------------------------------------------
CREATE TABLE RECETAS (
    REC_Id               INTEGER PRIMARY KEY AUTOINCREMENT,
    GEN_Id               INTEGER NOT NULL,
    REC_Nombre           VARCHAR(40) NOT NULL,
    REC_Descripcion      TEXT,
    REC_Dificultad       VARCHAR(20) CHECK (REC_Dificultad IN ('Fácil', 'Media', 'Difícil')),
    REC_Fecha            DATE NOT NULL,
    REC_TiempoEstimado   INTEGER CHECK (REC_TiempoEstimado > 0),
    REC_Img              BLOB,
    REC_ImgRecurso       VARCHAR(30),
    REC_NumeroPorciones  INTEGER NOT NULL CHECK (REC_NumeroPorciones > 0),
    REC_EsDelUsuario     BOOLEAN NOT NULL DEFAULT 0,
    REC_Valoracion       SMALLINT NOT NULL DEFAULT 0 CHECK (REC_Valoracion IN (-1, 0, 1)),
    REC_EsFavorita       BOOLEAN NOT NULL DEFAULT 0,
    REC_FechaFavorita    DATETIME,
    FOREIGN KEY (GEN_Id) REFERENCES PAISES (GEN_Id)
);

-- ---------------------------------------------------------------------
--  INGREDIENTES   (macronutrientes por cada 100 g o 100 ml)
-- ---------------------------------------------------------------------
CREATE TABLE INGREDIENTES (
    ING_Id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    ING_Nombre               VARCHAR(50) NOT NULL UNIQUE,
    ING_Tipo                 VARCHAR(50) NOT NULL,
    ING_GramosProteinas      FLOAT NOT NULL CHECK (ING_GramosProteinas >= 0),
    ING_GramosGrasas         FLOAT NOT NULL CHECK (ING_GramosGrasas >= 0),
    ING_GramosCarbohidratos  FLOAT NOT NULL CHECK (ING_GramosCarbohidratos >= 0),
    ING_UnidadMedida         CHAR(20) NOT NULL CHECK (ING_UnidadMedida IN ('gramos', 'mililitros'))
);

-- ---------------------------------------------------------------------
--  UNIDADES_MEDIDA   (para convertir cualquier unidad a gramos)
-- ---------------------------------------------------------------------
CREATE TABLE UNIDADES_MEDIDA (
    UME_Id                  INTEGER PRIMARY KEY AUTOINCREMENT,
    UME_Codigo              CHAR(3)      NOT NULL UNIQUE,
    UME_Nombre              VARCHAR(30)  NOT NULL,
    UME_EquivalenciaGramos  DECIMAL(7,2) NOT NULL CHECK (UME_EquivalenciaGramos > 0)
);

-- ---------------------------------------------------------------------
--  PASOS   (Tiene: una receta tiene 1..n pasos)
-- ---------------------------------------------------------------------
CREATE TABLE PASOS (
    INS_Id            INTEGER PRIMARY KEY AUTOINCREMENT,
    REC_Id            INTEGER   NOT NULL,
    INS_Descripcion   TEXT      NOT NULL,
    INS_URL           CHAR(255),
    INS_NumeroDePaso  INTEGER   NOT NULL CHECK (INS_NumeroDePaso > 0),
    UNIQUE (REC_Id, INS_NumeroDePaso),
    FOREIGN KEY (REC_Id) REFERENCES RECETAS (REC_Id) ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
--  EQUIPOS_COCINA
-- ---------------------------------------------------------------------
CREATE TABLE EQUIPOS_COCINA (
    IMP_Id      INTEGER PRIMARY KEY AUTOINCREMENT,
    IMP_Nombre  CHAR(50) NOT NULL UNIQUE,
    IMP_Tipo    CHAR(50) NOT NULL
);

-- ---------------------------------------------------------------------
--  INGREDIENTES_X_RECETAS   (Contiene / Posee / Mide)
--  La llave es receta + ingrediente (RN-03), la unidad NO va en la llave
-- ---------------------------------------------------------------------
CREATE TABLE INGREDIENTES_X_RECETAS (
    REC_Id        INTEGER      NOT NULL,
    ING_Id        INTEGER      NOT NULL,
    UME_Id        INTEGER      NOT NULL,
    ixr_Cantidad  DECIMAL(5,2) NOT NULL CHECK (ixr_Cantidad > 0),
    PRIMARY KEY (REC_Id, ING_Id),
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
    EOP_Cantidad   INTEGER NOT NULL CHECK (EOP_Cantidad > 0),
    EOP_UM_Tiempo  CHAR(3) NOT NULL,
    PRIMARY KEY (INS_Id, IMP_Id),
    FOREIGN KEY (INS_Id) REFERENCES PASOS (INS_Id) ON DELETE CASCADE,
    FOREIGN KEY (IMP_Id) REFERENCES EQUIPOS_COCINA (IMP_Id)
);
