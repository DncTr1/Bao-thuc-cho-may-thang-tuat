package com.dayi.app

import android.app.Activity
import android.app.NotificationManager
import android.graphics.Color
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import kotlin.random.Random

class WakeActivity : Activity() {
    private val h = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var solved = false
    private var test = false
    private var progress = 0
    private var answer = 0
    private var vol = 0.2f
    private var quote = Quotes.random()

    private lateinit var quoteTv: TextView
    private lateinit var whoTv: TextView
    private lateinit var qTv: TextView
    private lateinit var stepTv: TextView
    private lateinit var input: EditText

    private val alarmAttrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        test = intent.getBooleanExtra("test", false)
        buildUi()
        showQuote()
        newMath()
        startAlarm()
        startTts()
    }

    private fun buildUi() {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(48), dp(24), dp(32))
            setBackgroundColor(Color.parseColor("#1A0A0A"))
        }
        fun tv(size: Float, color: String, bold: Boolean = false) = TextView(this).apply {
            textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
        col.addView(tv(48f, "#FF5A36", true).apply { text = "DẬY ĐI!" })
        quoteTv = tv(24f, "#FFFFFF").apply { typeface = Typeface.SERIF; setPadding(0, dp(20), 0, dp(8)) }
        whoTv = tv(15f, "#B8A99A").apply { setTypeface(Typeface.SERIF, Typeface.ITALIC) }
        col.addView(quoteTv); col.addView(whoTv)

        stepTv = tv(14f, "#FF9B85").apply { setPadding(0, dp(36), 0, dp(4)) }
        qTv = tv(34f, "#FFFFFF", true)
        input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.WHITE)
            textSize = 28f
            gravity = Gravity.CENTER
            hint = "Đáp án"
            setHintTextColor(Color.GRAY)
        }
        val btn = Button(this).apply { text = "Xác nhận" }
        btn.setOnClickListener { submit() }
        col.addView(stepTv); col.addView(qTv); col.addView(input); col.addView(btn)
        col.addView(tv(13f, "#8A7B70").apply {
            text = "Giải đúng 3 phép tính liên tiếp mới tắt được. Sai một câu là làm lại từ đầu."
            setPadding(0, dp(16), 0, 0)
        })
        setContentView(ScrollView(this).apply { setBackgroundColor(Color.parseColor("#1A0A0A")); addView(col) })
    }

    private fun showQuote() {
        quoteTv.text = "“" + quote.text + "”"
        whoTv.text = "— " + quote.who
    }

    private fun newMath() {
        val a = Random.nextInt(12, 60)
        val b = Random.nextInt(12, 60)
        answer = a + b
        qTv.text = "$a + $b = ?"
        stepTv.text = "Câu ${progress + 1}/3"
    }

    private fun submit() {
        val v = input.text.toString().trim().toIntOrNull()
        input.setText("")
        if (v == answer) {
            progress++
            if (progress >= 3) finishAlarm() else newMath()
        } else {
            progress = 0
            Toast.makeText(this, "Sai rồi. Tỉnh chưa mà tính?", Toast.LENGTH_SHORT).show()
            quote = Quotes.random(quote)
            showQuote()
            newMath()
            speakNow()
        }
    }

    private fun finishAlarm() {
        solved = true
        Toast.makeText(this, "Dậy rồi thì sống cho ra dáng một ngày.", Toast.LENGTH_LONG).show()
        finish()
    }

    private val ramp = object : Runnable {
        override fun run() {
            vol = minOf(1f, vol + 0.1f)
            player?.setVolume(vol, vol)
            h.postDelayed(this, 2500)
        }
    }

    private fun startAlarm() {
        try {
            val am = getSystemService(AudioManager::class.java)
            am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        } catch (_: Exception) { }
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            player = MediaPlayer().apply {
                setAudioAttributes(alarmAttrs)
                setDataSource(this@WakeActivity, uri)
                isLooping = true
                setVolume(vol, vol)
                prepare()
                start()
            }
        } catch (_: Exception) { }
        try {
            getSystemService(Vibrator::class.java)
                .vibrate(VibrationEffect.createWaveform(longArrayOf(0, 700, 400), 0))
        } catch (_: Exception) { }
        h.postDelayed(ramp, 2500)
    }

    private fun speakNow() {
        if (ttsReady) tts?.speak("Dậy đi. ${quote.text} ${quote.who}", TextToSpeech.QUEUE_FLUSH, null, "q")
    }

    private val speakLoop = object : Runnable {
        override fun run() { speakNow(); h.postDelayed(this, 30000) }
    }

    private fun startTts() {
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setAudioAttributes(alarmAttrs)
                val r = tts?.setLanguage(Locale("vi", "VN"))
                ttsReady = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
                h.postDelayed(speakLoop, 4000)
            }
        }
    }

    @Deprecated("Chặn nút Back")
    override fun onBackPressed() { /* không cho thoát */ }

    override fun onDestroy() {
        h.removeCallbacksAndMessages(null)
        try { player?.stop() } catch (_: Exception) { }
        player?.release()
        try { getSystemService(Vibrator::class.java).cancel() } catch (_: Exception) { }
        tts?.shutdown()
        getSystemService(NotificationManager::class.java).cancel(1)
        // Bỏ chạy mà chưa giải xong thì 2 phút sau mắng lại.
        if (!solved && !test) AlarmScheduler.setAt(this, System.currentTimeMillis() + 2 * 60 * 1000)
        super.onDestroy()
    }
}
