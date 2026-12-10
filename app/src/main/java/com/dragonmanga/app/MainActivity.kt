
package com.dragonmanga.app 

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.*
import android.view.ViewGroup

class MainActivity : Activity() {

    private val bg = Color.rgb(13, 15, 25)
    private val panel = Color.rgb(27, 30, 44)
    private val purple = Color.rgb(145, 90, 255)
    private val white = Color.WHITE

    private lateinit var root: LinearLayout
    private var selectedUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showHome()
    }

    private fun rounded(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int = white
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
    }

    private fun showHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            layoutDirection = View.LAYOUT_DIRECTION_LTR
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 25)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = text("🐉", 32f)
        header.addView(logo)

        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 0, 0, 0)
        }

        titleBox.addView(text("DRAGON MANGA", 22f))
        titleBox.addView(
            text("عالم المانهوا بين يديك", 13f, Color.LTGRAY)
        )

        header.addView(titleBox)
        content.addView(header)

        addSpace(content, 30)

        content.addView(text("اكتشف عالم المانهوا", 25f))
        addSpace(content, 12)

        val search = EditText(this).apply {
            hint = "ابحث عن مانهوا..."
            setHintTextColor(Color.GRAY)
            setTextColor(white)
            textSize = 15f
            background = rounded(panel, 22f)
            setPadding(18, 15, 18, 15)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        content.addView(search, matchWidth())
        addSpace(content, 25)

        content.addView(text("ابدأ القراءة", 21f))
        addSpace(content, 12)

        val importButton = Button(this).apply {
            text = "＋ استيراد صور المانهوا"
            textSize = 16f
            setTextColor(white)
            background = rounded(purple, 24f)
            setOnClickListener { chooseImage() }
        }

        content.addView(importButton, matchWidth())
        addSpace(content, 30)

        content.addView(text("أشهر المانهوا", 21f))
        addSpace(content, 15)

        val mangaList = listOf(
            "Solo Leveling" to "أكشن • فانتازيا",
            "Omniscient Reader" to "مغامرات • أكشن",
            "The Beginning After The End" to "فانتازيا • مغامرات"
        )

        mangaList.forEach { manga ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 18, 18, 18)
                background = rounded(panel, 20f)
                layoutDirection = View.LAYOUT_DIRECTION_LTR
            }

            card.addView(text("📖  ${manga.first}", 18f))
            addSpace(card, 7)
            card.addView(text(manga.second, 13f, Color.LTGRAY))

            content.addView(card, matchWidth())
            addSpace(content, 12)
        }

        addSpace(content, 20)

        content.addView(
            text("Dragon Manga © 2026", 12f, Color.GRAY).apply {
                gravity = Gravity.CENTER
            }
        )

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(5, 12, 5, 12)
            setBackgroundColor(panel)
        }

        listOf("الرئيسية", "اكتشف", "مكتبتي", "حسابي").forEach {
            val item = text(it, 12f, purple).apply {
                gravity = Gravity.CENTER
                setPadding(8, 8, 8, 8)
            }
            navigation.addView(item, LinearLayout.LayoutParams(
                0, -2, 1f
            ))
        }

        root.addView(navigation)
        setContentView(root)
    }

    private fun chooseImage() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 &&
            resultCode == RESULT_OK &&
            data?.data != null
        ) {
            selectedUri = data.data
            showReader()
        }
    }

    private fun showReader() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 15, 12, 15)
        }

        val back = Button(this).apply {
            text = "رجوع"
            setOnClickListener { showHome() }
        }

        layout.addView(back)
        layout.addView(
            text("قارئ Dragon Manga", 22f)
        )

        val image = ImageView(this).apply {
            setImageURI(selectedUri)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        layout.addView(image, matchWidth())

        scroll.addView(layout)
        setContentView(scroll)
    }

    private fun addSpace(layout: LinearLayout, height: Int) {
        layout.addView(View(this), LinearLayout.LayoutParams(
            1, height
        ))
    }

    private fun matchWidth() =
        LinearLayout.LayoutParams(-1, -2)
}
