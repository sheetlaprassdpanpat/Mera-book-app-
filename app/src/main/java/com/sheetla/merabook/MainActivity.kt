package com.sheetla.merabook

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var pageText: TextView
    private lateinit var bodyText: TextView
    private var page = 0

    private val pages = listOf(
        "नमस्ते, मैं शीतला प्रसाद साहू।\n\nThe Candlestick Patterns & Chart Patterns\n\nये मेरी नई ऐप है। अगला बटन दबाकर आगे पढ़िए।",
        "पेज 2\n\nCandlestick क्या है?\n\nएक candle में चार चीजें होती हैं: Open, High, Low और Close। हरी candle मतलब भाव ऊपर गया, लाल candle मतलब भाव नीचे आया।",
        "पेज 3\n\nDoji Pattern\n\nजब Open और Close लगभग बराबर हों, तो Doji बनता है। इसका मतलब है बाजार में confusion है, आगे बदलाव आ सकता है।",
        "पेज 4\n\nHammer Pattern\n\nनीचे लंबी पूंछ वाली candle को Hammer कहते हैं। गिरावट के बाद ये आए तो भाव ऊपर जाने का संकेत मिल सकता है।",
        "पेज 5\n\nधन्यवाद\n\nआगे के पेज हम बाद में इसी ऐप में जोड़ेंगे।"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val title = TextView(this).apply {
            text = "शीतला प्रसाद साहू"
            textSize = 24f
            setPadding(32, 32, 32, 8)
        }
        pageText = TextView(this).apply {
            textSize = 16f
            setPadding(32, 0, 32, 8)
        }
        bodyText = TextView(this).apply {
            textSize = 20f
            setPadding(32, 16, 32, 16)
        }

        val prev = Button(this).apply {
            text = "पिछला"
            setOnClickListener { if (page > 0) { page--; showPage() } }
        }
        val speak = Button(this).apply {
            text = "🔊 सुनिए"
            setOnClickListener {
                tts.speak(pages[page], TextToSpeech.QUEUE_FLUSH, null, "page")
            }
        }
        val stop = Button(this).apply {
            text = "रोकें"
            setOnClickListener { tts.stop() }
        }
        val next = Button(this).apply {
            text = "अगला"
            setOnClickListener { if (page < pages.size - 1) { page++; showPage() } }
        }

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(prev); addView(speak); addView(stop); addView(next)
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(title); addView(pageText); addView(bodyText); addView(buttons)
        }
        setContentView(ScrollView(this).apply { addView(layout) })
        showPage()
    }

    private fun showPage() {
        pageText.text = "पेज ${page + 1} / ${pages.size}"
        bodyText.text = pages[page]
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    override fun onDestroy() {
        tts.stop(); tts.shutdown()
        super.onDestroy()
    }
}
