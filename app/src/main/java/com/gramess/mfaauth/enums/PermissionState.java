package com.gramess.mfaauth.enums;

public enum PermissionState
{
    /** 已授权 */
    GRANTED,

    /** 未授权（包含未申请、拒绝一次、永久拒绝的完整状态由其他字段判断） */
    DENIED,

    /** 拒绝一次，仍可再次申请 */
    DENIED_ONCE,

    /** 永久拒绝，需要引导用户去设置页 */
    PERMANENTLY_DENIED
}
