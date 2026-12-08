# MFA Auth

一个Android应用，用于扫描和管理MFA（多因素认证）二维码令牌。

项目目录：`D:\Documents\android\MFAAuth`

## 功能特性

- 📷 扫描MFA二维码（otpauth://格式）
- 🔢 显示6位TOTP验证码
- ⏱️ 30秒倒计时刷新
- 💾 本地安全存储令牌
- 🎨 简洁直观的Material Design界面

## 技术栈

- **语言**: Java 17
- **最低SDK**: Android 7.0 (API 24)
- **目标SDK**: Android 14 (API 34)
- **编译SDK**: Android 14 (API 36)
- **UI框架**: Material Components 1.13.0
- **二维码扫描**: ZXing Android Embedded 4.3.0
- **数据库**: Room 2.6.1
- **架构**: MVVM + Repository

## 项目结构

```
app/src/main/java/com/gramess/mfascanner/
├── MFAScannerApp.java          # Application入口
├── data/                        # 数据层
│   ├── AppDatabase.java         # Room数据库
│   ├── MfaToken.java            # 令牌实体
│   ├── MfaTokenDao.java         # 数据访问对象
│   └── MfaTokenRepository.java  # 仓库类
├── ui/                          # 界面层
│   ├── MainActivity.java        # 主Activity
│   ├── MfaTokenAdapter.java     # RecyclerView适配器
│   └── MfaTokenViewModel.java   # ViewModel
└── util/                        # 工具类
    ├── Toast.java               # 自定义Toast
    └── TotpUtil.java            # TOTP工具类
```

## 权限

- `android.permission.CAMERA` - 用于扫描二维码

## 构建

```bash
./gradlew assembleDebug
```

## 打包发布版

```bash
./gradlew assembleRelease
```

## 安装

```bash
./gradlew installDebug
```

## 打包配置说明

项目采用与QRScanner相同的打包配置：

### 签名配置
- **keystore文件**：`app/keystore.jks`
- **P12证书**：`app/keystore.p12`
- **配置文件**：`keystore.properties`
- **密码**：qrscanner123
- **别名**：qrcodescanner

### 构建特性
- ✅ debug和release包使用相同签名
- ✅ 自动生成带时间戳的APK文件名
- ✅ BuildConfig包含构建信息
- ✅ 自定义APK输出格式：`mfaauth-版本号-构建类型-时间戳.apk`

### 构建信息
应用会自动生成以下BuildConfig字段：
- `MIN_SDK_VERSION` - 最小SDK版本
- `TARGET_SDK_VERSION` - 目标SDK版本
- `COMPILE_SDK_VERSION` - 编译SDK版本
- `BUILD_TIME` - 构建时间
- `GRADLE_VERSION` - Gradle版本
- `AGP_VERSION` - AGP版本

## 使用说明

1. 点击右下角的扫描按钮
2. 对准MFA二维码进行扫描
3. 令牌会自动添加到列表中
4. 每个令牌会显示当前的6位验证码
5. 验证码每30秒自动刷新

## 参考项目

本项目的Android风格参考自 [QRScanner](../QRScanner) 项目。

## 许可证

MIT License