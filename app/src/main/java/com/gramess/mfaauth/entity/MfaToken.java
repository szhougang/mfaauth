package com.gramess.mfaauth.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mfa_tokens")
public class MfaToken
{
    @PrimaryKey(autoGenerate = true)
    private int id;

    @NonNull
    private String name;

    private String account;

    @NonNull
    private String secret;

    private String issuer;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public MfaToken(@NonNull String name, String account, @NonNull String secret, String issuer)
    {
        this.name = name;
        this.account = account;
        this.secret = secret;
        this.issuer = issuer;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public int getId()
    {
        return id;
    }

    public void setId(int id)
    {
        this.id = id;
    }

    @NonNull
    public String getName()
    {
        return name;
    }

    public void setName(@NonNull String name)
    {
        this.name = name;
    }

    public String getAccount()
    {
        return account;
    }

    public void setAccount(String account)
    {
        this.account = account;
    }

    @NonNull
    public String getSecret()
    {
        return secret;
    }

    public void setSecret(@NonNull String secret)
    {
        this.secret = secret;
    }

    public String getIssuer()
    {
        return issuer;
    }

    public void setIssuer(String issuer)
    {
        this.issuer = issuer;
    }

    public long getCreatedAt()
    {
        return createdAt;
    }

    public void setCreatedAt(long createdAt)
    {
        this.createdAt = createdAt;
    }
}
