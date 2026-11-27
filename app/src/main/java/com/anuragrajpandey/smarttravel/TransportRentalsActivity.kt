package com.anuragrajpandey.smarttravel

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import com.google.android.material.card.MaterialCardView
import java.net.URLEncoder
import java.util.Locale
import kotlin.concurrent.thread

class TransportRentalsActivity : AppCompatActivity() {
    private val blue = 0xFF006CE4.toInt()
    private val gold = 0xFFFFB700.toInt()
    private val ink = 0xFF172B4D.toInt()
    private val muted = 0xFF69778C.toInt()
    private val bg = 0xFFF5F7FB.toInt()
    private val border = 0xFFE5EAF2.toInt()

    private lateinit var queryInput: EditText
    private lateinit var progress: ProgressBar
    private lateinit var statusView: TextView
    private lateinit var body: LinearLayout

    private var searchGeneration = 0
    private var currentCity: CityLocation? = null
    private var currentRentals: List<CityPlace> = emptyList()
    private var currentShowrooms: List<CityPlace> = emptyList()
    private var activeFilter = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = Color.WHITE
        buildUi()
        val initial = intent.getStringExtra("city_query").orEmpty().ifBlank { "Goa" }
        queryInput.setText(initial)
        searchTransport(initial)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun shape(color: Int, r: Int = 16) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(r).toFloat()
    }

    private fun text(value: String, size: Int = 14, color: Int = ink, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(2), 0, dp(4))
        }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        // Top bar
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(10), dp(16), dp(8))
        }
        val back = TextView(this).apply {
            text = "‹"
            textSize = 34f
            setTextColor(ink)
            gravity = Gravity.CENTER
            setOnClickListener { finish() }
        }
        top.addView(back, LinearLayout.LayoutParams(dp(42), dp(44)))
        top.addView(text("Rentals & Showrooms", 20, ink, true), LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(top)

        // Search box
        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(Color.WHITE, 18)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        queryInput = EditText(this).apply {
            hint = "Enter city/place (e.g. Goa, Rishikesh, Manali)"
            setSingleLine(true)
            textSize = 14.5f
            setTextColor(ink)
            setHintTextColor(muted)
            background = shape(bg, 12)
            setPadding(dp(13), dp(11), dp(13), dp(11))
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    searchTransport(text.toString())
                    true
                } else {
                    false
                }
            }
        }
        searchBox.addView(queryInput, LinearLayout.LayoutParams(-1, dp(48)))

        val goBtn = TextView(this).apply {
            text = "🛵  Find Activa, bike rentals & showrooms"
            gravity = Gravity.CENTER
            textSize = 14f
            setTextColor(ink)
            setTypeface(typeface, Typeface.BOLD)
            background = shape(gold, 12)
            setPadding(dp(12), dp(13), dp(12), dp(13))
            setOnClickListener { searchTransport(queryInput.text.toString()) }
        }
        searchBox.addView(goBtn, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(9) })
        root.addView(searchBox, LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(16), dp(4), dp(16), dp(8))
        })

        // Quick city chips
        val quickScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val quickRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(2), dp(16), dp(6))
        }
        listOf("Goa", "Rishikesh", "Manali", "Jaipur", "Pondicherry", "Leh", "Mathura", "Udaipur").forEach { city ->
            val chip = TextView(this).apply {
                text = city
                textSize = 12.5f
                setTextColor(ink)
                setTypeface(typeface, Typeface.BOLD)
                background = shape(Color.WHITE, 18)
                setPadding(dp(13), dp(7), dp(13), dp(7))
                setOnClickListener {
                    queryInput.setText(city)
                    searchTransport(city)
                }
            }
            quickRow.addView(chip, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })
        }
        quickScroll.addView(quickRow)
        root.addView(quickScroll)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleLarge).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(dp(44), dp(44)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(6)
        })

        statusView = text("Search any location to view nearby rental shops and bike/vehicle showrooms.", 12.5f.toInt(), muted)
        statusView.setPadding(dp(18), dp(6), dp(18), dp(6))
        root.addView(statusView)

        val scroll = NestedScrollView(this)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(28))
        }
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun searchTransport(raw: String) {
        val cityQuery = raw.trim()
        if (cityQuery.isBlank()) {
            queryInput.error = "Enter a city or area"
            return
        }
        val gen = ++searchGeneration
        progress.visibility = View.VISIBLE
        statusView.text = "Searching Activa, bike rentals & showrooms near $cityQuery…"
        body.removeAllViews()
        thread {
            try {
                val (city, rentals, showrooms) = CityDataRepository.fetchTransportPlaces(cityQuery)
                runOnUiThread {
                    if (isFinishing || isDestroyed || gen != searchGeneration) return@runOnUiThread
                    progress.visibility = View.GONE
                    currentCity = city
                    currentRentals = rentals
                    currentShowrooms = showrooms
                    val loc = listOf(city.name, city.region, city.country).filter { it.isNotBlank() }.joinToString(", ")
                    statusView.text = "$loc · ${rentals.size} rental spot(s) & ${showrooms.size} showroom(s)/shop(s)"
                    renderResults()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (isFinishing || isDestroyed || gen != searchGeneration) return@runOnUiThread
                    progress.visibility = View.GONE
                    statusView.text = "Could not load transport spots."
                    body.removeAllViews()
                    infoCard("Search error", e.message ?: "Check your internet connection and try again.")
                }
            }
        }
    }

    private fun renderResults() {
        body.removeAllViews()
        val city = currentCity ?: return

        // Indicative self-trip rental guide
        infoCard(
            "🛵 Self-ride rental guide (${city.name})",
            "• Activa / Scooter: ~₹400–₹700 / day\n" +
                "• Gear Bike / Cruiser: ~₹900–₹1,800 / day\n" +
                "• Self-drive Car: ~₹1,800–₹3,500 / day\n" +
                "Carry original Driving Licence + Aadhaar/ID, inspect brakes/tyres, and take a quick walk-around video before riding."
        )

        // Filter pills
        val filterRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4), 0, dp(10))
        }
        listOf("All", "Rental Shops", "Showrooms & Shops").forEach { label ->
            val active = activeFilter == label
            val pill = TextView(this).apply {
                text = label
                textSize = 12.5f
                setTextColor(if (active) Color.WHITE else ink)
                setTypeface(typeface, Typeface.BOLD)
                background = shape(if (active) blue else Color.WHITE, 18)
                setPadding(dp(13), dp(8), dp(13), dp(8))
                setOnClickListener {
                    activeFilter = label
                    renderResults()
                }
            }
            filterRow.addView(pill, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })
        }
        body.addView(filterRow)

        val showRentals = activeFilter == "All" || activeFilter == "Rental Shops"
        val showShowrooms = activeFilter == "All" || activeFilter == "Showrooms & Shops"

        if (showRentals) {
            sectionHeader("🛵 Nearby Activa, bike & car rental shops", "Mapped rental agencies & two-wheeler hire points")
            if (currentRentals.isEmpty()) {
                infoCard(
                    "No mapped rental shops in OpenStreetMap here",
                    "Smaller towns often list rentals on Google Maps rather than OpenStreetMap. Use the live map search button below."
                )
            } else {
                currentRentals.forEach { transportCard(it, isRental = true) }
            }
        }

        if (showShowrooms) {
            sectionHeader("🏍 Nearby bike, scooter & car showrooms", "Authorized dealers, two-wheeler showrooms & repair shops")
            if (currentShowrooms.isEmpty()) {
                infoCard(
                    "No mapped showrooms found here",
                    "Tap the live map search below to locate nearby Honda, TVS, Yamaha, Royal Enfield or car showrooms."
                )
            } else {
                currentShowrooms.forEach { transportCard(it, isRental = false) }
            }
        }

        sectionHeader("Search live on Maps", "Open local map apps for real-time phone numbers, reviews & exact shop pins")
        val mapRentalsBtn = actionButton("📍  Search Activa / bike rentals near ${city.name}", primary = true) {
            openMapSearch("activa bike scooter rental near ${city.name}", city)
        }
        body.addView(mapRentalsBtn, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })

        val mapShowroomsBtn = actionButton("🏍  Search bike & scooter showrooms near ${city.name}", primary = false) {
            openMapSearch("two wheeler bike showroom near ${city.name}", city)
        }
        body.addView(mapShowroomsBtn, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun sectionHeader(title: String, sub: String) {
        body.addView(text(title, 17, ink, true), LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(10)
            bottomMargin = dp(1)
        })
        body.addView(text(sub, 12, muted), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
    }

    private fun infoCard(title: String, desc: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(Color.WHITE, 16)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        box.addView(text(title, 15, ink, true))
        box.addView(text(desc, 12.5f.toInt(), muted))
        body.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun transportCard(place: CityPlace, isRental: Boolean) {
        val card = MaterialCardView(this).apply {
            radius = dp(16).toFloat()
            cardElevation = dp(1).toFloat()
            setCardBackgroundColor(Color.WHITE)
            strokeWidth = dp(1)
            strokeColor = border
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(11))
        }

        val badgeText = if (isRental) "🛵 RENTAL SHOP" else "🏍 SHOWROOM / SHOP"
        val badgeBg = if (isRental) 0xFFE6F7EE.toInt() else 0xFFEAF3FF.toInt()
        val badgeFg = if (isRental) 0xFF0B7A43.toInt() else blue
        val badge = TextView(this).apply {
            text = badgeText
            textSize = 10f
            setTextColor(badgeFg)
            setTypeface(typeface, Typeface.BOLD)
            background = shape(badgeBg, 8)
            setPadding(dp(8), dp(4), dp(8), dp(4))
        }
        box.addView(badge, LinearLayout.LayoutParams(-2, -2).apply { bottomMargin = dp(4) })
        box.addView(text(place.name, 16, ink, true))
        box.addView(text(place.detail, 12.5f.toInt(), muted))
        if (!place.phone.isNullOrBlank()) {
            box.addView(text("📞 ${place.phone}", 12.5f.toInt(), blue, true))
        }

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(6), 0, 0)
        }
        actions.addView(chipAction("📍 Directions") {
            openUrl("https://www.openstreetmap.org/?mlat=${place.latitude}&mlon=${place.longitude}#map=17/${place.latitude}/${place.longitude}")
        }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })

        if (!place.phone.isNullOrBlank()) {
            actions.addView(chipAction("📞 Call") {
                runCatching { startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${place.phone}"))) }
            }, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) })
        }
        if (!place.website.isNullOrBlank()) {
            actions.addView(chipAction("🌐 Website") {
                openUrl(place.website)
            }, LinearLayout.LayoutParams(-2, -2))
        }
        box.addView(actions)
        card.addView(box)
        body.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
    }

    private fun chipAction(label: String, onClick: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 12f
        setTextColor(blue)
        setTypeface(typeface, Typeface.BOLD)
        background = shape(0xFFEAF3FF.toInt(), 10)
        setPadding(dp(11), dp(8), dp(11), dp(8))
        setOnClickListener { onClick() }
    }

    private fun actionButton(label: String, primary: Boolean, onClick: () -> Unit) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 13.5f
        setTextColor(if (primary) Color.WHITE else blue)
        setTypeface(typeface, Typeface.BOLD)
        background = shape(if (primary) blue else 0xFFEAF3FF.toInt(), 12)
        setPadding(dp(12), dp(13), dp(12), dp(13))
        setOnClickListener { onClick() }
    }

    private fun openMapSearch(query: String, city: CityLocation) {
        val enc = URLEncoder.encode(query, "UTF-8")
        val geoUri = Uri.parse("geo:${city.latitude},${city.longitude}?q=$enc")
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
        if (geoIntent.resolveActivity(packageManager) != null) {
            startActivity(geoIntent)
        } else {
            openUrl("https://www.openstreetmap.org/search?query=$enc#map=14/${city.latitude}/${city.longitude}")
        }
    }

    private fun openUrl(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }
}
