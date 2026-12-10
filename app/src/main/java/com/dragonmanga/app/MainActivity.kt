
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
import android.text.Editable
import android.text.TextWatcher
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(10, 10, 17)
    private val card = Color.rgb(25, 24, 39)
    private val purple = Color.rgb(145, 75, 255)
    private val neon = Color.rgb(190, 130, 255)
    private val white = Color.WHITE
    private val gray = Color.rgb(165, 162, 180)

    private lateinit var root: LinearLayout
    private lateinit var mangaContainer: LinearLayout
    private lateinit var searchBox: EditText

    private var selectedCategory = "الكل"
    private var currentQuery = ""

    private data class Manga(
        val title: String,
        val genre: String,
        val description: String,
        val chapters: String,
        val icon: String
    )

    private val mangas = listOf(
        Manga(
            "Solo Leveling",
            "أكشن",
            "صياد ضعيف يحصل على قدرة غامضة تجعله يتطور باستمرار.",
            "200+ Chapters",
            "⚔️"
        ),
        Manga(
            "Omniscient Reader",
            "فانتازيا",
            "قارئ يجد نفسه داخل عالم روايته المفضلة.",
            "180+ Chapters",
            "📖"
        ),
        Manga(
            "The Beginning After The End",
            "مغامرات",
            "ملك قوي يولد من جديد في عالم مليء بالسحر.",
            "190+ Chapters",
            "🐉"
        ),
        Manga(
            "Nano Machine",
            "قتال",
            "تقنية مستقبلية تغير حياة محارب في عالم الفنون القتالية.",
            "250+ Chapters",
            "⚡"
        ),
        Manga(
            "Return of the Mount Hua Sect",
            "قتال",
            "محارب أسطوري يعود للحياة لاستعادة مجد طائفته.",
            "130+ Chapters",
            "🗡️"
        ),
        Manga(
            "The Greatest Estate Developer",
            "كوميديا",
            "مهندس يجد نفسه داخل عالم خيالي.",
            "160+ Chapters",
            "🏰"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        showHome()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private fun gradient(
        first: Int,
        second: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(first, second)
        ).apply {
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun box(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun label(
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER_VERTICAL
            typeface = if (bold)
                Typeface.DEFAULT_BOLD
            else Typeface.DEFAULT
        }
    }

    private fun vertical(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
    }

    private fun horizontal(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
    }

    private fun space(height: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(1, dp(height))
        }
    }

    private fun addText(
        layout: LinearLayout,
        value: String,
        size: Float,
        color: Int = white,
        bold: Boolean = false
    ) {
        layout.addView(label(value, size, color, bold))
    }

    private fun button(
        value: String,
        color: Int = purple,
        action: () -> Unit
    ): TextView {
        return label(value, 15f, white, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = box(color, 15)
            setOnClickListener { action() }
        }
    }

    private fun showHome() {
        root = vertical().apply {
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        val page = vertical().apply {
            setPadding(dp(17), dp(22), dp(17), dp(25))
        }

        // HEADER

        val header = horizontal()

        val logo = label("🐉", 34f)
        header.addView(logo)

        val brand = vertical().apply {
            setPadding(dp(10), 0, 0, 0)
        }

        addText(brand, "DRAGON MANGA", 22f, white, true)
        addText(brand, "READ • DISCOVER • ENJOY", 10f, neon)

        header.addView(brand)

        val spacer = View(this)
        header.addView(
            spacer,
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        header.addView(
            label("♧", 25f, neon).apply {
                gravity = Gravity.CENTER
            }
        )

        page.addView(header)
        page.addView(space(28))

        // WELCOME

        addText(page, "اكتشف عالماً جديداً", 25f, white, true)
        addText(page, "Discover your next favorite Manhwa", 12f, gray)

        page.addView(space(18))

        // FEATURED BANNER

        val banner = vertical().apply {
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = gradient(
                Color.rgb(65, 25, 125),
                Color.rgb(20, 14, 40),
                22
            )
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        addText(banner, "✦  FEATURED MANHWA", 11f, neon, true)
        banner.addView(space(12))
        addText(banner, "SOLO LEVELING", 25f, white, true)
        addText(banner, "العودة من الظلال تبدأ الآن", 15f)
        addText(banner, "Action • Fantasy • Adventure", 11f, gray)
        banner.addView(space(18))

        banner.addView(
            button("اقرأ الآن  ←", purple) {
                showDetails(mangas[0])
            },
            LinearLayout.LayoutParams(
                dp(145), dp(48)
            )
        )

        page.addView(banner)
        page.addView(space(25))

        // SEARCH

        addText(page, "ابحث عن مانهوا", 19f, white, true)
        addText(page, "Find your favorite story", 11f, gray)

        page.addView(space(10))

        searchBox = EditText(this).apply {
            hint = "Search / ابحث هنا..."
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

        page.addView(space(24))

        // CATEGORIES

        addText(page, "التصنيفات", 20f, white, true)
        addText(page, "Browse by genre", 11f, gray)

        page.addView(space(12))

        val categories = horizontal()
        val categoryScroll = HorizontalScrollView(this)

        val categoryNames = listOf(
            "الكل",
            "أكشن",
            "فانتازيا",
            "مغامرات",
            "قتال",
            "كوميديا"
        )

        categoryNames.forEach { name ->

            val chip = label(
                name,
                13f,
                if (name == selectedCategory) white else gray,
                true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(dp(17), dp(10), dp(17), dp(10))

                background = box(
                    if (name == selectedCategory) purple
                    else card,
                    30
                )

                setOnClickListener {
                    selectedCategory = name
                    showHome()
                }
            }

            categories.addView(
                chip,
                LinearLayout.LayoutParams(
                    -2, dp(42)
                ).apply {
                    marginEnd = dp(8)
                }
            )
        }

        categoryScroll.addView(categories)
        page.addView(categoryScroll)

        page.addView(space(25))

        // MANGA SECTION

        val heading = horizontal()

        val headingText = vertical()
        addText(headingText, "الأكثر شعبية", 21f, white, true)
        addText(headingText, "Popular Manhwa", 11f, gray)

        heading.addView(headingText)

        heading.addView(
            View(this),
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        heading.addView(
            label("VIEW ALL  →", 10f, neon, true)
        )

        page.addView(heading)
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

        // FOOTER

        addText(page, "YOUR WORLD. YOUR STORIES.", 12f, neon, true)

        addText(
            page,
            "Dragon Manga © 2026",
            11f,
            gray
        )

        scroll.addView(page)

        root.addView(
            scroll,
            LinearLayout.LayoutParams( -1, 0, 1f )
        )

        addBottomNavigation()
        setContentView(root)
    }

    private fun updateMangaList() {

        mangaContainer.removeAllViews()

        val filtered = mangas.filter {
            val matchesSearch =
                it.title.contains(currentQuery, true) ||
                it.genre.contains(currentQuery, true)

            val matchesCategory =
                selectedCategory == "الكل" ||
                it.genre == selectedCategory

            matchesSearch && matchesCategory
        }

        if (filtered.isEmpty()) {
            val empty = label(
                "لا توجد نتائج\nNo results found",
                16f,
                gray
            )
            empty.gravity = Gravity.CENTER
            mangaContainer.addView(empty)
            return
        }

        filtered.forEach { manga ->

            val item = horizontal().apply {
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = box(card, 17)
                layoutDirection = View.LAYOUT_DIRECTION_LTR
                isClickable = true
                setOnClickListener {
                    showDetails(manga)
                }
            }

            val cover = label(
                manga.icon,
                35f
            ).apply {
                gravity = Gravity.CENTER
                background = gradient(
                    Color.rgb(75, 39, 135),
                    Color.rgb(27, 19, 49),
                    13
                )
            }

            item.addView(
                cover,
                LinearLayout.LayoutParams(dp(76), dp(100))
            )

            val details = vertical().apply {
                setPadding(dp(13), 0, 0, 0)
            }

            addText(details, manga.title, 16f, white, true)
            details.addView(space(6))
            addText(details, manga.genre, 12f, neon)
            details.addView(space(6))
            addText(details, manga.chapters, 10f, gray)

            item.addView(
                details,
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            mangaContainer.addView(item)

            mangaContainer.addView(space(11))
        }
    }

    private fun addBottomNavigation() {

        val nav = horizontal().apply {
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(10), dp(5), dp(10))
            background = box(card, 0)
        }

        val names = listOf(
            "⌂\nالرئيسية",
            "⌕\nاكتشف",
            "♡\nمكتبتي",
            "◉\nحسابي"
        )

        names.forEachIndexed { index, name ->

            val item = label(name, 12f, neon, true).apply {
                gravity = Gravity.CENTER
                setPadding(dp(5), dp(5), dp(5), dp(5))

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

    private fun showDetails(manga: Manga) {

        val page = vertical().apply {
            setBackgroundColor(bg)
            setPadding(dp(20), dp(25), dp(20), dp(20))
        }

        page.addView(
            button("←  رجوع", card) {
                showHome()
            }
        )

        page.addView(space(35))

        val cover = label(manga.icon, 85f).apply {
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

        page.addView(space(25))

        addText(page, manga.title, 25f, white, true)
        addText(page, manga.genre + " • " + manga.chapters, 12f, neon)

        page.addView(space(20))

        addText(page, "عن المانهوا", 20f, white, true)
        addText(page, manga.description, 15f, gray)

        page.addView(space(25))

        page.addView(
            button("＋ استيراد الفصل / Import Chapter") {
                chooseImage()
            }
        )

        page.addView(space(12))

        page.addView(
            button("♡  إضافة إلى مكتبتي", card) {
                Toast.makeText(
                    this,
                    "تم اختيار المانهوا",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        setContentView(page)
    }

    private fun showExplore() {
        showHome()
        searchBox.requestFocus()
    }

    private fun showLibrary() {
        showSimplePage(
            "مكتبتي",
            "MY LIBRARY",
            "ستظهر هنا المانهوا التي تحفظها."
        )
    }

    private fun showProfile() {
        showSimplePage(
            "حسابي",
            "MY PROFILE",
            "Welcome to Dragon Manga 🐉"
        )
    }

    private fun showSimplePage(
        title: String,
        subtitle: String,
        description: String
    ) {
        val page = vertical().apply {
            setPadding(dp(20), dp(30), dp(20), dp(20))
            setBackgroundColor(bg)
        }

        page.addView(
            button("← رجوع", card) {
                showHome()
            }
        )

        page.addView(space(35))
        addText(page, title, 27f, white, true)
        addText(page, subtitle, 12f, neon)
        page.addView(space(20))
        addText(page, description, 15f, gray)

        setContentView(page)
    }

    private fun chooseImage() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
        }
        startActivityForResult(intent, 100)
    }

    @Deprecated("Legacy image picker")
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
            showReader(data.data!!)
        }
    }

    private fun showReader(uri: Uri) {

        val scroll = ScrollView(this)

        val page = vertical().apply {
            setBackgroundColor(bg)
            setPadding(dp(12), dp(15), dp(12), dp(20))
        }

        page.addView(
            button("← رجوع", card) {
                showHome()
            }
        )

        page.addView(space(15))
        addText(page, "DRAGON READER", 20f, neon, true)
        addText(page, "Chapter Reader", 12f, gray)
        page.addView(space(15))

        val image = ImageView(this).apply {
            setImageURI(uri)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        page.addView(
            image,
            LinearLayout.LayoutParams(-1, -2)
        )

        page.addView(space(20))

        page.addView(
            button("＋ إضافة صفحة أخرى", purple) {
                chooseImage()
            }
        )

        scroll.addView(page)
        setContentView(scroll)
    }
}
