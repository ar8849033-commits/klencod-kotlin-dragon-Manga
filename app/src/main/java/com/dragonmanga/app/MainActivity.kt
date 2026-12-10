
package com.dragonmanga.app

import androidx.activity.ComponentActivity
import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import android.provider.OpenableColumns
import androidx.activity.result.contract.ActivityResultContracts
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.google.mlkit.common.model.DownloadConditions

class MainActivity : ComponentActivity() {

    private val bg = Color.rgb(9, 9, 17)
    private val card = Color.rgb(25, 23, 40)
    private val purple = Color.rgb(145, 75, 255)
    private val neon = Color.rgb(190, 130, 255)
    private val white = Color.WHITE
    private val gray = Color.rgb(160, 155, 180)

    private lateinit var root: LinearLayout
    private lateinit var mangaContainer: LinearLayout
    private lateinit var searchBox: EditText

    private var selectedCategory = "الكل"
    private var currentQuery = ""

    private val prefs by lazy {
        getSharedPreferences("dragon_manga", Context.MODE_PRIVATE)
    }

    private val mangas = listOf(
        Manga("Solo Leveling", "أكشن",
            "صياد ضعيف يحصل على قدرة غامضة تجعله يتطور باستمرار.",
            "200+ Chapters", "⚔️"),
        Manga("Omniscient Reader", "فانتازيا",
            "قارئ يجد نفسه داخل عالم روايته المفضلة.",
            "180+ Chapters", "📖"),
        Manga("The Beginning After The End", "مغامرات",
            "ملك قوي يولد من جديد في عالم مليء بالسحر.",
            "190+ Chapters", "🐉"),
        Manga("Nano Machine", "قتال",
            "تقنية مستقبلية تغير حياة محارب.",
            "250+ Chapters", "⚡"),
        Manga("Return of the Mount Hua Sect", "قتال",
            "محارب أسطوري يعود لاستعادة مجد طائفته.",
            "130+ Chapters", "🗡️"),
        Manga("The Greatest Estate Developer", "كوميديا",
            "مهندس يجد نفسه داخل عالم خيالي.",
            "160+ Chapters", "🏰")
    )

    private data class Manga(
        val title: String,
        val genre: String,
        val description: String,
        val chapters: String,
        val icon: String
    )

    private data class TranslationItem(
        val rect: Rect,
        val text: String
    )

