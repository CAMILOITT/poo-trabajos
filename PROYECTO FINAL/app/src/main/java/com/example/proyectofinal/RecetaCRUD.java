package com.example.proyectofinal;

import androidx.room.Dao;
import androidx.room.Query;
import java.util.List;

@Dao
public interface RecetaCRUD {
    @Query("SELECT RECETAS.*, PAISES.GEN_PaisDeOrigen FROM RECETAS INNER JOIN PAISES ON RECETAS.GEN_Id = PAISES.GEN_Id WHERE REC_EsFavorita = 1")
    List<RecetaConPais> getFavoritasConPais();
}
