# APK 构建与发布指南

## 从 Android Studio 生成 APK

### Debug 版本

1. **打开项目**
   - Android Studio → Open → 选择项目根目录
   - 等待 Gradle 同步完成

2. **选择构建变体**
   - 底部 Build Variants 面板
   - 选择 `app` → `debug`

3. **构建 APK**
   - 菜单 Build → Build Bundle(s) / APK(s) → Build APK(s)
   - 或者使用快捷键 Ctrl+F9 (Build Project) 然后 Ctrl+F10 (Generate APK)

4. **找到 APK 文件**
   - Build 完成后，底部会显示 "APK(s) generated successfully"
   - 点击 "locate" 或导航到:
   ```
   app/build/outputs/apk/debug/SmartLockScreen-1.0.apk
   ```

### Release 版本

1. **配置签名密钥**
   - 首次构建需要创建签名密钥：
   - 菜单 Build → Generate Signed Bundle / APK
   - 选择 APK → Create new
   - 填写密钥库信息：
     - Key store path: `app/release-keystore.jks`
     - Password: 设置密码
     - Key alias: smartlock
     - Key password: 设置密码

2. **构建 Release APK**
   - 选择构建变体: `app` → `release`
   - 选择刚才创建的签名密钥
   - 点击 Create 生成 APK

3. **找到 Release APK**
   ```
   app/build/outputs/apk/release/SmartLockScreen-1.0.apk
   ```

## 使用命令行构建

### 前提条件

确保已配置 ANDROID_HOME 环境变量：

```bash
# Windows PowerShell
$env:ANDROID_HOME = "C:\Users\<用户名>\AppData\Local\Android\Sdk"

# macOS / Linux
export ANDROID_HOME=~/Android/Sdk
```

### 构建 Debug APK

```bash
cd SmartLockScreen
./gradlew assembleDebug
```

### 构建 Release APK

```bash
./gradlew assembleRelease
```

### 清理构建

```bash
./gradlew clean
```

## 发布到 GitHub Release

### 步骤 1: 创建 GitHub Release

1. 打开 GitHub 仓库页面
2. 点击 Releases → Draft a new release
3. 填写版本信息 (例如 v1.0.0)
4. 点击 "Attach binaries" 上传 APK 文件

### 步骤 2: 使用 GitHub Actions 自动构建 (可选)

创建 `.github/workflows/build.yml`:

```yaml
name: Build APK

on:
  push:
    branches: [main]
  pull_request:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: 17

      - name: Setup Android SDK
        uses: android-actions/setup-android@v2

      - name: Build debug APK
        run: ./gradlew assembleDebug

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: debug-apk
          path: app/build/outputs/apk/debug/SmartLockScreen-*.apk
```

## 签名配置说明

### debug 签名

默认使用 Android Studio 自动生成的 debug 签名：
- 密钥库: `~/.android/debug.keystore`
- 别名: androiddebugkey
- 密码: android

### release 签名

release 构建需要配置签名密钥：

1. **创建密钥库** (如尚无密钥库):
   ```bash
   keytool -genkey -v -keystore release-keystore.jks \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -alias smartlock
   ```

2. **配置签名** (app/build.gradle.kts):
   ```kotlin
   signingConfigs {
       create("release") {
           storeFile = file("release-keystore.jks")
           storePassword = "your-password"
           keyAlias = "smartlock"
           keyPassword = "your-password"
       }
   }
   ```

3. **使用 CI 环境变量** (推荐):
   ```kotlin
   signingConfig = signingConfigs.create("release") {
       storeFile = file("release-keystore.jks")
       storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "default"
       keyAlias = System.getenv("KEY_ALIAS") ?: "smartlock"
       keyPassword = System.getenv("KEY_PASSWORD") ?: "default"
   }
   ```

## 输出目录结构

```
app/build/outputs/
├── apk/
│   ├── debug/
│   │   └── SmartLockScreen-1.0.apk
│   └── release/
│       └── SmartLockScreen-1.0.apk
├── bundle/
│   ├── debug/
│   │   └── app-debug.aab
│   └── release/
│       └── app-release.aab
└── logs/
```