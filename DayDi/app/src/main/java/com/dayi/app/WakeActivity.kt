package com.dayi.app

import android.animation.Animator
import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.app.NotificationManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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
import android.speech.tts.UtteranceProgressListener
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

class WakeActivity : Activity() {
    private val h = Handler(Looper.getMainLooper())
    private val anims = mutableListOf<Animator>()
    private var player: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var duck = false
    private var solved = false
    private var test = false
    private var progress = 0
    private var answer = 0
    private var vol = 0.2f
    private var quote = Quotes.random()
    private var typeJob: Runnable? = null

    private lateinit var scroll: ScrollView
    private lateinit var titleTv: TextView
    private lateinit var quoteTv: TextView
    private lateinit var whoTv: TextView
    private lateinit var qTv: TextView
    private lateinit var stepTv: TextView
    private lateinit var input: EditText
    private lateinit var dots: List<View>
    private val quizViews = mutableListOf<View>()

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
        startAnims()
        startAlarm()
        startTts()
    }

    // ---------- UI ----------
    private fun dot(on: Boolean) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(Color.parseColor(if (on) "#4ADE80" else "#4A3A33"))
    }

    private fun buildUi() {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(48), dp(24), dp(32))
        }
        fun tv(size: Float, color: String, bold: Boolean = false) = TextView(this).apply {
            textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }
        titleTv = tv(48f, "#FF5A36", true).apply { text = "DẬY ĐI!" }
        col.addView(titleTv)

        quoteTv = tv(24f, "#FFFFFF").apply {
            typeface = Typeface.SERIF
            minHeight = dp(210)
            setPadding(0, dp(20), 0, dp(8))
        }
        whoTv = tv(15f, "#B8A99A").apply { setTypeface(Typeface.SERIF, Typeface.ITALIC) }
        col.addView(quoteTv); col.addView(whoTv)

        stepTv = tv(14f, "#FF9B85").apply { setPadding(0, dp(28), 0, dp(4)) }
        qTv = tv(34f, "#FFFFFF", true)
        dots = List(3) {
            View(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(18), dp(18)).apply { rightMargin = dp(10) }
                background = dot(false)
            }
        }
        val dotRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(8))
            dots.forEach { addView(it) }
        }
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
        val hint = tv(13f, "#8A7B70").apply {
            text = "Giải đúng 3 phép tính liên tiếp mới tắt được. Sai một câu là làm lại từ đầu."
            setPadding(0, dp(16), 0, 0)
        }
        listOf(stepTv, qTv, dotRow, input, btn, hint).forEach { col.addView(it); quizViews.add(it) }

        scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.parseColor("#1A0A0A"))
            addView(col)
        }
        setContentView(scroll)
    }

    private fun updateDots(pop: Int = -1) {
        dots.forEachIndexed { i, d ->
            d.background = dot(i < progress)
            if (i == pop) {
                d.scaleX = 0.3f; d.scaleY = 0.3f
                d.animate().scaleX(1f).scaleY(1f).setDuration(350)
                    .setInterpolator(OvershootInterpolator(3f)).start()
            }
        }
    }

    // ---------- Animations ----------
    private fun startAnims() {
        // Tiêu đề phập phồng
        anims.add(ObjectAnimator.ofFloat(titleTv, "scaleX", 1f, 1.1f).apply {
            duration = 450; repeatCount = ValueAnimator.INFINITE; repeatMode = ValueAnimator.REVERSE; start()
        })
        anims.add(ObjectAnimator.ofFloat(titleTv, "scaleY", 1f, 1.1f).apply {
            duration = 450; repeatCount = ValueAnimator.INFINITE; repeatMode = ValueAnimator.REVERSE; start()
        })
        // Tiêu đề nhấp nháy màu
        anims.add(ValueAnimator.ofObject(ArgbEvaluator(), Color.parseColor("#FF5A36"), Color.parseColor("#FFD23F")).apply {
            duration = 600; repeatCount = ValueAnimator.INFINITE; repeatMode = ValueAnimator.REVERSE
            addUpdateListener { titleTv.setTextColor(it.animatedValue as Int) }
            start()
        })
        // Nền đỏ thở
        anims.add(ValueAnimator.ofObject(ArgbEvaluator(), Color.parseColor("#1A0A0A"), Color.parseColor("#4A0E0E")).apply {
            duration = 900; repeatCount = ValueAnimator.INFINITE; repeatMode = ValueAnimator.REVERSE
            addUpdateListener { scroll.setBackgroundColor(it.animatedValue as Int) }
            start()
        })
        // Cứ 4 giây rung tiêu đề một lần
        h.post(object : Runnable {
            override fun run() {
                if (solved) return
                ObjectAnimator.ofFloat(titleTv, "translationX", 0f, -26f, 26f, -20f, 20f, -10f, 10f, 0f)
                    .setDuration(500).start()
                h.postDelayed(this, 4000)
            }
        })
    }

    private fun shake(v: View) {
        ObjectAnimator.ofFloat(v, "translationX", 0f, -30f, 30f, -24f, 24f, -12f, 12f, 0f)
            .setDuration(450).start()
    }

    private fun flashRed(v: TextView) {
        ValueAnimator.ofObject(ArgbEvaluator(), Color.parseColor("#FF3B30"), Color.WHITE).apply {
            duration = 700
            addUpdateListener { v.setTextColor(it.animatedValue as Int) }
            start()
        }
    }

    private fun showQuote() {
        val full = "“" + quote.text + "”"
        whoTv.alpha = 0f
        whoTv.text = "— " + quote.who
        quoteTv.alpha = 0f
        quoteTv.translationY = dp(24).toFloat()
        quoteTv.animate().alpha(1f).translationY(0f).setDuration(400).start()
        typeJob?.let { h.removeCallbacks(it) }
        quoteTv.text = ""
        var i = 0
        val r = object : Runnable {
            override fun run() {
                i++
                quoteTv.text = full.substring(0, minOf(i, full.length))
                if (i < full.length) h.postDelayed(this, 35)
                else whoTv.animate().alpha(1f).setDuration(500).start()
            }
        }
        typeJob = r
        h.post(r)
    }

    private fun newMath() {
        val a = Random.nextInt(12, 60)
        val b = Random.nextInt(12, 60)
        answer = a + b
        qTv.text = "$a + $b = ?"
        stepTv.text = "Câu ${progress + 1}/3"
        qTv.alpha = 0f
        qTv.translationX = dp(60).toFloat()
        qTv.animate().alpha(1f).translationX(0f).setDuration(300).start()
    }

    // ---------- Logic ----------
    private fun submit() {
        if (solved) return
        val v = input.text.toString().trim().toIntOrNull()
        input.setText("")
        if (v == answer) {
            progress++
            updateDots(progress - 1)
            if (progress >= 3) finishAlarm() else newMath()
        } else {
            progress = 0
            updateDots()
            shake(input); shake(qTv); flashRed(qTv)
            Toast.makeText(this, "Sai rồi. Tỉnh chưa mà tính?", Toast.LENGTH_SHORT).show()
            quote = Quotes.random(quote)
            showQuote()
            newMath()
            speakNow()
        }
    }

    private fun finishAlarm() {
        solved = true
        stopSound()
        anims.forEach { it.cancel() }
        quizViews.forEach { it.visibility = View.GONE }
        scroll.setBackgroundColor(Color.parseColor("#0B2A12"))
        titleTv.apply {
            text = "ĐÃ DẬY ✔"
            setTextColor(Color.parseColor("#4ADE80"))
            translationX = 0f
            scaleX = 0.3f; scaleY = 0.3f
            animate().scaleX(1f).scaleY(1f).setDuration(600).setInterpolator(OvershootInterpolator(3f)).start()
        }
        typeJob?.let { h.removeCallbacks(it) }
        quoteTv.text = "Dậy rồi thì sống cho ra dáng một ngày."
        quoteTv.alpha = 0f
        quoteTv.animate().alpha(1f).setDuration(600).start()
        whoTv.text = ""
        if (ttsReady) tts?.speak("Tốt lắm. Đi làm việc đi.", TextToSpeech.QUEUE_FLUSH, null, "ok")
        h.postDelayed({ finish() }, 2600)
    }

    // ---------- Sound ----------
    private fun applyVol() {
        val v = if (duck) minOf(vol, 0.12f) else vol
        try { player?.setVolume(v, v) } catch (_: Exception) { }
    }

    private val ramp = object : Runnable {
        override fun run() {
            vol = minOf(1f, vol + 0.1f)
            applyVol()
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

    private fun stopSound() {
        h.removeCallbacks(ramp)
        try { player?.stop() } catch (_: Exception) { }
        player?.release()
        player = null
        try { getSystemService(Vibrator::class.java).cancel() } catch (_: Exception) { }
    }

    // ---------- Giọng đọc ----------
    private fun speakNow() {
        if (ttsReady) tts?.speak("Dậy đi. ${quote.text}. ${quote.who}", TextToSpeech.QUEUE_FLUSH, null, "q")
    }

    private val speakLoop = object : Runnable {
        override fun run() {
            if (solved) return
            speakNow()
            h.postDelayed(this, 30000)
        }
    }

    private fun startTts() {
        VoiceHelper.create(this) { t, ok ->
            if (isDestroyed) { t.shutdown(); return@create }
            tts = t
            ttsReady = ok
            t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) { h.post { duck = true; applyVol() } }
                override fun onDone(id: String?) { h.post { duck = false; applyVol() } }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) { h.post { duck = false; applyVol() } }
            })
            if (ok) h.postDelayed(speakLoop, 1500)
        }
    }

    @Deprecated("Chặn nút Back")
    override fun onBackPressed() { /* không cho thoát */ }

    override fun onDestroy() {
        h.removeCallbacksAndMessages(null)
        anims.forEach { it.cancel() }
        stopSound()
        tts?.stop()
        tts?.shutdown()
        getSystemService(NotificationManager::class.java).cancel(1)
        if (!solved && !test) AlarmScheduler.setAt(this, System.currentTimeMillis() + 2 * 60 * 1000)
        super.onDestroy()
    }
}
