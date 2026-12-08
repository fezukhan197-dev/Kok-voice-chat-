package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        RoomEntity::class,
        RoomMemberEntity::class,
        RoomChatMessageEntity::class,
        FriendRelationEntity::class,
        DirectMessageEntity::class,
        NotificationEntity::class,
        WalletTransactionEntity::class,
        GreedyBetHistoryEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class KokDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun roomDao(): RoomDao
    abstract fun socialDao(): SocialDao

    companion object {
        @Volatile
        private var INSTANCE: KokDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN coins INTEGER NOT NULL DEFAULT 1000000000")
                db.execSQL("ALTER TABLE users ADD COLUMN vipTier TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE users ADD COLUMN lastDailyClaimAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN rocketCoins INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN rocketLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE room_members ADD COLUMN seatIndex INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE room_members ADD COLUMN vipTier TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wallet_transactions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE users SET coins = coins + 1000000000")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS greedy_bet_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId TEXT NOT NULL,
                        roomId TEXT NOT NULL,
                        gameName TEXT NOT NULL,
                        winningOption TEXT NOT NULL,
                        winningMultiplier INTEGER NOT NULL,
                        betsSummary TEXT NOT NULL,
                        totalBetCoins INTEGER NOT NULL,
                        payoutCoins INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN redeemedInviteCode TEXT")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN authProvider TEXT NOT NULL DEFAULT 'GOOGLE'")
                db.execSQL("ALTER TABLE users ADD COLUMN phoneNumber TEXT")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE users SET coins = coins + 500000000000000 WHERE coins < 8000000000000000000")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE users SET coins = 9000000000000000000 WHERE coins < 9000000000000000000")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "UPDATE users SET coins = 100000000000 WHERE LOWER(email) = 'fezukhan197@gmail.com' AND authProvider = 'GOOGLE' AND coins < 100000000000"
                )
            }
        }

        fun getInstance(context: Context): KokDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KokDatabase::class.java,
                    "kok_voice_chat.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
