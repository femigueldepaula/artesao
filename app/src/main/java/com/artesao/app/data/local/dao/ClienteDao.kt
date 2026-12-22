package com.artesao.app.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.artesao.app.data.local.entity.ClienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    @Query("SELECT * FROM clientes WHERE usuario_id = :usuarioId ORDER BY nome COLLATE NOCASE ASC")
    fun observarPorUsuario(usuarioId: Long): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM clientes WHERE id = :id AND usuario_id = :usuarioId LIMIT 1")
    suspend fun buscarPorId(id: Long, usuarioId: Long): ClienteEntity?

    @Upsert
    suspend fun salvar(cliente: ClienteEntity): Long

    @Query("DELETE FROM clientes WHERE id = :id AND usuario_id = :usuarioId")
    suspend fun excluirPorId(id: Long, usuarioId: Long)
}
