package com.yeidckon.practica14_gps

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MarcadorDao {
    @Query("SELECT * FROM marcadores ORDER BY id")
    fun todos(): Flow<List<MarcadorEntity>>

    @Insert
    suspend fun insertar(marcador: MarcadorEntity)
}
