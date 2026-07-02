package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Fazenda::class,
        Pasto::class,
        Animal::class,
        Categoria::class,
        PesagemAnimal::class,
        MovimentacaoAnimal::class,
        Nascimento::class,
        ReproducaoAcasalamento::class,
        SanidadeMedicamento::class,
        ProtocoloIATF::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GadoProDatabase : RoomDatabase() {

    abstract fun gadoProDao(): GadoProDao

    companion object {
        @Volatile
        private var INSTANCE: GadoProDatabase? = null

        fun getDatabase(context: Context): GadoProDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GadoProDatabase::class.java,
                    "gadopro_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
