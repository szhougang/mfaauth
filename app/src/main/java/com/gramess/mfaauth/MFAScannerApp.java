package com.gramess.mfaauth;

import android.app.Application;

import com.gramess.mfaauth.util.AppActivity;
import com.gramess.mfaauth.util.AppContext;

public class MFAScannerApp extends Application
{
    @Override
    public void onCreate()
    {
        super.onCreate();

        AppActivity.init(this);
        AppContext.init(this);
    }
}
