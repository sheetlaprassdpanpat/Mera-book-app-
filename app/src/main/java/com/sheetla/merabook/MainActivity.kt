package com.sheetla.merabook

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import java.io.File
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var renderer: PdfRenderer
    private lateinit var image: ImageView
    private lateinit var pageText: TextView
    private lateinit var tts: TextToSpeech
    private var page = 0
    private var currentBitmap: Bitmap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val pdfFile = File(cacheDir, "book.pdf")
        assets.open("Book.PDF").use { input ->
            pdfFile.outputStream().use { input.copyTo(it) }
        }
        renderer = PdfRenderer(
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        )

        val title = TextView(this).apply {
            text = "शीतला प्रसाद साहू\nThe Candlestick Patterns & Chart Patterns"
            textSize = 20f
            setPadding(24, 24, 24, 8)
        }
        pageText = TextView(this).apply {
            textSize = 16f
            setPadding(24, 0, 24, 8)
        }
        image = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        val prev = Button(this).apply {
            text = "पिछला"
            setOnClickListener { if (page > 0) showPage(--page) }
        }
        val speak = Button(this).apply {
            text = "🔊 सुनिए"
            setOnClickListener { readCurrentPage() }
        }
        val stop = Button(this).apply {
            text = "रोकें"
            setOnClickListener { tts.stop() }
        }
        val next = Button(this).apply {
            text = "अगला"
            setOnClickListener {
                if (page < renderer.pageCount - 1) showPage(++page)
            }
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(prev); addView(speak); addView(stop); addView(next)
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(title); addView(pageText); addView(buttons); addView(image)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
        showPage(0)
    }

    private fun showPage(index: Int) {
        tts.stop()
        renderer.openPage(index).use { p ->
            val bitmap = Bitmap.createBitmap(
                p.width * 3, p.height * 3, Bitmap.Config.ARGB_8888
            )
            bitmap.eraseColor(Color.WHITE)
            p.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            currentBitmap = bitmap
            image.setImageBitmap(bitmap)
        }
        pageText.text = "पेज ${index + 1} / ${renderer.pageCount}"
    }

    private fun readCurrentPage() {
        val bitmap = currentBitmap ?: return
        Toast.makeText(this, "पेज पढ़ा जा रहा है, थोड़ा रुकिए", Toast.LENGTH_SHORT).show()
        val recognizer = TextRecognition.getClient(
            DevanagariTextRecognizerOptions.Builder().build()
        )
        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                val text = result.text.trim()
                if (text.isEmpty()) {
                    tts.speak(
                        "इस पेज पर पढ़ने लायक लिखा नहीं मिला। पेज ${page + 1}",
                        TextToSpeech.QUEUE_FLUSH, null, "page"
                    )
                } else {
                    speakLongText("पेज ${page + 1}. $text")
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "पेज पढ़ नहीं पाया, फिर कोशिश कीजिए", Toast.LENGTH_LONG).show()
            }
    }

    private fun speakLongText(text: String) {
        tts.stop()
        val parts = text.chunked(300)
        parts.forEachIndexed { i, part ->
            val mode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts.speak(part, mode, null, "part$i")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
            val maleVoice = tts.voices?.firstOrNull { voice ->
                voice.locale.language == "hi" &&
                voice.name.contains("male", true) &&
                !voice.name.contains("female", true)
            }
            if (maleVoice != null) tts.voice = maleVoice
            tts.setPitch(0.75f)
            tts.setSpeechRate(0.9f)
        }
    }

    override fun onDestroy() {
        tts.stop(); tts.shutdown(); renderer.close()
        super.onDestroy()
    }
}
