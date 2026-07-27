package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.CrmDao
import com.example.data.entity.ActivityLogEntity
import com.example.data.entity.ClientEntity
import com.example.data.entity.CompanyEntity
import com.example.data.entity.ContractorEntity
import com.example.data.entity.DealEntity
import com.example.data.entity.InvoiceEntity
import com.example.data.entity.LeadEntity
import com.example.data.entity.MeetingEntity
import com.example.data.entity.NoteEntity
import com.example.data.entity.PaymentEntity
import com.example.data.entity.TaskEntity

@Database(
    entities = [
        ClientEntity::class, 
        TaskEntity::class, 
        MeetingEntity::class, 
        InvoiceEntity::class,
        CompanyEntity::class,
        LeadEntity::class,
        PaymentEntity::class,
        ActivityLogEntity::class,
        NoteEntity::class,
        ContractorEntity::class,
        DealEntity::class
    ], 
    version = 9, 
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun crmDao(): CrmDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * v8 -> v9: adds the Contractor + Deal tables (brokerage feature) and links
         * invoices to deals. This is a REAL migration -- it preserves existing data.
         * Do not switch this back to fallbackToDestructiveMigration; every future
         * schema change from here on should get its own Migration object, since this
         * app's data (clients, leads, commission history) is business-critical.
         */
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `contractors` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `phone` TEXT NOT NULL DEFAULT '',
                        `whatsapp` TEXT NOT NULL DEFAULT '',
                        `email` TEXT NOT NULL DEFAULT '',
                        `skills` TEXT NOT NULL DEFAULT '',
                        `rateInfo` TEXT NOT NULL DEFAULT '',
                        `availability` TEXT NOT NULL DEFAULT 'Available',
                        `rating` REAL NOT NULL DEFAULT 0,
                        `notes` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `isArchived` INTEGER NOT NULL DEFAULT 0,
                        `isFavorite` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_contractors_name` ON `contractors` (`name`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `deals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `clientId` INTEGER NOT NULL,
                        `clientName` TEXT NOT NULL,
                        `contractorId` INTEGER,
                        `contractorName` TEXT NOT NULL DEFAULT '',
                        `description` TEXT NOT NULL DEFAULT '',
                        `dealValue` REAL NOT NULL DEFAULT 0,
                        `commissionType` TEXT NOT NULL DEFAULT 'PERCENT',
                        `commissionValue` REAL NOT NULL DEFAULT 0,
                        `commissionAmount` REAL NOT NULL DEFAULT 0,
                        `contractorPayout` REAL NOT NULL DEFAULT 0,
                        `status` TEXT NOT NULL DEFAULT 'Proposed',
                        `invoiceId` INTEGER,
                        `notes` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_deals_clientId` ON `deals` (`clientId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_deals_contractorId` ON `deals` (`contractorId`)")

                db.execSQL("ALTER TABLE `invoices` ADD COLUMN `dealId` INTEGER")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "crm_database"
                )
                .addMigrations(MIGRATION_8_9)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
