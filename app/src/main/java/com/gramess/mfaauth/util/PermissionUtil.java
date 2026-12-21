package com.gramess.mfaauth.util;

import android.app.Activity;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.gramess.mfaauth.enums.CombineType;
import com.gramess.mfaauth.enums.PermissionState;

public final class PermissionUtil
{
    private PermissionUtil()
    {
        // 工具类，禁止实例化
    }

    /**
     * 是否拥有权限
     */
    public static boolean hasPermission(String permission)
    {
        return ContextCompat.checkSelfPermission(AppContext.getContext(), permission) == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    /**
     * 获取权限状态（通用版）
     *
     * 注意：
     * - activity 必须传 Activity，不能传 ApplicationContext
     * - 应在 requestPermissions 调用之后调用，首次未申请时结果不可靠
     */
    public static PermissionState getPermissionState(String permission)
    {
        if(hasPermission(permission))
        {
            return PermissionState.GRANTED;
        }

        Activity activity = AppActivity.getCurrentActivity();
        if(activity == null)
        {
            return PermissionState.PERMANENTLY_DENIED;
        }

        boolean rationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission);
        if(rationale)
        {
            return PermissionState.DENIED_ONCE;
        }
        else
        {
            return PermissionState.PERMANENTLY_DENIED;
        }
    }

    /**
     * AND：所有权限都必须通过
     */
    public static PermissionState getPermissionStateAll(String... permissions)
    {
        return getPermissionState(CombineType.ALL, permissions);
    }

    /**
     * OR：任意一个权限通过即可
     */
    public static PermissionState getPermissionStateAny(String... permissions)
    {
        return getPermissionState(CombineType.ANY, permissions);
    }

    /**
     * 获取多个权限的最终状态
     *
     * @param combineType 多权限判定方式
     * @param permissions 权限列表
     * @return 最终权限状态
     */
    public static PermissionState getPermissionState(CombineType combineType, String... permissions)
    {
        if(permissions == null || permissions.length == 0)
        {
            return PermissionState.GRANTED;
        }

        if(combineType == CombineType.ANY)
        {
            // OR：只要有一个授权成功
            for(String permission : permissions)
            {
                if(getPermissionState(permission) == PermissionState.GRANTED)
                {
                    return PermissionState.GRANTED;
                }
            }

            // 全都没授权，返回第一个非 GRANTED 状态
            return getPermissionState(permissions[0]);
        }

        // AND：全部授权才通过
        for(String permission : permissions)
        {
            PermissionState state = getPermissionState(permission);
            if(state != PermissionState.GRANTED)
            {
                return state;
            }
        }
        return PermissionState.GRANTED;
    }
}
