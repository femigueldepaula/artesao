package com.artesao.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.artesao.app.data.local.entity.ProdutoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProdutoDao {

    @Query("SELECT * FROM produtos ORDER BY nome COLLATE NOCASE ASC")
    fun observarTodos(): Flow<List<ProdutoEntity>>

    @Query("SELECT * FROM produtos WHERE id = :id")
    suspend fun buscarPorId(id: Long): ProdutoEntity?

    @Upsert
    suspend fun salvar(produto: ProdutoEntity): Long

    @Delete
    suspend fun excluir(produto: ProdutoEntity)
}
