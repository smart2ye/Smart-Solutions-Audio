package com.smartsolutions.audio

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    private var player: MediaPlayer? = null
    private lateinit var status: TextView
    private lateinit var speedText: TextView
    private lateinit var pitchText: TextView
    private var speed = 1f
    private var pitch = 1f

    private val blue = Color.rgb(13, 71, 161)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 30, 28, 30)
            setBackgroundColor(Color.rgb(245, 249, 255))
        }

        fun addText(value: String, size: Float, color: Int) =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                setPadding(8, 12, 8, 12)
                layout.addView(this)
            }

        fun addButton(value: String, action: () -> Unit) {
            val button = Button(this).apply {
                text = value
                setTextColor(Color.WHITE)
                setBackgroundColor(blue)
                setOnClickListener { action() }
            }
            layout.addView(button, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 8, 0, 8) })
        }

        addText("SMART SOLUTIONS", 15f, blue)
        addText("Audio Studio", 29f, blue)
        addText("مشغل الصوت والتحكم بالنغمة والسرعة", 15f, Color.DKGRAY)

        status = addText("لم يتم اختيار ملف صوتي", 14f, blue)

        addButton("اختيار ملف صوتي") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "audio/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            startActivityForResult(intent, 100)
        }

        addButton("تشغيل") {
            try {
                player?.start()
                status.text = "جاري تشغيل الصوت"
            } catch (_: Exception) {
                status.text = "اختر ملفًا صوتيًا أولًا"
            }
        }

        addButton("إيقاف مؤقت") {
            if (player?.isPlaying == true) {
                player?.pause()
                status.text = "تم إيقاف الصوت مؤقتًا"
            }
        }

        speedText = addText("السرعة: 1.00x", 17f, blue)
        addSlider(layout) {
            speed = it
            speedText.text = String.format(
                Locale.US, "السرعة: %.2fx", speed
            )
            updatePlayback()
        }

        pitchText = addText("النغمة: 1.00x", 17f, blue)
        addSlider(layout) {
            pitch = it
            pitchText.text = String.format(
                Locale.US, "النغمة: %.2fx", pitch
            )
            updatePlayback()
        }

        addText(
            "Smart Solutions — abdulqader.mahdly\nWhatsApp: 737254619",
            12f,
            Color.GRAY
        )

        setContentView(layout)
    }

    private fun addSlider(
        layout: LinearLayout,
        callback: (Float) -> Unit
    ) {
        val seek = SeekBar(this).apply {
            max = 150
            progress = 50
        }
        layout.addView(seek)
        seek.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?,
                    value: Int,
                    fromUser: Boolean
                ) {
                    callback(0.5f + value / 100f)
                }

                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            }
        )
    }

    private fun updatePlayback() {
        try {
            player?.let {
                val params = PlaybackParams()
                    .setSpeed(speed)
                    .setPitch(pitch)
                it.playbackParams = params
            }
        } catch (_: Exception) {
            status.text = "تعذر تطبيق إعدادات الصوت"
        }
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return

            try {
                player?.release()
                player = MediaPlayer().apply {
                    setDataSource(this@MainActivity, uri)
                    setOnPreparedListener {
                        status.text = "تم تحميل الملف بنجاح"
                        updatePlayback()
                    }
                    setOnErrorListener { _, _, _ ->
                        status.text = "حدث خطأ أثناء تشغيل الملف"
                        true
                    }
                    prepareAsync()
                }
            } catch (_: Exception) {
                status.text = "تعذر تحميل الملف"
            }
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
