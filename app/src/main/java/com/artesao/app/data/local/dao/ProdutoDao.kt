package com.artesao.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.artesao.app.data.local.entity.ProdutoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProdutoDao {

    @Query("SELECT * FROM produtos WHERE usuario_id = :usuarioId ORDER BY nome COLLATE NOCASE ASC")
    fun observarPorUsuario(usuarioId: Long): Flow<List<ProdutoEntity>>

    @Query("SELECT * FROM produtos WHERE id = :id AND usuario_id = :usuarioId LIMIT 1")
    suspend fun buscarPorId(id: Long, usuarioId: Long): ProdutoEntity?

    @Upsert
    suspend fun salvar(produto: ProdutoEntity): Long

    @Query("DELETE FROM produtos WHERE id = :id AND usuario_id = :usuarioId")
    suspend fun excluirPorId(id: Long, usuarioId: Long)
}
