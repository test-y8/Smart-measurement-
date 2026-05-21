package com.example.database

import kotlinx.coroutines.flow.Flow

class CustomFormulaRepository(private val customFormulaDao: CustomFormulaDao) {
    val allCustomFormulas: Flow<List<CustomFormulaEntity>> = customFormulaDao.getAllCustomFormulas()

    suspend fun insert(formula: CustomFormulaEntity) {
        customFormulaDao.insertCustomFormula(formula)
    }

    suspend fun deleteById(id: Int) {
        customFormulaDao.deleteCustomFormulaById(id)
    }

    suspend fun clearAll() {
        customFormulaDao.clearCustomFormulas()
    }
}
