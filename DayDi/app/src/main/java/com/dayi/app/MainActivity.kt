package com.dayi.app

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.TimePicker

class MainActivity : Activity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_main)
        val tp = findViewById<TimePicker>(R.id.tp)
        val st = findViewById<TextView>(R.id.status)
        val vs = findViewById<TextView>(R.id.voiceStatus)
        val p = getSharedPreferences("alarm", MODE_PRIVATE)
        tp.setIs24HourView(true)
        tp.hour = p.getInt("h", 6)
        tp.minute = p.getInt("m", 0)

        fun refresh() {
            st.text = if (p.getBoolean("on", false))
                "Đang bật: %02d:%02d mỗi ngày".format(p.getInt("h", 6), p.getInt("m", 0))
            else "Báo thức đang tắt"
        }

        findViewById<Button>(R.id.save).setOnClickListener {
            p.edit().putInt("h", tp.hour).putInt("m", tp.minute).putBoolean("on", true).apply()
            AlarmScheduler.schedule(this)
            checkPerms()
            refresh()
        }
        findViewById<Button>(R.id.off).setOnClickListener {
            p.edit().putBoolean("on", false).apply()
            AlarmScheduler.cancel(this)
            refresh()
        }
        findViewById<Button>(R.id.test).setOnClickListener {
            startActivity(Intent(this, WakeActivity::class.java).putExtra("test", true))
        }
        findViewById<Button>(R.id.voice).setOnClickListener {
            vs.text = "Đang kiểm tra giọng đọc..."
            tts?.shutdown()
            VoiceHelper.create(this) { t, ok ->
                tts = t
                if (ok) {
                    vs.text = "Giọng tiếng Việt: sẵn sàng"
                    val q = Quotes.random()
                    t.speak("Dậy đi. ${q.text}. ${q.who}", TextToSpeech.QUEUE_FLUSH, null, "t")
                } else {
                    vs.text = "Máy chưa có giọng đọc tiếng Việt. Bấm nút bên dưới để cài."
                }
            }
        }
        findViewById<Button>(R.id.voiceSettings).setOnClickListener {
            try { startActivity(Intent("com.android.settings.TTS_SETTINGS")) }
            catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
        refresh()

        // Các phần tử trượt vào lần lượt
        val root = findViewById<ViewGroup>(R.id.root)
        for (i in 0 until root.childCount) {
            val v = root.getChildAt(i)
            v.alpha = 0f
            v.translationY = 60f
            v.animate().alpha(1f).translationY(0f).setStartDelay(70L * i).setDuration(450).start()
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }

    private fun checkPerms() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            return
        }
        if (Build.VERSION.SDK_INT >= 34 &&
            !getSystemService(NotificationManager::class.java).canUseFullScreenIntent()
        ) {
            startActivity(
                Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:$packageName"))
            )
        }
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, res: IntArray) {
        super.onRequestPermissionsResult(code, perms, res)
        checkPerms()
    }
}
