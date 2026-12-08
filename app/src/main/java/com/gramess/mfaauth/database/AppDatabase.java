package com.gramess.mfaauth.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.mapper.MfaTokenMapper;

@Database(entities = {MfaToken.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase
{
    private static volatile AppDatabase INSTANCE;

    public abstract MfaTokenMapper mfaTokenDao();

    public static AppDatabase getDatabase(final Context context)
    {
        if(INSTANCE == null)
        {
            synchronized(AppDatabase.class)
            {
                if(INSTANCE == null)
                {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "mfa_scanner_database").build();
                }
            }
        }
        return INSTANCE;
    }
}
