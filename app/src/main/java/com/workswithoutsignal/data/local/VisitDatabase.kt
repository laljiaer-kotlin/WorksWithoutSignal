package com.workswithoutsignal.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [VisitEntity::class], version = 1, exportSchema = false)
abstract class VisitDatabase : RoomDatabase() {
    abstract fun visitDao(): VisitDao
}
