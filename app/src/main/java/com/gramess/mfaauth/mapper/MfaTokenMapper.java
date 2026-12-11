package com.gramess.mfaauth.mapper;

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

    /**
     * 同步查询全部令牌——必须在后台线程调用（Room 禁止主线程访问数据库）
     */
    @Query("SELECT * FROM mfa_tokens ORDER BY sort ASC, id DESC")
    List<MfaToken> getAllTokens();

    /**
     * 同步按 id 查询——必须在后台线程调用（Room 禁止主线程访问数据库）
     */
    @Query("SELECT * FROM mfa_tokens WHERE id = :id")
    MfaToken getTokenById(int id);

    @Query("DELETE FROM mfa_tokens")
    void deleteAll();
}
