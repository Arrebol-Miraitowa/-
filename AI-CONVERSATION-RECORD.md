# AI 对话记录文档

## 项目信息

- **项目名称**：AI 驱动智能锁屏原型
- **开发目的**：入职测试 - 展示 Android 原生开发能力
- **包名**：com.yourname.smartlockscreen
- **开发时间**：2026-04-25

---

## 使用的 AI 工具

- **工具名称**：Trae IDE (MiniMax-M2)
- **工具类型**：AI 代码助手
- **使用方式**：通过自然语言描述需求，AI 协助完成项目开发

---

## 关键开发环节 Prompt 与实现要点

### 一、项目整体需求与配置

#### Prompt

```
我需要创建一个「AI 驱动智能锁屏原型」Android 项目：
- 开发语言：Kotlin
- 项目模板：Empty Activity（后续手动改造为 Views 布局，不使用 Compose）
- 包名：com.yourname.smartlockscreen
- 最低 SDK：API 26 (Android 8.0)
- 目标 SDK：API 34 (Android 14)
- 构建语言：Kotlin DSL (build.gradle.kts)
```

#### 实现要点

1. **项目结构规划**
   - 将 Groovy DSL (build.gradle) 转换为 Kotlin DSL (build.gradle.kts)
   - 使用 Version Catalog (libs.versions.toml) 管理依赖
   - 配置 View Binding 替代 Compose

2. **build.gradle.kts 配置关键点**
   ```kotlin
   android {
       namespace = "com.yourname.smartlockscreen"
       compileSdk = 34

       defaultConfig {
           applicationId = "com.yourname.smartlockscreen"
           minSdk = 26
           targetSdk = 34
       }

       buildFeatures {
           viewBinding = true
       }
   }
   ```

3. **依赖配置**
   - 移除 Compose 依赖
   - 添加 Material Design、ConstraintLayout、Lifecycle 组件

---

### 二、锁屏 UI 设计与实现

#### Prompt

```
实现一个全屏的模拟锁屏 Activity，命名为 LockScreenActivity，使用 XML 布局 + Kotlin。

功能与 UI 要求：
1. 界面：沉浸式全屏，隐藏状态栏和导航栏；深色渐变背景；顶部实时时间；日期显示；居中动态内容卡片；底部按钮
2. 技术：ConstraintLayout、View Binding、Coroutine + LifecycleScope、全屏 Window flags
```

#### 实现要点

1. **activity_lock_screen.xml 布局结构**
   - 根布局：ConstraintLayout + 深蓝到黑色渐变背景
   - 顶部：TextView 显示时间 (72sp)，每秒刷新
   - 中部：CardView 毛玻璃效果卡片 (30% 透明度白色背景 + 24dp 圆角)
   - 底部：MaterialButton

2. **LockScreenActivity.kt 核心逻辑**
   ```kotlin
   class LockScreenActivity : AppCompatActivity() {
       private lateinit var binding: ActivityLockScreenBinding

       private fun setupFullscreen() {
           WindowCompat.setDecorFitsSystemWindows(window, false)
           val controller = WindowInsetsControllerCompat(window, binding.root)
           controller.hide(WindowInsetsCompat.Type.systemBars())
           controller.systemBarsBehavior =
               WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
       }

       private fun setupTimeUpdates() {
           lifecycleScope.launch(Dispatchers.Main) {
               while (true) {
                   delay(1000)
                   updateTimeAndDate()
               }
           }
       }
   }
   ```

