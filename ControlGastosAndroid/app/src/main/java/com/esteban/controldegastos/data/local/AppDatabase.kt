package com.esteban.controldegastos.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.esteban.controldegastos.data.local.dao.*
import com.esteban.controldegastos.data.local.entities.*

@Database(
    entities = [Usuario::class, GrupoCategoria::class, Categoria::class, Gasto::class],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun grupoCategoriaDao(): GrupoCategoriaDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun gastoDao(): GastoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // SQLite no soporta DROP COLUMN, recreamos la tabla sin dispositivoId
                database.execSQL("CREATE TABLE usuarios_new (id TEXT NOT NULL, nombre TEXT NOT NULL, PRIMARY KEY(id))")
                database.execSQL("INSERT INTO usuarios_new (id, nombre) SELECT id, nombre FROM usuarios")
                database.execSQL("DROP TABLE usuarios")
                database.execSQL("ALTER TABLE usuarios_new RENAME TO usuarios")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "control_gastos.db"
                )
                .addMigrations(MIGRATION_1_2)
                .build().also { INSTANCE = it }
            }
        }
    }
}
