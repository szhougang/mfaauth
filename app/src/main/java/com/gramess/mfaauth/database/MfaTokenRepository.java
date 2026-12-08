package com.gramess.mfaauth.database;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.mapper.MfaTokenMapper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MfaTokenRepository
{
    private final MfaTokenMapper mfaTokenMapper;
    private final LiveData<List<MfaToken>> allTokens;
    private final ExecutorService executorService;

    public MfaTokenRepository(Application application)
    {
        AppDatabase db = AppDatabase.getDatabase(application);
        mfaTokenMapper = db.mfaTokenDao();
        allTokens = mfaTokenMapper.getAllTokens();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<MfaToken>> getAllTokens()
    {
        return allTokens;
    }

    public LiveData<MfaToken> getTokenById(int id)
    {
        return mfaTokenMapper.getTokenById(id);
    }

    public void insert(MfaToken token)
    {
        executorService.execute(() -> mfaTokenMapper.insert(token));
    }

    public void update(MfaToken token)
    {
        executorService.execute(() -> mfaTokenMapper.update(token));
    }

    public void delete(MfaToken token)
    {
        executorService.execute(() -> mfaTokenMapper.delete(token));
    }

    public void deleteAll()
    {
        executorService.execute(() -> mfaTokenMapper.deleteAll());
    }
}
