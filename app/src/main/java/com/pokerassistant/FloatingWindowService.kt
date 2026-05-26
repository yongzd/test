package com.pokerassistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class FloatingWindowService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: View
    private val handler = Handler(Looper.getMainLooper())
    private val ocrProcessor = PokerOcrProcessor()
    private val strategyEngine = PokerStrategyEngine()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var isDragging = false
    
    private var currentGameState = PokerGameState()
    
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateGameAnalysis()
            handler.postDelayed(this, 2000)
        }
    }

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "PokerAssistantChannel"
        
        fun startService(context: Context) {
            val intent = Intent(context, FloatingWindowService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
        
        fun stopService(context: Context) {
            val intent = Intent(context, FloatingWindowService::class.java)
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        setupFloatingWindow()
        handler.post(updateRunnable)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateRunnable)
        ocrProcessor.close()
        if (::floatingView.isInitialized) {
            windowManager.removeView(floatingView)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Poker Assistant",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Poker Assistant Floating Window"
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Poker Assistant")
            .setContentText("悬浮窗运行中")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }

    private fun setupFloatingWindow() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_window, null)
        
        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 100
        }
        
        floatingView.findViewById<Button>(R.id.closeButton).setOnClickListener {
            stopSelf()
        }
        
        floatingView.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                when (event?.action) {
                    MotionEvent.ACTION_DOWN -> {
                        isDragging = false
                        initialX = layoutParams.x
                        initialY = layoutParams.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val deltaX = event.rawX - initialTouchX
                        val deltaY = event.rawY - initialTouchY
                        
                        if (Math.abs(deltaX) > 5 || Math.abs(deltaY) > 5) {
                            isDragging = true
                        }
                        
                        layoutParams.x = initialX + deltaX.toInt()
                        layoutParams.y = initialY + deltaY.toInt()
                        windowManager.updateViewLayout(floatingView, layoutParams)
                        return true
                    }
                }
                return false
            }
        })
        
        windowManager.addView(floatingView, layoutParams)
        
        updateDisplay()
    }

    private fun updateGameAnalysis() {
        serviceScope.launch {
            currentGameState = generateMockGameState()
            updateDisplay()
        }
    }

    private fun generateMockGameState(): PokerGameState {
        return PokerGameState(
            myHand = listOf(
                Card("A", "♠"),
                Card("K", "♠")
            ),
            tableCards = listOf(
                Card("10", "♠"),
                Card("Q", "♠"),
                Card("7", "♥")
            ),
            potSize = 150.0,
            currentBet = 25.0,
            gamePhase = GamePhase.FLOP
        )
    }

    private fun updateDisplay() {
        val recommendedAction = strategyEngine.calculateRecommendedAction(currentGameState)
        
        floatingView.findViewById<TextView>(R.id.handCards).text = 
            strategyEngine.formatCards(currentGameState.myHand)
        floatingView.findViewById<TextView>(R.id.tableCards).text = 
            strategyEngine.formatCards(currentGameState.tableCards)
        floatingView.findViewById<TextView>(R.id.betSizes).text = 
            "底池: $${currentGameState.potSize} | 跟注: $${currentGameState.currentBet}"
        floatingView.findViewById<TextView>(R.id.recommendedAction).text = 
            strategyEngine.formatAction(recommendedAction)
    }
}
