# AI 驱动智能锁屏原型

基于 Android 原生开发的智能锁屏应用原型，适用于谷歌原生 Android 10~14 系统。

## 项目简介

本项目是一个用于入职测试的智能锁屏原型应用，演示了如何在谷歌原生 Android 系统上实现亮屏自动弹出锁屏页的功能。应用采用纯 Kotlin 开发，使用 XML 布局 + View Binding，不依赖 Compose。

## 功能列表

- **自动锁屏**：屏幕亮起时自动弹出全屏模拟锁屏页
- **实时时间显示**：顶部显示大号实时时间（HH:mm:ss），每秒刷新
- **日期显示**：时间下方显示当前日期（yyyy年MM月dd日 星期几）
- **动态内容区域**：居中卡片式内容区，支持 AI 动态内容展示
- **后台服务**：前台服务保活，监听屏幕状态广播
- **权限适配**：完整适配 Android 10~14 系统权限与后台限制

## 运行环境与依赖

- **开发工具**：Android Studio Hedgehog 或更高版本
- **JDK**：JDK 17
- **最低 SDK**：API 26 (Android 8.0)
- **目标 SDK**：API 34 (Android 14)
- **Kotlin**：1.9.x
- **Gradle**：8.4+
- **AGP**：9.1.1

### 核心依赖

| 库 | 版本 | 用途 |
|---|---|---|
| androidx-core-ktx | 1.12.0 | Kotlin 扩展 |
| androidx.appcompat | 1.6.1 | 兼容性支持 |
| material | 1.11.0 | Material Design |
| constraintlayout | 2.1.4 | 响应式布局 |
| lifecycle-runtime-ktx | 2.7.0 | 生命周期管理 |

## 安装步骤

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd SmartLockScreen
   ```

2. **打开项目**
   - 使用 Android Studio 打开项目根目录
   - 等待 Gradle 同步完成

3. **构建安装**
   - 连接 Android 设备或启动模拟器
   - 点击 Run 或使用快捷键 Shift+F10

## 使用说明

1. **首次启动**
   - 应用会检查悬浮窗权限
   - 如未开启，跳转到系统设置页面授权

2. **启动锁屏服务**
   - 点击主界面「启动锁屏服务」按钮
   - 服务启动后会在通知栏显示运行状态

3. **体验锁屏**
   - 按电源键锁屏
   - 再次点亮屏幕时，自动弹出模拟锁屏页
   - 锁屏页显示实时时间和日期
   - 点击底部按钮返回主界面

4. **停止服务**
   - 再次点击主界面按钮即可停止服务

## 谷歌系统权限说明

为确保应用在谷歌原生 Android 系统上长期稳定运行，需要开启以下关键权限：

### 1. 悬浮窗权限（SYSTEM_ALERT_WINDOW）

- **作用**：允许应用在其它应用上层绘制窗口，是实现锁屏页的基础
- **路径**：设置 → 应用 → 智能锁屏 → 悬浮窗 → 允许
- **必要性**：必须开启，否则无法弹出锁屏页

### 2. 通知权限（POST_NOTIFICATIONS）

- **作用**：允许应用发送前台服务通知，保持服务可见
- **路径**：设置 → 应用 → 智能锁屏 → 通知 → 允许
- **必要性**：Android 13+ 必须开启，否则服务会被系统停止

### 3. 电池优化白名单

- **作用**：允许应用在后台长时间运行不受限制
- **路径**：设置 → 应用 → 智能锁屏 → 电池 → 不优化
- **必要性**：建议开启，避免系统省电策略影响服务

### 4. 自启动权限

- **作用**：允许应用在设备重启后自动启动服务
- **路径**：设置 → 应用 → 智能锁屏 → 自启动 → 允许
- **必要性**：建议开启，确保重启后服务自动恢复

## 项目结构

```
SmartLockScreen/
├── app/
│   ├── src/main/
│   │   ├── java/com/yourname/smartlockscreen/
│   │   │   ├── MainActivity.kt           # 主界面 Activity
│   │   │   ├── LockScreenActivity.kt     # 锁屏页 Activity
│   │   │   ├── LockScreenService.kt      # 前台服务
│   │   │   ├── ScreenStatusReceiver.kt   # 屏幕状态广播接收器
│   │   │   └── PermissionUtils.kt       # 权限工具类
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml     # 主界面布局
│   │   │   │   └── activity_lock_screen.xml  # 锁屏页布局
│   │   │   ├── drawable/
│   │   │   │   ├── lockscreen_background.xml
│   │   │   │   └── card_blur_background.xml
│   │   │   └── values/
│   │   │       ├── colors.xml
│   │   │       ├── strings.xml
│   │   │       └── themes.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/libs.versions.toml
```

## 技术栈

- **语言**：Kotlin
- **UI**：XML 布局 + View Binding
- **架构**：单 Activity 架构
- **并发**：Kotlin Coroutines + LifecycleScope
- **服务**：Foreground Service
- **广播**：Dynamic BroadcastReceiver
- **构建**：Kotlin DSL (build.gradle.kts)
- **依赖管理**：Version Catalog (libs.versions.toml)