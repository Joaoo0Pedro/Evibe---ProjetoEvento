package com.example.projetoevento

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

// DAO dos eventos
@Dao
interface EventoDao {

    @Query("SELECT * FROM eventos ORDER BY id DESC")
    fun listarTodos(): Flow<List<Evento>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(evento: Evento): Long

    @Update
    suspend fun atualizar(evento: Evento)

    @Delete
    suspend fun excluir(evento: Evento)
}

// Representa uma publicação salva no banco
@androidx.room.Entity(tableName = "experiencias")
data class ExperienciaEntity(
    @androidx.room.PrimaryKey
    val id: String,
    val foto: ByteArray,
    val avaliacao: Int,
    val comentario: String,
    val eventoNome: String,
    val eventoId: Int?
)

// DAO das experiências
@Dao
interface ExperienciaDao {

    @Query("SELECT * FROM experiencias ORDER BY rowid DESC")
    fun listarTodas(): Flow<List<ExperienciaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(experiencia: ExperienciaEntity)

    @Update
    suspend fun atualizar(experiencia: ExperienciaEntity)

    @Query("DELETE FROM experiencias WHERE id = :id")
    suspend fun excluirPorId(id: String)
}

// Migração do banco versão 1 para versão 2
private val MIGRACAO_1_2 = object : Migration(1, 2) {

    override fun migrate(database: SupportSQLiteDatabase) {

        database.execSQL(
            """
            CREATE TABLE IF NOT EXISTS experiencias (
                id TEXT NOT NULL PRIMARY KEY,
                foto BLOB NOT NULL,
                avaliacao INTEGER NOT NULL,
                comentario TEXT NOT NULL,
                eventoNome TEXT NOT NULL,
                eventoId INTEGER
            )
            """.trimIndent()
        )
    }
}

// Migração do banco versão 2 para versão 3
private val MIGRACAO_2_3 = object : Migration(2, 3) {

    override fun migrate(database: SupportSQLiteDatabase) {

        database.execSQL(
            """
            ALTER TABLE eventos
            ADD COLUMN estado TEXT NOT NULL DEFAULT ''
            """.trimIndent()
        )
    }
}

@Database(
    entities = [
        Evento::class,
        ExperienciaEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class BancoDeDados : RoomDatabase() {

    abstract fun eventoDao(): EventoDao

    abstract fun experienciaDao(): ExperienciaDao

    companion object {

        @Volatile
        private var INSTANCE: BancoDeDados? = null

        fun getDatabase(context: Context): BancoDeDados {

            return INSTANCE ?: synchronized(this) {

                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    BancoDeDados::class.java,
                    "banco_eventos"
                )
                    .addMigrations(
                        MIGRACAO_1_2,
                        MIGRACAO_2_3
                    )
                    .build()

                INSTANCE = instancia

                instancia
            }
        }
    }
}