3. **毛玻璃效果实现**
   - 使用 CardView + 半透明背景 (#40FFFFFF)
   - 圆角 24dp
   - 无阴影 (elevation=0dp)

---

### 三、屏幕广播与前台服务核心逻辑

#### Prompt

```
实现一个前台服务和广播接收器，监听屏幕亮/熄状态，并在亮屏时弹出 LockScreenActivity：
1. LockScreenService：动态注册 BroadcastReceiver，监听 SCREEN_ON/SCREEN_OFF，显示前台通知
2. ScreenStatusReceiver：收到 SCREEN_ON 时启动 LockScreenActivity
3. 权限适配：悬浮窗权限判断、后台 Activity 启动限制
```

#### 实现要点

1. **LockScreenService.kt 架构**
   ```kotlin
   class LockScreenService : Service() {
       private lateinit var screenStatusReceiver: BroadcastReceiver

       override fun onCreate() {
           super.onCreate()
           createNotificationChannel()
           registerScreenReceiver()
           startForeground(NOTIFICATION_ID, buildNotification())
       }

       private fun registerScreenReceiver() {
           screenStatusReceiver = ScreenStatusReceiver()
           val filter = IntentFilter().apply {
               addAction(Intent.ACTION_SCREEN_ON)
               addAction(Intent.ACTION_SCREEN_OFF)
           }
           registerReceiver(screenStatusReceiver, filter)
       }

       override fun onDestroy() {
           super.onDestroy()
           unregisterReceiver(screenStatusReceiver)
       }
   }
   ```

2. **ScreenStatusReceiver.kt**
   ```kotlin
   class ScreenStatusReceiver : BroadcastReceiver() {
       override fun onReceive(context: Context, intent: Intent) {
           if (intent.action == Intent.ACTION_SCREEN_ON) {
               val lockScreenIntent = Intent(context, LockScreenActivity::class.java).apply {
                   addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                   addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
               }
               context.startActivity(lockScreenIntent)
           }
       }
   }
   ```

3. **AndroidManifest.xml 配置**
   - FOREGROUND_SERVICE 权限
   - FOREGROUND_SERVICE_SPECIAL_USE 类型
   - specialUse 属性指定 lockscreen 子类型
   - LockScreenActivity 设置 showOnLockScreen="true" 和 turnScreenOn="true"

---

### 四、权限适配与谷歌系统保活

#### Prompt

```
需要实现的权限适配逻辑：
- 悬浮窗权限（SYSTEM_ALERT_WINDOW）判断与跳转设置页
- 适配 Android 10+ 后台 Activity 启动限制
- 电池优化白名单建议
```

#### 实现要点

1. **PermissionUtils.kt 权限检查与请求**
   ```kotlin
   object PermissionUtils {
       fun hasOverlayPermission(context: Context): Boolean {
           return Settings.canDrawOverlays(context)
       }

       fun requestOverlayPermission(context: Context) {
           val intent = Intent(
               Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
               Uri.parse("package:${context.packageName}")
           ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
           context.startActivity(intent)
       }

       fun hasNotificationPermission(context: Context): Boolean {
           return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
               // Android 13+ 检查通知权限
           } else true
       }
   }
   ```

2. **Android 10+ 后台启动限制适配**
   - Android 10 (API 29) 开始限制后台启动 Activity
   - 锁屏场景下使用特定 Activity flags 组合
   - 设置 showOnLockScreen 和 turnScreenOn 属性

3. **前台通知保活机制**
   - 创建低优先级通知频道
   - 设置 ongoing=true 防止滑动清除
   - 通知点击跳转到主界面

---

### 五、README 与 APK 构建

#### Prompt

```
请生成：
1. 项目 README.md（项目简介、功能、权限说明等）
2. APK 构建配置与步骤说明
```

#### 实现要点

1. **README.md 包含内容**
   - 项目简介
   - 功能列表
   - 运行环境与依赖（表格形式）
   - 安装步骤
   - 使用说明
   - 谷歌系统权限说明（详细路径）
   - 项目结构树
   - 技术栈

2. **APK 构建配置**
   - app/build.gradle.kts 配置 debug 签名
   - buildTypes 配置 minifyEnabled
   - output 路径 app/release/

---

## 开发总结

本次开发完整实现了「AI 驱动智能锁屏原型」项目，涵盖了：

1. **项目架构**：纯 Kotlin + XML 布局 + View Binding，遵循 Android 最佳实践
2. **锁屏 UI**：沉浸式全屏、实时时间更新、毛玻璃卡片效果
3. **服务保活**：前台服务 + 屏幕广播接收器，稳定监听屏幕状态
4. **权限适配**：完整处理悬浮窗、通知、电池优化等权限
5. **谷歌系统兼容**：适配 Android 10~14 后台限制和权限变化

项目代码规范，注释清晰，适合作为入职能力展示。