    private val pages = mutableListOf<Uri>()
    private var translator: Translator? = null
    private var currentReaderContainer: LinearLayout? = null
    private var readerStatus: TextView? = null

    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isNotEmpty()) {
                pages.clear()

                uris.forEach { uri ->
                    try {
                        contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    } catch (_: Exception) {}

                    pages.add(uri)
                }

                showReader()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        showHome()
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun gradient(a: Int, b: Int, radius: Int) =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(a, b)
        ).apply {
            cornerRadius = dp(radius).toFloat()
        }

    private fun box(color: Int, radius: Int) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun text(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER_VERTICAL
        typeface = if (bold) Typeface.DEFAULT_BOLD
                   else Typeface.DEFAULT
    }

    private fun vertical() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
    }

    private fun horizontal() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun addText(
        layout: LinearLayout,
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ) {
        layout.addView(text(value, size, color, bold))
    }

    private fun button(
        value: String,
        color: Int = purple,
        action: () -> Unit
    ) = text(value, 14f, white, true).apply {
        gravity = Gravity.CENTER
        setPadding(dp(14), dp(13), dp(14), dp(13))
        background = box(color, 15)
        isClickable = true
        setOnClickListener { action() }
    }

    private fun makeRoot(): LinearLayout {
        return vertical().apply {
            setBackgroundColor(bg)
        }
    }

    // =========================
    // HOME
    // =========================

    private fun showHome() {

        root = makeRoot()

        val scroll = ScrollView(this)
        val page = vertical().apply {
            setPadding(dp(17), dp(22), dp(17), dp(25))
        }

        val header = horizontal()

        header.addView(text("🐉", 35f))

        val brand = vertical().apply {
            setPadding(dp(10), 0, 0, 0)
        }

        addText(brand, "DRAGON MANGA", 22f, white, true)
        addText(brand, "YOUR WORLD OF MANHWA", 10f, neon)

        header.addView(brand)

        header.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        header.addView(text("✦", 27f, neon))

        page.addView(header)
        page.addView(space(28))

        addText(page, "اكتشف عالم المانهوا", 25f, white, true)
        addText(page, "Discover your next favorite story", 12f, gray)

        page.addView(space(18))

        val banner = vertical().apply {
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = gradient(
                Color.rgb(85, 30, 160),
                Color.rgb(19, 12, 38),
                22
            )
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        addText(banner, "✦ FEATURED MANHWA", 11f, neon, true)
        banner.addView(space(12))
        addText(banner, "SOLO LEVELING", 26f, white, true)
        addText(banner, "العودة من الظلال تبدأ الآن", 15f)
        addText(banner, "ACTION • FANTASY • ADVENTURE", 10f, gray)

        banner.addView(space(15))

        banner.addView(
            button("اقرأ الآن  ←") {
                showDetails(mangas[0])
            },
            LinearLayout.LayoutParams(dp(145), dp(48))
        )

        page.addView(banner)
        page.addView(space(24))

        addText(page, "ابحث عن مانهوا", 19f, white, true)
        addText(page, "Search your favorite Manhwa", 11f, gray)

        page.addView(space(10))

        searchBox = EditText(this).apply {
            hint = "🔍  Search / ابحث هنا..."
            textSize = 14f
            setTextColor(white)
            setHintTextColor(gray)
            background = box(card, 15)
            setPadding(dp(16), dp(13), dp(16), dp(13))
            setSingleLine(true)
        }

        page.addView(
            searchBox,
            LinearLayout.LayoutParams(-1, dp(52))
        )

        page.addView(space(23))

        addText(page, "التصنيفات", 20f, white, true)
        addText(page, "Explore genres", 11f, gray)
        page.addView(space(12))

        val categoryScroll = HorizontalScrollView(this)
        val categories = horizontal()

        val names = listOf(
            "الكل", "أكشن", "فانتازيا",
            "مغامرات", "قتال", "كوميديا"
        )

        names.forEach { name ->

            val chip = text(
                name, 13f,
                if (selectedCategory == name) white else gray,
                true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(17), dp(10), dp(17), dp(10))
                background = box(
                    if (selectedCategory == name) purple else card,
                    30
                )

                setOnClickListener {
                    selectedCategory = name
                    showHome()
                }
            }

            categories.addView(
                chip,
                LinearLayout.LayoutParams(-2, dp(42)).apply {
                    marginEnd = dp(8)
                }
            )
        }

        categoryScroll.addView(categories)
        page.addView(categoryScroll)
        page.addView(space(25))

        addText(page, "الأكثر شعبية", 21f, white, true)
        addText(page, "TRENDING NOW", 11f, neon, true)

        page.addView(space(15))

        mangaContainer = vertical()
        page.addView(mangaContainer)

        updateMangaList()

        searchBox.setText(currentQuery)

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                currentQuery = s.toString()
                updateMangaList()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        page.addView(space(25))
        addText(page, "DRAGON MANGA © 2026", 11f, gray)

        scroll.addView(page)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        addBottomNavigation()
        setContentView(root)
    }

    private fun updateMangaList() {

        mangaContainer.removeAllViews()

        val filtered = mangas.filter {
            val search =
                it.title.contains(currentQuery, true) ||
                it.genre.contains(currentQuery, true)

            val category =
                selectedCategory == "الكل" ||
                it.genre == selectedCategory

            search && category
        }

        if (filtered.isEmpty()) {
            val empty = text("لا توجد نتائج", 16f, gray)
            empty.gravity = Gravity.CENTER
            mangaContainer.addView(empty)
            return
        }

        filtered.forEach { manga ->

            val item = horizontal().apply {
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = box(card, 17)
                isClickable = true
                setOnClickListener { showDetails(manga) }
            }

            val cover = text(manga.icon, 36f).apply {
                gravity = Gravity.CENTER
                background = gradient(
                    Color.rgb(90, 38, 160),
                    Color.rgb(26, 15, 48),
                    14
                )
            }

            item.addView(
                cover,
                LinearLayout.LayoutParams(dp(76), dp(100))
            )

            val details = vertical().apply {
                setPadding(dp(13), 0, 0, 0)
            }

            addText(details, manga.title, 15f, white, true)
            details.addView(space(7))
            addText(details, manga.genre, 12f, neon)
            details.addView(space(7))
            addText(details, manga.chapters, 10f, gray)

            item.addView(
                details,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            mangaContainer.addView(item)
            mangaContainer.addView(space(11))
        }
    }

    // =========================
    // BOTTOM NAVIGATION
    // =========================

    private fun addBottomNavigation() {

        val nav = horizontal().apply {
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(8), dp(5), dp(8))
            background = box(card, 0)
        }

        val names = listOf(
            "⌂\nالرئيسية",
            "⌕\nاكتشف",
            "♡\nمكتبتي",
            "◉\nحسابي"
        )

        names.forEachIndexed { index, name ->

            val item = text(name, 12f, neon, true).apply {
                gravity = Gravity.CENTER
                setOnClickListener {
                    when (index) {
                        0 -> showHome()
                        1 -> showExplore()
                        2 -> showLibrary()
                        3 -> showProfile()
                    }
                }
            }

            nav.addView(
                item,
                LinearLayout.LayoutParams(0, dp(52), 1f)
            )
        }

        root.addView(nav)
    }

    // =========================
    // MANGA DETAILS
    // =========================

    private fun showDetails(manga: Manga) {

        val page = vertical().apply {
            setPadding(dp(20), dp(25), dp(20), dp(20))
            setBackgroundColor(bg)
        }

        page.addView(button("← رجوع", card) { showHome() })
        page.addView(space(25))

        val cover = text(manga.icon, 85f).apply {
            gravity = Gravity.CENTER
            background = gradient(
                Color.rgb(100, 40, 180),
                Color.rgb(20, 15, 40),
                22
            )
        }

        page.addView(
            cover,
            LinearLayout.LayoutParams(-1, dp(190))
        )

        page.addView(space(22))
        addText(page, manga.title, 25f, white, true)
        addText(page, manga.genre + " • " + manga.chapters, 12f, neon)

        page.addView(space(20))
        addText(page, "عن المانهوا", 20f, white, true)
        addText(page, manga.description, 15f, gray)

        page.addView(space(20))

        page.addView(
            button("♡  إضافة إلى مكتبتي") {
                saveManga(manga)
            }
        )

        page.addView(space(12))

        page.addView(
            button("＋ استيراد فصول وصور", card) {
                chooseImages()
            }
        )

        setContentView(page)
    }

    // =========================
    // LIBRARY
    // =========================

    private fun saveManga(manga: Manga) {

        val saved = prefs.getStringSet("library", emptySet())
            ?.toMutableSet() ?: mutableSetOf()

        saved.add(manga.title)

        prefs.edit()
            .putStringSet("library", saved)
            .apply()

        Toast.makeText(
            this,
            "تمت الإضافة إلى مكتبتك",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showLibrary() {

        val page = vertical().apply {
            setPadding(dp(18), dp(25), dp(18), dp(20))
            setBackgroundColor(bg)
        }

        page.addView(button("← الرئيسية", card) { showHome() })
        page.addView(space(25))

        addText(page, "مكتبتي", 27f, white, true)
        addText(page, "MY COLLECTION", 11f, neon)

        page.addView(space(18))

        val saved = prefs.getStringSet("library", emptySet())
            ?: emptySet()

        if (saved.isEmpty()) {
            addText(page, "مكتبتك فارغة حالياً", 16f, gray)
        } else {
            saved.forEach { title ->
                val manga = mangas.find { it.title == title }
                if (manga != null) {
                    page.addView(
                        button("${manga.icon}  ${manga.title}", card) {
                            showDetails(manga)
                        }
                    )
                    page.addView(space(10))
                }
            }
        }

        page.addView(space(25))
        page.addView(
            button("＋ استيراد مانهوا") {
                chooseImages()
            }
        )

        setContentView(page)
    }

    // =========================
    // EXPLORE / PROFILE
    // =========================

    private fun showExplore() {
        selectedCategory = "الكل"
        showHome()
        searchBox.requestFocus()
    }

    private fun showProfile() {
        val page = vertical().apply {
            setPadding(dp(20), dp(30), dp(20), dp(20))
            setBackgroundColor(bg)
        }

        page.addView(button("← رجوع", card) { showHome() })
        page.addView(space(30))
        addText(page, "🐉 DRAGON MANGA", 25f, neon, true)
        addText(page, "حسابك الشخصي", 18f)
        page.addView(space(20))
        addText(page, "إصدار التطبيق: 2.0", 13f, gray)
        addText(page, "اللغة: العربية / English", 13f, gray)

        setContentView(page)
    }

    // =========================
    // IMAGE IMPORT
    // =========================

    private fun chooseImages() {
        imagePicker.launch(arrayOf("image/*"))
    }

    // =========================
    // READER
    // =========================

    private fun showReader() {

        val page = vertical().apply {
            setBackgroundColor(bg)
            setPadding(dp(10), dp(12), dp(10), dp(20))
        }

        val header = horizontal()

        header.addView(
            button("← رجوع", card) {
                showHome()
            }
        )

        header.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        header.addView(
            button("＋ صفحة", purple) {
                chooseImages()
            }
        )

        page.addView(header)
        page.addView(space(12))

        addText(page, "DRAGON READER", 20f, neon, true)

        readerStatus = text(
            "جاري تجهيز القارئ...",
            12f,
            gray
        )

        page.addView(readerStatus!!)
        page.addView(space(10))

        val translateButton = button("🌐 ترجمة الصفحات إلى العربية") {
            startTranslation()
        }

        page.addView(translateButton)
        page.addView(space(12))

        val scroll = ScrollView(this)
        val images = vertical()

        currentReaderContainer = images

        scroll.addView(images)

        page.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        setContentView(page)

        renderPages()
    }

    private fun renderPages() {

        val container = currentReaderContainer ?: return
        container.removeAllViews()

        pages.forEachIndexed { index, uri ->

            val title = text(
                "PAGE ${index + 1}",
                12f,
                neon,
                true
            )

            container.addView(title)
            container.addView(space(8))

            val image = ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                background = box(card, 8)
            }

            container.addView(
                image,
                LinearLayout.LayoutParams(-1, -2)
            )

            container.addView(space(18))

            Thread {
                try {
                    val bitmap = contentResolver.openInputStream(uri)
                        ?.use { BitmapFactory.decodeStream(it) }

                    runOnUiThread {
                        if (bitmap != null) {
                            image.setImageBitmap(bitmap)
                        } else {
                            readerStatus?.text =
                                "تعذر فتح إحدى الصور"
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        readerStatus?.text =
                            "خطأ في تحميل الصورة"
                    }
                }
            }.start()
        }

        readerStatus?.text = "عدد الصفحات: ${pages.size}"
    }

    // =========================
    // OCR + TRANSLATION
    // =========================

    private fun startTranslation() {

        if (pages.isEmpty()) {
            readerStatus?.text = "استورد صوراً أولاً"
            return
        }

        readerStatus?.text =
            "جاري تجهيز الترجمة..."

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.ARABIC)
            .build()

        translator?.close()

        translator = Translation.getClient(options)

        val conditions = DownloadConditions.Builder().build()

        translator?.downloadModelIfNeeded(conditions)
            ?.addOnSuccessListener {
                readerStatus?.text =
                    "تم تجهيز نموذج الترجمة. جاري الفحص..."

                processPage(0)
            }
            ?.addOnFailureListener { error ->
                readerStatus?.text =
                    "تعذر تحميل نموذج الترجمة: ${error.localizedMessage}"
            }
    }

    private fun processPage(index: Int) {

        if (index >= pages.size) {
            readerStatus?.text =
                "اكتملت ترجمة الصفحات"
            return
        }

        readerStatus?.text =
            "ترجمة الصفحة ${index + 1} من ${pages.size}"

        val uri = pages[index]

        Thread {
            try {
                val bitmap = contentResolver.openInputStream(uri)
                    ?.use { BitmapFactory.decodeStream(it) }

                runOnUiThread {
                    if (bitmap == null) {
                        processPage(index + 1)
                        return@runOnUiThread
                    }

                    recognizeAndTranslate(bitmap, index)
                }
            } catch (_: Exception) {
                runOnUiThread {
                    processPage(index + 1)
                }
            }
        }.start()
    }

    private fun recognizeAndTranslate(
        bitmap: Bitmap,
        pageIndex: Int
    ) {

        val recognizer = TextRecognition.getClient(
            TextRecognizerOptions.DEFAULT_OPTIONS
        )

        val image = InputImage.fromBitmap(bitmap, 0)

        recognizer.process(image)
            .addOnSuccessListener { result ->

                val lines = result.textBlocks
                    .flatMap { it.lines }
                    .filter { it.text.isNotBlank() }

                if (lines.isEmpty()) {
                    readerStatus?.text =
                        "لم يتم العثور على نص في الصفحة"
                    recognizer.close()
                    processPage(pageIndex + 1)
                    return@addOnSuccessListener
                }

                val translated = mutableListOf<TranslationItem>()
                var completed = 0

                lines.forEach { line ->

                    val rect = line.boundingBox ?: Rect()

                    translator?.translate(line.text)
                        ?.addOnSuccessListener { arabic ->

                            synchronized(translated) {
                                translated.add(
                                    TranslationItem(
                                        Rect(rect),
                                        arabic
                                    )
                                )

                                completed++

                                if (completed == lines.size) {
                                    runOnUiThread {
                                        showTranslatedPage(
                                            pageIndex,
                                            bitmap,
                                            translated.toList()
                                        )
                                        recognizer.close()
                                        processPage(pageIndex + 1)
                                    }
                                }
                            }
                        }
                        ?.addOnFailureListener {
                            synchronized(translated) {
                                completed++

                                if (completed == lines.size) {
                                    runOnUiThread {
                                        showTranslatedPage(
                                            pageIndex,
                                            bitmap,
                                            translated.toList()
                                        )
                                        recognizer.close()
                                        processPage(pageIndex + 1)
                                    }
                                }
                            }
                        }
                }
            }
            .addOnFailureListener {
                recognizer.close()
                processPage(pageIndex + 1)
            }
    }

    private fun showTranslatedPage(
        index: Int,
        bitmap: Bitmap,
        items: List<TranslationItem>
    ) {

        val container = currentReaderContainer ?: return

        val imageView = container.getChildAt(index * 4 + 2)

        if (imageView is ImageView) {
            imageView.setImageDrawable(null)

            val overlay = TranslationOverlayView(
                this,
                bitmap,
                items
            )

            val parent = imageView.parent as? LinearLayout

            if (parent != null) {
                val position = parent.indexOfChild(imageView)
                parent.removeViewAt(position)
                parent.addView(
                    overlay,
                    position,
                    LinearLayout.LayoutParams(
                        -1,
                        dp(
                            (bitmap.height.toFloat() /
                                bitmap.width *
                                360f).toInt()
                        )
                    )
                )
            }
        }
    }

    // =========================
    // TRANSLATION OVERLAY
    // =========================

    private inner class TranslationOverlayView(
        context: Context,
        private val bitmap: Bitmap,
        private val translations: List<TranslationItem>
    ) : View(context) {

        private val imagePaint = Paint(
            Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG
        )

        private val backgroundPaint = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = Color.rgb(245, 240, 255)
            style = Paint.Style.FILL
        }

        private val textPaint = Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {
            color = Color.rgb(25, 15, 40)
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(
                "sans-serif",
                Typeface.BOLD
            )
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val scale = width.toFloat() / bitmap.width
            val heightRatio = height.toFloat() / bitmap.height

            canvas.drawBitmap(
                bitmap,
                null,
                RectF(0f, 0f, width.toFloat(), height.toFloat()),
                imagePaint
            )

            translations.forEach { item ->

                val rect = item.rect

                val left = rect.left * scale
                val top = rect.top * heightRatio
                val right = rect.right * scale
                val bottom = rect.bottom * heightRatio

                val padding = dp(4).toFloat()

                canvas.drawRoundRect(
                    left - padding,
                    top - padding,
                    right + padding,
                    bottom + padding,
                    dp(5).toFloat(),
                    dp(5).toFloat(),
                    backgroundPaint
                )

                textPaint.textSize =
                    (bottom - top).coerceIn(
                        dp(10).toFloat(),
                        dp(24).toFloat()
                    )

                canvas.drawText(
                    item.text,
                    right,
                    bottom - dp(2),
                    textPaint
                )
            }
        }
    }

    override fun onDestroy() {
        translator?.close()
        translator = null
        super.onDestroy()
    }
}