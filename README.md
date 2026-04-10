# 陪伴打卡 Android App

一款帮助家长坚持高质量陪伴的每日打卡应用。

## 功能特性

- **今日打卡**：按早晨/日间/晚间/每周四个时间段展示陪伴任务
- **核心任务标记**：区分核心任务和加分任务
- **话术速查**：提供鼓励、情绪冲突、大人犯错、孩子犯错等场景的话术参考
- **统计图表**：热力图展示打卡记录，连续天数统计
- **提醒设置**：可设置早晨/晚间打卡提醒

## 技术栈

- **语言**：Kotlin
- **UI**：Jetpack Compose + Material Design 3
- **架构**：MVVM + Clean Architecture
- **依赖注入**：Hilt
- **数据库**：Room
- **导航**：Navigation Compose
- **异步**：Kotlin Coroutines + Flow
- **提醒**：AlarmManager + BroadcastReceiver

## 项目结构

```
app/src/main/java/com/accompany/checkin/
├── data/
│   ├── local/          # Room 数据库、DAO、实体
│   └── repository/    # Repository 实现
├── di/                 # Hilt 依赖注入模块
├── domain/
│   ├── model/          # 领域模型
│   └── repository/     # Repository 接口
├── service/            # AlarmReceiver, BootReceiver
├── ui/
│   ├── components/     # 可复用组件
│   ├── navigation/     # 导航配置
│   ├── screens/        # 各页面
│   └── theme/           # 主题配置
└── util/               # 工具类
```

## 环境要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 34
- Gradle 8.4

## 构建项目

### 方式一：使用 Android Studio

1. 打开 Android Studio
2. 选择 File > Open
3. 选择项目根目录
4. 等待 Gradle 同步完成
5. 点击 Run 按钮运行

### 方式二：命令行构建

```bash
# 同步 Gradle Wrapper
./gradlew wrapper

# 构建 Debug APK
./gradlew assembleDebug

# 构建 Release APK（需要签名配置）
./gradlew assembleRelease
```

## 配置签名

Release 构建需要配置签名密钥。详见 [签名配置说明.md](./签名配置说明.md)

## 生成签名密钥

```bash
keytool -genkey -v -keystore app-release.jks \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -alias accompany-checkin
```

## 预置数据

App 首次启动时会自动创建默认任务和话术：

### 默认任务

| 时间段 | 任务名称 | 优先级 |
|--------|----------|--------|
| 早晨 | 晨间特别连接（1分钟） | 核心 |
| 早晨 | 惯例表引导 | 核心 |
| 日间 | 特别时光（周二/周四） | 加分 |
| 日间 | 描述式鼓励（至少1次） | 核心 |
| 日间 | 情绪优先于任务 | 核心 |
| 晚间 | 睡前连接（5分钟） | 核心 |
| 晚间 | 写入家庭会议册 | 加分 |
| 每周 | 家庭会议（周日） | 核心 |

### 默认话术

- **鼓励类**：描述式鼓励、感谢表达、能力认可
- **情绪冲突类**：情绪确认、情绪映射
- **大人犯错类**：道歉表达、修复时刻
- **孩子犯错类**：非惩罚性引导、分离行为与人格

## 权限说明

| 权限 | 用途 |
|------|------|
| POST_NOTIFICATIONS | 发送打卡提醒通知 |
| SCHEDULE_EXACT_ALARM | 设置精确闹钟提醒 |
| RECEIVE_BOOT_COMPLETED | 设备重启后恢复提醒 |
| VIBRATE | 通知震动反馈 |

## 版本信息

- **versionCode**: 1
- **versionName**: 1.0.0
- **minSdk**: 26 (Android 8.0)
- **targetSdk**: 34 (Android 14)

## 许可证

本项目仅供个人学习使用。

---

如有问题或建议，请提交 Issue。
