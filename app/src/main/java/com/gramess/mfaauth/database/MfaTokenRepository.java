package com.gramess.mfaauth.database;

import android.app.Application;

import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.mapper.MfaTokenMapper;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MfaTokenRepository
{
    private final MfaTokenMapper mfaTokenMapper;
    private final ExecutorService executorService;

    public MfaTokenRepository(Application application)
    {
        AppDatabase db = AppDatabase.getDatabase(application);
        mfaTokenMapper = db.mfaTokenDao();
        executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * 同步查询全部令牌——必须在后台线程调用
     */
    public List<MfaToken> getAllTokens()
    {
        return mfaTokenMapper.getAllTokens();
    }

    /**
     * 同步按 id 查询——必须在后台线程调用
     */
    public MfaToken getTokenById(int id)
    {
        return mfaTokenMapper.getTokenById(id);
    }

    public void insert(MfaToken token)
    {
        executorService.execute(() -> mfaTokenMapper.insert(token));
    }

    /**
     * 插入并在写库完成后回调（回调仍在后台线程，由调用方自行切线程）
     */
    public void insert(MfaToken token, Runnable onComplete)
    {
        executorService.execute(() -> {
            mfaTokenMapper.insert(token);
            onComplete.run();
        });
    }

    public void update(MfaToken token)
    {
        executorService.execute(() -> mfaTokenMapper.update(token));
    }

    public void delete(MfaToken token)
    {
        executorService.execute(() -> mfaTokenMapper.delete(token));
    }

    /**
     * 删除并在写库完成后回调（回调仍在后台线程，由调用方自行切线程）
     */
    public void delete(MfaToken token, Runnable onComplete)
    {
        executorService.execute(() -> {
            mfaTokenMapper.delete(token);
            onComplete.run();
        });
    }

    public void deleteAll()
    {
        executorService.execute(() -> mfaTokenMapper.deleteAll());
    }
}
