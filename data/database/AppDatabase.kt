package com.nammasanthe.ledger.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nammasanthe.ledger.data.dao.CustomerDao
import com.nammasanthe.ledger.data.dao.TransactionDao
import com.nammasanthe.ledger.data.entity.Customer
import com.nammasanthe.ledger.data.entity.Transaction

@Database(
    entities = [Customer::class, Transaction::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun customerDao(): CustomerDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "namma_santhe_ledger_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
