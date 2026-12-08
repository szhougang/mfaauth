package com.gramess.mfaauth.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.database.MfaTokenRepository;
import com.gramess.mfaauth.util.AppContext;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MfaTokenViewModel extends AndroidViewModel
{
    private final MfaTokenRepository repository;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    /** 内存缓存：getAllTokens() 直接返回它；loadTokens() 从数据库刷新 */
    private List<MfaToken> tokens = new ArrayList<>();

    public MfaTokenViewModel(@NonNull Application application)
    {
        super(application);
        repository = new MfaTokenRepository(application);
    }

    /**
     * 获取令牌列表（内存缓存）。
     * <p>
     * 注意：返回的是缓存引用，数据库变化需调用 {@link #loadTokens(Runnable)} 刷新。
     */
    public List<MfaToken> getAllTokens()
    {
        return tokens;
    }

    /**
     * 从数据库异步加载令牌列表，完成后在主线程回调。
     */
    public void loadTokens(Runnable onLoaded)
    {
        executor.execute(() -> {
            tokens = repository.getAllTokens();
            AppContext.post(onLoaded);
        });
    }

    /**
     * 异步按 id 加载令牌，完成后在主线程回调；查不到时回调 null
     */
    public void getTokenById(int id, java.util.function.Consumer<MfaToken> onLoaded)
    {
        executor.execute(() -> AppContext.post(() -> onLoaded.accept(repository.getTokenById(id))));
    }

    /**
     * 插入并在写库完成后回调（主线程）
     */
    public void insert(MfaToken token, Runnable onComplete)
    {
        repository.insert(token, onComplete);
    }

    public void update(MfaToken token)
    {
        repository.update(token);
    }

    /**
     * 删除并在写库完成后回调（主线程）
     */
    public void delete(MfaToken token, Runnable onComplete)
    {
        repository.delete(token, onComplete);
    }

    public void deleteAll()
    {
        repository.deleteAll();
    }
}
