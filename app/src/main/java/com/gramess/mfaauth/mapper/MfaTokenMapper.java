package com.gramess.mfaauth.mapper;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.gramess.mfaauth.entity.MfaToken;

import java.util.List;

@Dao
public interface MfaTokenMapper
{
    @Insert
    void insert(MfaToken token);

    @Update
    void update(MfaToken token);

    @Delete
    void delete(MfaToken token);

    @Query("SELECT * FROM mfa_tokens ORDER BY created_at DESC")
    LiveData<List<MfaToken>> getAllTokens();

    @Query("SELECT * FROM mfa_tokens WHERE id = :id")
    LiveData<MfaToken> getTokenById(int id);

    @Query("DELETE FROM mfa_tokens")
    void deleteAll();
}
