# MFA Auth

一个轻量的 MFA 双因子验证器（Android），通过扫描二维码添加 TOTP 令牌，本地生成并展示 6 位动态验证码，点击即可复制。

## 功能

- **扫码添加令牌**：调用 ZXing 扫描 `otpauth://` 二维码，自动解析 issuer / account / secret
- **TOTP 验证码**：本地实时计算（RFC 6238，30 秒周期），倒计时圆环显示剩余时间，逐秒自动刷新
- **令牌管理**：编辑账户名 / 密钥、删除令牌（带音效与确认）、头像按账户名着色区分
- **多语言**：简体中文 / 繁体中文（香港）/ 英文，跟随系统语言
- **深浅色适配**、Edge-to-edge 沉浸式状态栏（AppBarLayout 统一着色）

## 技术栈

| 项 | 说明 |
|---|---|
| 语言 | Java 17 |
| 最低支持 | Android 16（API 36） |
| target/compile SDK | 36 |
| UI | Material Components + ViewBinding + ConstraintLayout |
| 数据库 | Room（本地存储令牌与崩溃日志） |
| 扫码 | zxing-android-embedded |
| 构建 | Gradle 9.4.1 + AGP（release 签名构建，APK 自动命名 `mfaauth-版本-类型-时间戳.apk`） |

## 工程结构

```
app/src/main/java/com/gramess/mfaauth/
├── MFAScannerApp        # Application 入口（全局初始化）
├── crypto/              # Base32 编解码
├── database/            # Room 数据库与仓库（MfaTokenRepository）
├── entity/              # Room 实体（MfaToken）
├── mapper/              # Room DAO
├── service/             # 业务层（MfaTokenService）
├── ui/
│   ├── base/            # BaseActivity（Edge-to-edge / 状态栏统一处理）
│   ├── splash/          # 启动页
│   ├── main/            # 令牌列表主页
│   ├── edit/            # 令牌编辑页
│   └── about/           # 关于页（版本信息）
├── util/                # 工具类（TotpUtil、AppContext、SoundPlayer、Logger 等）
├── view/                # 自定义 View（CountdownRingView 倒计时圆环）
└── widget/              # 自定义控件（Toast、Loading、Alert、Tip、ActionSheet）
```

## 构建

```bash
# Debug 构建
./gradlew assembleDebug

# Release 构建（读取 keystore.properties 签名配置）
./gradlew assembleRelease
```

签名配置从项目根目录的 `keystore.properties` 读取（`storeFile` / `storePassword` / `keyAlias` / `keyPassword`），该文件不入库，请自行创建。

## 安全说明

- 密钥仅存储在本地 Room 数据库中，不上传任何服务器
- 验证码完全在设备本地计算
- 应用不申请网络、存储等敏感权限（仅相机权限用于扫码）
