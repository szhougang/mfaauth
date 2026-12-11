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

    /** 头像底色（ARGB，随机分配后持久化） */
    @ColumnInfo(name = "avatar_color")
    private int avatarColor = 0;

    /** 排序值：列表按 sort asc, id desc 排序，默认 100 */
    @ColumnInfo(name = "sort")
    private int sort = 100;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    /** 最后更新时间（毫秒时间戳）：修改名称/账户/颁发者时刷新 */
    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    public MfaToken(@NonNull String name, String account, @NonNull String secret, String issuer)
    {
        this.name = name;
        this.account = account;
        this.secret = secret;
        this.issuer = issuer;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = this.createdAt;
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

    public int getAvatarColor()
    {
        return avatarColor;
    }
    public void setAvatarColor(int avatarColor)
    {
        this.avatarColor = avatarColor;
    }

    public int getSort()
    {
        return sort;
    }
    public void setSort(int sort)
    {
        this.sort = sort;
    }

    public long getCreatedAt()
    {
        return createdAt;
    }
    public void setCreatedAt(long createdAt)
    {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt()
    {
        return updatedAt;
    }
    public void setUpdatedAt(long updatedAt)
    {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString()
    {
        return "MfaToken{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", account='" + account + '\'' +
                ", secret='" + secret + '\'' +
                ", issuer='" + issuer + '\'' +
                ", avatarColor=" + avatarColor +
                ", sort=" + sort +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
