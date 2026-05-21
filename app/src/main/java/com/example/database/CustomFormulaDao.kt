package com.example.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomFormulaDao {
    @Query("SELECT * FROM custom_formulas ORDER BY timestamp DESC")
    fun getAllCustomFormulas(): Flow<List<CustomFormulaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFormula(item: CustomFormulaEntity)

    @Query("DELETE FROM custom_formulas WHERE id = :id")
    suspend fun deleteCustomFormulaById(id: Int)

    @Query("DELETE FROM custom_formulas")
    suspend fun clearCustomFormulas()
}
