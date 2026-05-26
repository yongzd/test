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

## 扩展开发指南

### 1. 集成 MediaProjection API 实现屏幕捕获

#### 实现步骤：
1. 在 `MainActivity` 中添加屏幕录制权限请求
2. 创建 `ScreenCaptureManager` 类管理屏幕捕获
3. 定时获取屏幕截图并传递给 OCR 处理器

#### 代码示例：
```kotlin
class ScreenCaptureManager(
    private val context: Context,
    private val resultCode: Int,
    private val data: Intent
) {
    private var mediaProjection: MediaProjection? = null
    private var imageReader: ImageReader? = null
    private var virtualDisplay: VirtualDisplay? = null

    fun startCapture(width: Int, height: Int, dpi: Int) {
        val mediaProjectionManager = 
            context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data)
        
        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        
        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "ScreenCapture",
            width, height, dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, null
        )
    }

    fun getLatestBitmap(): Bitmap? {
        val image = imageReader?.acquireLatestImage() ?: return null
        // 转换 Image 为 Bitmap
        val buffer = image.planes[0].buffer
        val pixelStride = image.planes[0].pixelStride
        val rowStride = image.planes[0].rowStride
        val rowPadding = rowStride - pixelStride * width
        
        val bitmap = Bitmap.createBitmap(
            width + rowPadding / pixelStride, height,
            Bitmap.Config.ARGB_8888
        )
        bitmap.copyPixelsFromBuffer(buffer)
        image.close()
        return bitmap
    }

    fun stop() {
        virtualDisplay?.release()
        mediaProjection?.stop()
        imageReader?.close()
    }
}
```

### 2. 针对特定扑克应用的 UI 区域裁剪

#### 实现步骤：
1. 分析目标扑克应用的界面布局，确定关键区域坐标
2. 创建 `RegionCropHelper` 类进行区域裁剪
3. 裁剪出手牌区、公共牌区、下注区等关键部分

#### 代码示例：
```kotlin
object RegionCropHelper {
    // 假设目标应用的关键区域坐标（根据实际应用调整）
    private val handRegion = Rect(100, 1500, 300, 1800)
    private val tableRegion = Rect(200, 800, 600, 1000)
    private val potRegion = Rect(350, 600, 450, 700)

    fun cropHandRegion(bitmap: Bitmap): Bitmap = 
        Bitmap.createBitmap(bitmap, handRegion.left, handRegion.top, handRegion.width(), handRegion.height())

    fun cropTableRegion(bitmap: Bitmap): Bitmap = 
        Bitmap.createBitmap(bitmap, tableRegion.left, tableRegion.top, tableRegion.width(), tableRegion.height())

    fun cropPotRegion(bitmap: Bitmap): Bitmap = 
        Bitmap.createBitmap(bitmap, potRegion.left, potRegion.top, potRegion.width(), potRegion.height())
}
```

### 3. 增强 OCR 和牌面识别

#### 改进建议：
1. 使用图像预处理（二值化、对比度增强）提高 OCR 准确率
2. 针对特定花色和点数的图案进行模板匹配
3. 使用颜色识别来区分不同花色

#### 预处理示例：
```kotlin
object ImagePreprocessor {
    fun enhanceForOcr(bitmap: Bitmap): Bitmap {
        // 转换为灰度图
        val grayBitmap = toGrayscale(bitmap)
        // 增强对比度
        return enhanceContrast(grayBitmap)
    }

    private fun toGrayscale(bitmap: Bitmap): Bitmap {
        val grayBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config)
        val canvas = Canvas(grayBitmap)
        val paint = Paint()
        val colorMatrix = ColorMatrix()
        colorMatrix.setSaturation(0f)
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return grayBitmap
    }

    private fun enhanceContrast(bitmap: Bitmap): Bitmap {
        val contrast = 1.5f
        val brightness = 0f
        val colorMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, brightness,
                0f, contrast, 0f, 0f, brightness,
                0f, 0f, contrast, 0f, brightness,
                0f, 0f, 0f, 1f, 0f
            )
        )
        val resultBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config)
        val canvas = Canvas(resultBitmap)
        val paint = Paint()
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return resultBitmap
    }
}
```

### 4. 增强策略引擎，集成 GTO 策略

#### 改进方向：
1. 实现更精确的牌力评估算法（如使用 Monte Carlo 模拟）
2. 考虑对手范围和位置信息
3. 集成简化的 GTO（Game Theory Optimal）策略表
4. 根据底池大小、筹码深度动态调整策略

#### 增强的策略引擎框架：
```kotlin
class AdvancedPokerStrategyEngine {
    private val monteCarloSimulator = MonteCarloHandSimulator()
    
    fun calculateRecommendedAction(gameState: PokerGameState): RecommendedAction {
        val equity = monteCarloSimulator.calculateEquity(
            gameState.myHand, 
            gameState.tableCards,
            simulations = 10000
        )
        val potOdds = gameState.currentBet / (gameState.potSize + gameState.currentBet)
        val impliedOddsMultiplier = calculateImpliedOddsMultiplier(gameState)
        
        return when {
            equity > 0.8 -> RecommendedAction.ALL_IN
            equity > 0.6 -> RecommendedAction.RAISE
            equity > potOdds * impliedOddsMultiplier -> RecommendedAction.CALL
            else -> RecommendedAction.FOLD
        }
    }
}
```

### 5. 添加历史牌局记录和统计功能

#### 实现步骤：
1. 使用 Room Persistence Library 创建本地数据库
2. 记录每手关键信息（手牌、公共牌、结果、推荐动作）
3. 创建统计界面展示赢率、牌型分布等数据
4. 添加导出功能（CSV 或 JSON 格式）

#### 数据库示例：
```kotlin
@Entity(tableName = "hand_history")
data class HandHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val myHand: String,
    val tableCards: String,
    val potSize: Double,
    val recommendedAction: String,
    val actualAction: String?,
    val outcome: String?
)

@Dao
interface HandHistoryDao {
    @Insert
    suspend fun insert(handHistory: HandHistory)
    
    @Query("SELECT * FROM hand_history ORDER BY timestamp DESC")
    suspend fun getAllHands(): List<HandHistory>
    
    @Query("SELECT * FROM hand_history WHERE recommendedAction = :action")
    suspend fun getHandsByAction(action: String): List<HandHistory>
}

@Database(entities = [HandHistory::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun handHistoryDao(): HandHistoryDao
}
```

### 6. 添加配置和设置界面

#### 建议功能：
1. 允许用户选择目标扑克应用
2. 配置 OCR 更新频率
3. 自定义悬浮窗外观
4. 选择策略类型（保守/激进/GTO）

### 7. 性能优化建议

1. 使用 `WorkManager` 替代简单的 `Handler` 进行后台任务
2. 实现智能更新：只在检测到牌局状态变化时才进行分析
3. 优化位图处理，避免内存泄漏
4. 使用 `RecyclerView` 实现历史记录的高效显示

## 调试和测试建议

1. 创建测试截图库用于验证 OCR 识别
2. 实现模拟模式，允许导入测试截图进行调试
3. 添加性能监控，跟踪 OCR 和策略计算的耗时
4. 在开发者选项中显示调试信息和中间结果

## 许可证

本项目仅供学习和研究使用。
