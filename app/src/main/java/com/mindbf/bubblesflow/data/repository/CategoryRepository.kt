package com.mindbf.bubblesflow.data.repository

import com.mindbf.bubblesflow.data.local.dao.CategoryDao
import com.mindbf.bubblesflow.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

class CategoryRepository(private val categoryDao: CategoryDao) {
    fun getAllCategories(): Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
    fun getCategoryById(id: Long): Flow<CategoryEntity?> = categoryDao.getCategoryById(id)
    suspend fun insert(category: CategoryEntity): Long = categoryDao.insert(category)
    suspend fun update(category: CategoryEntity) = categoryDao.update(category)
    suspend fun delete(category: CategoryEntity) = categoryDao.delete(category)
}
