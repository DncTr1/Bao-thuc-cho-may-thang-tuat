package com.dayi.app

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import java.util.Locale

object VoiceHelper {
    private const val GOOGLE = "com.google.android.tts"

    val attrs: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    /** Thử engine Google trước, không có tiếng Việt thì thử engine mặc định. done(tts, coGiongViet). */
    fun create(ctx: Context, done: (TextToSpeech, Boolean) -> Unit) {
        val google = try { ctx.packageManager.getPackageInfo(GOOGLE, 0); true } catch (_: Exception) { false }

        fun make(engine: String?) {
            var holder: TextToSpeech? = null
            val listener = TextToSpeech.OnInitListener { st ->
                val t = holder ?: return@OnInitListener
                if (st == TextToSpeech.SUCCESS) {
                    t.setAudioAttributes(attrs)
                    val ok = t.setLanguage(Locale("vi", "VN")) >= TextToSpeech.LANG_AVAILABLE
                    if (!ok && engine != null) { t.shutdown(); make(null); return@OnInitListener }
                    if (ok) { t.setSpeechRate(0.9f); t.setPitch(0.85f) }
                    done(t, ok)
                } else if (engine != null) {
                    t.shutdown(); make(null)
                } else done(t, false)
            }
            holder = if (engine != null) TextToSpeech(ctx, listener, engine) else TextToSpeech(ctx, listener)
        }
        make(if (google) GOOGLE else null)
    }
}
