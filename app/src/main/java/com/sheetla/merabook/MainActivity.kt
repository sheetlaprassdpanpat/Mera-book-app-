package com.sheetla.merabook
val pdfName = "167206-Chart-Pattern-Hand-EBook-PDF-in-Hindi_copy.pdf"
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
import java.io.File
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var renderer: PdfRenderer
    private lateinit var image: ImageView
    private lateinit var pageText: TextView
    private lateinit var tts: TextToSpeech
    private var page = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val pdfName = "167206-Chart-Pattern-Hand-EBook-PDF-in-Hindi_copy.pdf"
        val pdfFile = File(cacheDir, "book.pdf")
        assets.open(pdfName).use { input ->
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
            setOnClickListener {
                tts.speak("पेज ${page + 1}", TextToSpeech.QUEUE_FLUSH, null, "page")
            }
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
        renderer.openPage(index).use { p ->
            val bitmap = Bitmap.createBitmap(
                p.width * 2, p.height * 2, Bitmap.Config.ARGB_8888
            )
            bitmap.eraseColor(Color.WHITE)
            p.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            image.setImageBitmap(bitmap)
        }
        pageText.text = "पेज ${index + 1} / ${renderer.pageCount}"
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    override fun onDestroy() {
        tts.stop(); tts.shutdown(); renderer.close()
        super.onDestroy()
    }
}
