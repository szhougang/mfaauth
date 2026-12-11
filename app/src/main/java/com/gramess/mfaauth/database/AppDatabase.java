package com.gramess.mfaauth.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.mapper.MfaTokenMapper;

@Database(entities = {MfaToken.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase
{
    private static volatile AppDatabase INSTANCE;

    /** v1 → v2：mfa_tokens 表新增 avatar_color 列（头像底色） */
    private final static Migration MIGRATION_1_2 = new Migration(1, 2)
    {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database)
        {
            database.execSQL("ALTER TABLE mfa_tokens ADD COLUMN avatar_color INTEGER NOT NULL DEFAULT 0");
        }
    };

    /** v2 → v3：mfa_tokens 表新增 updated_at 列（最后更新时间） */
    private final static Migration MIGRATION_2_3 = new Migration(2, 3)
    {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database)
        {
            database.execSQL("ALTER TABLE mfa_tokens ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0");
        }
    };

    /** v3 → v4：mfa_tokens 表新增 sort 列（排序值，默认 100） */
    private final static Migration MIGRATION_3_4 = new Migration(3, 4)
    {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase database)
        {
            database.execSQL("ALTER TABLE mfa_tokens ADD COLUMN sort INTEGER NOT NULL DEFAULT 100");
        }
    };

    public abstract MfaTokenMapper mfaTokenDao();

    public static AppDatabase getDatabase(final Context context)
    {
        if(INSTANCE == null)
        {
            synchronized(AppDatabase.class)
            {
                if(INSTANCE == null)
                {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "mfa_scanner_database")
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
