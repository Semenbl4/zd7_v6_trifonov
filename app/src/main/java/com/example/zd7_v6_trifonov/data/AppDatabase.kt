package com.example.zd7_v6_trifonov.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.concurrent.Executors

@Database(
    entities = [
        StudentEntity::class,
        TeacherEntity::class,
        SpecialtyEntity::class,
        StudentSpecialtyCrossRef::class,
        TeacherSpecialtyCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun collegeDao(): CollegeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "college_database"
                )
                    .allowMainThreadQueries()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            Executors.newSingleThreadExecutor().execute {
                                db.execSQL("INSERT INTO specialties (specialtyId, name) VALUES ('09.02.07', 'Информационные системы и программирование')")
                                db.execSQL("INSERT INTO specialties (specialtyId, name) VALUES ('09.02.06', 'Сетевое и системное администрирование')")
                                db.execSQL("INSERT INTO specialties (specialtyId, name) VALUES ('09.02.02', 'Компьютерные сети')")
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}