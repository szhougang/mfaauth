package com.gramess.mfaauth.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.gramess.mfaauth.entity.MfaToken;
import com.gramess.mfaauth.database.MfaTokenRepository;

import java.util.List;

public class MfaTokenViewModel extends AndroidViewModel
{
    private final MfaTokenRepository repository;
    private final LiveData<List<MfaToken>> allTokens;

    public MfaTokenViewModel(@NonNull Application application)
    {
        super(application);
        repository = new MfaTokenRepository(application);
        allTokens = repository.getAllTokens();
    }

    public LiveData<List<MfaToken>> getAllTokens()
    {
        return allTokens;
    }

    public void insert(MfaToken token)
    {
        repository.insert(token);
    }

    public void update(MfaToken token)
    {
        repository.update(token);
    }

    public void delete(MfaToken token)
    {
        repository.delete(token);
    }

    public LiveData<MfaToken> getTokenById(int id)
    {
        return repository.getTokenById(id);
    }

    public void deleteAll()
    {
        repository.deleteAll();
    }
}
