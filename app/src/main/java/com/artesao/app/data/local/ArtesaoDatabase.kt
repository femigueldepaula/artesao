package com.artesao.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.artesao.app.data.local.dao.BackupDao
import com.artesao.app.data.local.dao.ClienteDao
import com.artesao.app.data.local.dao.PedidoDao
import com.artesao.app.data.local.dao.ProdutoDao
import com.artesao.app.data.local.dao.UsuarioDao
import com.artesao.app.data.local.entity.ClienteEntity
import com.artesao.app.data.local.entity.ItemPedidoEntity
import com.artesao.app.data.local.entity.PedidoEntity
import com.artesao.app.data.local.entity.ProdutoEntity
import com.artesao.app.data.local.entity.UsuarioEntity

@Database(
    entities = [
        ClienteEntity::class,
        ProdutoEntity::class,
        PedidoEntity::class,
        ItemPedidoEntity::class,
        UsuarioEntity::class
    ],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class ArtesaoDatabase : RoomDatabase() {

    abstract fun clienteDao(): ClienteDao
    abstract fun produtoDao(): ProdutoDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun backupDao(): BackupDao

    companion object {
        private const val DATABASE_NAME = "artesao_db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE itens_pedido_tmp (
                        pedido_id INTEGER NOT NULL,
                        produto_id INTEGER NOT NULL,
                        quantidade INTEGER NOT NULL,
                        preco_unitario_registrado REAL NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO itens_pedido_tmp (pedido_id, produto_id, quantidade, preco_unitario_registrado)
                    SELECT id, produto_id, quantidade, preco_unitario_registrado FROM pedidos
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE pedidos_novo (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        cliente_id INTEGER NOT NULL,
                        observacoes TEXT NOT NULL,
                        status TEXT NOT NULL,
                        data_criacao_millis INTEGER NOT NULL,
                        FOREIGN KEY(cliente_id) REFERENCES clientes(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO pedidos_novo (id, cliente_id, observacoes, status, data_criacao_millis)
                    SELECT id, cliente_id, observacoes, status, data_criacao_millis FROM pedidos
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE pedidos")
                db.execSQL("ALTER TABLE pedidos_novo RENAME TO pedidos")
                db.execSQL("CREATE INDEX index_pedidos_cliente_id ON pedidos (cliente_id)")

                db.execSQL(
                    """
                    CREATE TABLE itens_pedido (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        pedido_id INTEGER NOT NULL,
                        produto_id INTEGER NOT NULL,
                        quantidade INTEGER NOT NULL,
                        preco_unitario_registrado REAL NOT NULL,
                        FOREIGN KEY(pedido_id) REFERENCES pedidos(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(produto_id) REFERENCES produtos(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX index_itens_pedido_pedido_id ON itens_pedido (pedido_id)")
                db.execSQL("CREATE INDEX index_itens_pedido_produto_id ON itens_pedido (produto_id)")
                db.execSQL(
                    """
                    INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_unitario_registrado)
                    SELECT pedido_id, produto_id, quantidade, preco_unitario_registrado FROM itens_pedido_tmp
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE itens_pedido_tmp")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE pedidos ADD COLUMN data_entrega_prevista_millis INTEGER DEFAULT NULL"
                )
                db.execSQL(
                    "UPDATE pedidos SET status = 'EM_PREPARACAO' WHERE status = 'EM_PRODUCAO'"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS usuarios (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nome TEXT NOT NULL,
                        email TEXT NOT NULL,
                        senha_hash TEXT NOT NULL,
                        senha_salt TEXT NOT NULL,
                        data_criacao_millis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_usuarios_email ON usuarios (email)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE clientes ADD COLUMN usuario_id INTEGER DEFAULT NULL REFERENCES usuarios(id) ON DELETE CASCADE"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_clientes_usuario_id ON clientes (usuario_id)"
                )
                db.execSQL(
                    "UPDATE clientes SET usuario_id = (SELECT id FROM usuarios ORDER BY id ASC LIMIT 1) WHERE usuario_id IS NULL"
                )

                db.execSQL(
                    "ALTER TABLE produtos ADD COLUMN usuario_id INTEGER DEFAULT NULL REFERENCES usuarios(id) ON DELETE CASCADE"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_produtos_usuario_id ON produtos (usuario_id)"
                )
                db.execSQL(
                    "UPDATE produtos SET usuario_id = (SELECT id FROM usuarios ORDER BY id ASC LIMIT 1) WHERE usuario_id IS NULL"
                )

                db.execSQL(
                    "ALTER TABLE pedidos ADD COLUMN usuario_id INTEGER DEFAULT NULL REFERENCES usuarios(id) ON DELETE CASCADE"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_pedidos_usuario_id ON pedidos (usuario_id)"
                )
                db.execSQL(
                    "UPDATE pedidos SET usuario_id = (SELECT id FROM usuarios ORDER BY id ASC LIMIT 1) WHERE usuario_id IS NULL"
                )
            }
        }

        @Volatile
        private var INSTANCE: ArtesaoDatabase? = null

        fun getInstance(context: Context): ArtesaoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArtesaoDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
