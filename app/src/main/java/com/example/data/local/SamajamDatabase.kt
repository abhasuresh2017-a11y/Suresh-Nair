package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AuditLog
import com.example.data.model.FamilyMember
import com.example.data.model.Member
import com.example.data.model.UpdateRequest

@Database(
    entities = [
        Member::class,
        FamilyMember::class,
        UpdateRequest::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SamajamDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun familyMemberDao(): FamilyMemberDao
    abstract fun updateRequestDao(): UpdateRequestDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: SamajamDatabase? = null

        fun getDatabase(context: Context): SamajamDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SamajamDatabase::class.java,
                    "keraleeya_samajam_dombivli.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
