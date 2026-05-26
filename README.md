# Poker Assistant - 德州扑克辅助应用

一个 Android 平台上的德州扑克辅助应用，提供悬浮窗、实时牌局分析和策略推荐功能。

## 功能特性

- **悬浮窗显示** - 可移动的悬浮窗口，实时显示分析结果
- **OCR文字识别** - 集成 Google ML Kit 进行牌面文字识别
- **手牌强度分析** - 评估手牌和公共牌的组合强度
- **策略推荐** - 基于牌力、底池赔率提供下注建议（弃牌/跟注/加注/All-in）
- **实时更新** - 定期更新分析结果

## 技术栈

- **语言**: Kotlin
- **最低 SDK**: API 24 (Android 7.0)
- **目标 SDK**: API 34 (Android 14)
- **OCR**: Google ML Kit Text Recognition
- **UI**: Material Design Components

## 项目结构

```
app/src/main/java/com/pokerassistant/
├── MainActivity.kt              # 主活动，负责权限管理和服务启动
├── FloatingWindowService.kt     # 悬浮窗服务，管理悬浮窗生命周期
├── PokerGameState.kt            # 数据模型类
├── PokerOcrProcessor.kt         # OCR 图像识别处理器
└── PokerStrategyEngine.kt       # 策略引擎，计算推荐动作

app/src/main/res/
├── layout/
│   ├── activity_main.xml        # 主界面布局
│   └── floating_window.xml      # 悬浮窗布局
├── values/
│   ├── strings.xml              # 字符串资源
│   ├── colors.xml               # 颜色资源
│   ├── themes.xml               # 主题样式
│   └── ...
```

## 构建和运行

### 前置要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- Android SDK API 34
- JDK 17

### 构建步骤

1. 克隆或下载项目
2. 使用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 连接 Android 设备或启动模拟器
5. 点击 "Run" 按钮构建并安装应用

### 命令行构建

```bash
# Debug 构建
./gradlew assembleDebug

# Release 构建
./gradlew assembleRelease
```

## 使用说明

1. 启动应用
2. 点击 "开启悬浮窗" 按钮
3. 授予悬浮窗权限
4. 悬浮窗将显示在屏幕上，可以拖动调整位置
5. 打开德州扑克游戏应用，悬浮窗将显示分析结果
6. 点击悬浮窗上的 "×" 按钮或应用内的 "关闭悬浮窗" 来停止服务

## 注意事项

- **悬浮窗权限**: 首次使用需要授予悬浮窗权限
- **屏幕录制**: 为了实现完整功能，可能需要屏幕录制权限（当前版本使用模拟数据）
- **OCR 准确性**: OCR 识别准确性取决于游戏界面的设计和字体
- **合规性**: 使用此工具请确保遵守相应游戏平台的规则

## 当前状态

当前版本包含完整的框架和模拟数据展示功能。实际的屏幕捕获和 OCR 集成需要进一步适配具体的德州扑克应用界面。

## 扩展开发建议

1. 集成 MediaProjection API 实现屏幕捕获
2. 根据目标扑克应用的 UI 调整 OCR 区域裁剪
3. 训练或调整更精确的牌面识别模型
4. 增强策略引擎，集成更复杂的 GTO 策略
5. 添加历史牌局记录和统计功能

## 许可证

本项目仅供学习和研究使用。
