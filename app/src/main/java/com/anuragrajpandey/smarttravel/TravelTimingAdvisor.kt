package com.anuragrajpandey.smarttravel

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Calendar
import java.util.Locale

enum class AdviceTone { IDEAL, CROWDED, CAUTION }

data class MonthStatus(val month: String, val tone: AdviceTone)

data class TravelTimingAdvice(
    val placeLabel: String,
    val bestTime: String,
    val rushTimes: String,
    val avoidOrUnsafe: String,
    val rightNowTitle: String,
    val rightNowDetail: String,
    val rightNowTone: AdviceTone,
    val localTip: String,
    val monthCalendar: List<MonthStatus>
)

data class TripDateCheck(
    val title: String,
    val message: String,
    val tone: AdviceTone
)

object TravelTimingAdvisor {
    private val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    private data class TimingProfile(
        val keywords: List<String>,
        val bestTime: String,
        val rushTimes: String,
        val avoidOrUnsafe: String,
        val localTip: String,
        val tones: List<AdviceTone>
    )

    private fun tones(pattern: String): List<AdviceTone> {
        // 12-char pattern: I=Ideal, C=Crowded/Rush, X=Avoid/Unsafe
        return pattern.map {
            when (it) {
                'I' -> AdviceTone.IDEAL
                'C' -> AdviceTone.CROWDED
                else -> AdviceTone.CAUTION
            }
        }
    }

    private val profiles = listOf(
        TimingProfile(
            keywords = listOf("mathura", "vrindavan", "govardhan", "barsana", "gokul"),
            bestTime = "Mid-Oct to Nov (non-festival days) & Feb–Mar (outside Holi week) — pleasant 16°C–28°C weather and calmer ghats.",
            rushTimes = "Kartik month (around, just before & right after Diwali / Kartik Purnima), Janmashtami (Aug/Sep), and Holi (Mar) bring extreme pilgrim rush.",
            avoidOrUnsafe = "Avoid peak Kartik Purnima, Diwali week & main Holi days if you want to skip heavy crowd pressure & traffic jams; also avoid May–Jun extreme heat (42°C–46°C).",
            localTip = "Plan Mathura-Vrindavan a week before Kartik starts or 1–2 weeks after Diwali/Kartik Purnima, and visit Banke Bihari / ghats early morning (6–8 AM).",
            tones = tones("IICCXXCCICCI")
        ),
        TimingProfile(
            keywords = listOf("varanasi", "kashi", "banaras", "ayodhya", "prayagraj"),
            bestTime = "Nov to Feb (excluding main Dev Deepawali / Kumbh days) — cool riverside mornings and clear boat rides.",
            rushTimes = "Kartik Purnima / Dev Deepawali (right after Diwali in Nov), Shravan (Jul–Aug), and Mahashivratri see massive crowds.",
            avoidOrUnsafe = "Avoid May–Jun heatwaves (43°C+) and Jul–Sep peak monsoon when Ganga river levels rise and submerge lower ghats.",
            localTip = "Book ghat-side stays well ahead around Diwali/Kartik, or pick late Jan–Feb for calm sunrise boat rides.",
            tones = tones("IICCXXCCICCI")
        ),
        TimingProfile(
            keywords = listOf("agra", "taj mahal", "fatehpur"),
            bestTime = "Nov to Feb (morning mist clears by 9 AM) & late Sep–Oct — comfortable walking weather.",
            rushTimes = "Diwali holidays, Christmas–New Year (late Dec), and Friday-closed / weekend mornings.",
            avoidOrUnsafe = "May–Jun afternoons (44°C+ on hot marble) and Jul–Aug sticky monsoon; Taj Mahal is closed every Friday.",
            localTip = "Enter at sunrise (6 AM) on Tue–Thu for half the crowd and cooler marble floors.",
            tones = tones("IICCXXXIICCI")
        ),
        TimingProfile(
            keywords = listOf("jaipur", "udaipur", "jodhpur", "jaisalmer", "bundi", "pushkar", "rajasthan"),
            bestTime = "Nov to Feb — crisp 12°C–26°C days ideal for forts, lakes and desert walks.",
            rushTimes = "Diwali week, Pushkar Fair (Nov), and Dec 20–Jan 5 New Year rush spike hotel prices & fort queues.",
            avoidOrUnsafe = "Apr to Jun afternoon heatwaves (43°C–47°C) are unsafe for midday fort hikes and desert safaris.",
            localTip = "Early Nov (non-Diwali) and Feb give cool weather without peak New Year crowds.",
            tones = tones("IICXXXCCICCI")
        ),
        TimingProfile(
            keywords = listOf("amritsar", "golden temple", "harmandir"),
            bestTime = "Nov to Mar — cool mornings and peaceful sarovar walks.",
            rushTimes = "Baisakhi (mid-Apr), Diwali / Bandi Chhor Divas (Oct–Nov), and Gurpurab draw huge crowds.",
            avoidOrUnsafe = "May–Jun scorching 44°C+ plains heat and dense Dec–Jan night fog affecting early trains/flights.",
            localTip = "Visit the Golden Temple before sunrise (4:30–6:30 AM) or late night for the calmest experience.",
            tones = tones("IIICXXCIICCI")
        ),
        TimingProfile(
            keywords = listOf("rishikesh", "haridwar"),
            bestTime = "Oct to Nov & Feb to Apr — ideal river breezes, café weather and open rafting.",
            rushTimes = "Kanwar Yatra (Jul–Aug), Holi & Diwali long weekends, and May–Jun weekend traffic jams.",
            avoidOrUnsafe = "Jul to mid-Sep monsoon: Ganga swells, river rafting closes, and hill approach roads face landslide risk.",
            localTip = "Mid-week stays in Tapovan during Oct or Mar offer great weather with minimal highway rush.",
            tones = tones("IIICICXXICCI")
        ),
        TimingProfile(
            keywords = listOf("leh", "ladakh", "spiti", "kaza", "gurez"),
            bestTime = "Jun to mid-Sep — high mountain passes are open, skies are clear blue and lakes are accessible.",
            rushTimes = "Mid-Jun to Jul bike/road-trip peak around Manali-Leh & Pangong.",
            avoidOrUnsafe = "Nov to Apr: heavy snow blocks passes (Rohtang/Baralacha/Zoji La), sub-zero nights (-15°C) and medical/road risks; Jul–Aug lower approach roads can see landslides.",
            localTip = "Acclimatize for 48 hours on arrival and keep 1–2 buffer days for high-pass weather delays.",
            tones = tones("XXXXXICCIXXX")
        ),
        TimingProfile(
            keywords = listOf("manali", "shimla", "chopta", "tirthan", "banjar", "mussoorie", "nainital", "darjeeling", "gangtok", "kasol"),
            bestTime = "Mar to May & late Sep to Nov — clear Himalayan views and safe mountain roads.",
            rushTimes = "May–Jun school summer holidays and Dec 24–Jan 2 snow rush cause long hill traffic jams.",
            avoidOrUnsafe = "Jul to Aug peak monsoon: frequent landslides, flash floods and road closures across mountain highways; Jan–Feb heavy snow/black ice on higher trails.",
            localTip = "Travel in late Sep–Oct or Mar–Apr for crystal-clear peaks without summer/New Year gridlock.",
            tones = tones("XCICCCXXICCI")
        ),
        TimingProfile(
            keywords = listOf("ziro", "majuli", "mawlynnong", "dzukou", "dzükou", "shillong", "kohima", "jorhat", "cherrapunji", "northeast"),
            bestTime = "Oct to Apr (and Jun–Jul only for Dzukou Valley lilies with rain gear) — pleasant skies and dry trails.",
            rushTimes = "Ziro Music Festival (late Sep) & Hornbill Festival (Dec) fill homestays fast.",
            avoidOrUnsafe = "May to early Sep heavy monsoon: swollen Brahmaputra river (Majuli ferry disruptions), leeches and slippery valley treks.",
            localTip = "Check Inner Line Permits (ILP) for Arunachal/Nagaland/Mizoram ahead of travel.",
            tones = tones("IIIICXXXICCI")
        ),
        TimingProfile(
            keywords = listOf("goa", "gokarna", "varkala", "pondicherry", "dhanushkodi", "rameswaram", "neil", "shaheed", "andaman", "port blair"),
            bestTime = "Nov to Feb — calm seas, breezy evenings and all beach trails/ferries open.",
            rushTimes = "Dec 20 to Jan 5 (Christmas–New Year) and Diwali long weekends bring steep prices & beach crowds.",
            avoidOrUnsafe = "Jun to Sep southwest monsoon: rough rip currents (red flags, no swimming), closed shacks and Andaman ferry cancellations.",
            localTip = "Nov and Feb offer the best balance of sunny beach days and peaceful rates.",
            tones = tones("IIICXXCXXICI")
        ),
        TimingProfile(
            keywords = listOf("munnar", "coorg", "ooty", "wayanad", "kodaikanal"),
            bestTime = "Oct to Mar & Apr–May mornings — lush tea gardens and crisp mist.",
            rushTimes = "Apr–May summer holidays & Diwali/Christmas weekends.",
            avoidOrUnsafe = "Jun to Aug heavy Western Ghats monsoon: dense fog, slippery ghat roads and landslide alerts.",
            localTip = "September–October right after rains gives the greenest tea estates with fewer crowds.",
            tones = tones("IIICCCXXICCI")
        ),
        TimingProfile(
            keywords = listOf("hampi", "orchha", "gandikota", "chettinad", "karaikudi", "khajuraho"),
            bestTime = "Oct to Feb — cool mornings for ruins, gorges and heritage walks.",
            rushTimes = "Diwali, Hampi Utsav (Jan/Feb) and winter long weekends.",
            avoidOrUnsafe = "Apr to Jun extreme heat (42°C+) on exposed granite boulders and canyon rims.",
            localTip = "Start canyon/ruin walks before 7 AM and carry 2L+ water.",
            tones = tones("IIICXXXIICCI")
        ),
        TimingProfile(
            keywords = listOf("paris", "rome", "sintra", "london", "prague", "amsterdam", "giethoorn", "hallstatt"),
            bestTime = "Apr to Jun & Sep to Oct — mild daylight, blooming parks and manageable queues.",
            rushTimes = "Jul–Aug European summer peak & Dec Christmas market weekends.",
            avoidOrUnsafe = "Jul–Aug extreme heatwaves in Southern Europe (Rome) and Dec–Feb icy Alpine roads/early sunset (Hallstatt).",
            localTip = "May and late September give golden weather with shorter museum lines.",
            tones = tones("CCIIICCCIIIC")
        ),
        TimingProfile(
            keywords = listOf("tokyo", "kyoto", "osaka", "japan"),
            bestTime = "Late Mar–Apr (cherry blossoms) & Oct–Nov (autumn foliage) — crisp air and clear skies.",
            rushTimes = "Sakura peak (late Mar–early Apr) & Golden Week (late Apr–early May).",
            avoidOrUnsafe = "Aug to Sep typhoon alerts and humid Jul–Aug summer heat.",
            localTip = "Mid-Nov and early Apr weekdays offer iconic colors; book trains early during Golden Week.",
            tones = tones("IICCICXXICCI")
        ),
        TimingProfile(
            keywords = listOf("bali", "ubud", "denpasar"),
            bestTime = "May to Sep (dry season) — sunny beaches, clear volcano hikes and calm surf.",
            rushTimes = "Jul–Aug & Dec 20–Jan 5 holiday surge.",
            avoidOrUnsafe = "Dec to Mar wet monsoon brings heavy downpours, choppy seas and slippery cliff trails.",
            localTip = "May–Jun and Sep are sunny and far calmer than July–August.",
            tones = tones("XXCCIIIIICCX")
        ),
        TimingProfile(
            keywords = listOf("dubai", "abu dhabi", "cairo", "chefchaouen"),
            bestTime = "Nov to Mar — pleasant 20°C–28°C days ideal for outdoor markets and desert walks.",
            rushTimes = "Dec–Jan winter holiday & shopping festival season.",
            avoidOrUnsafe = "Jun to Sep extreme heatwaves (42°C–48°C) unsafe for daytime outdoor sightseeing.",
            localTip = "February–March has warm beach weather without peak December hotel rates.",
            tones = tones("IIICCXXXXICC")
        )
    )

    fun advise(
        placeName: String,
        regionOrCountry: String = "",
        latitude: Double? = null,
        weather: WeatherSnapshot? = null
    ): TravelTimingAdvice {
        val combined = "$placeName $regionOrCountry".lowercase(Locale.US)
        val matched = profiles.firstOrNull { p -> p.keywords.any { combined.contains(it) } }

        val cal = Calendar.getInstance()
        val currentMonthIdx = cal.get(Calendar.MONTH).coerceIn(0, 11)
        val currentMonthName = monthNames[currentMonthIdx]

        val baseTones: List<AdviceTone>
        val bestTime: String
        val rushTimes: String
        val avoidOrUnsafe: String
        val localTip: String

        if (matched != null) {
            baseTones = matched.tones
            bestTime = matched.bestTime
            rushTimes = matched.rushTimes
            avoidOrUnsafe = matched.avoidOrUnsafe
            localTip = matched.localTip
        } else {
            val inferred = inferFromGeography(placeName, regionOrCountry, latitude)
            baseTones = inferred.tones
            bestTime = inferred.bestTime
            rushTimes = inferred.rushTimes
            avoidOrUnsafe = inferred.avoidOrUnsafe
            localTip = inferred.localTip
        }

        val monthCalendar = monthNames.mapIndexed { idx, name -> MonthStatus(name, baseTones[idx]) }
        val monthTone = baseTones[currentMonthIdx]
        val (nowTitle, nowDetail, nowTone) = evaluateRightNow(currentMonthName, monthTone, weather)

        return TravelTimingAdvice(
            placeLabel = placeName,
            bestTime = bestTime,
            rushTimes = rushTimes,
            avoidOrUnsafe = avoidOrUnsafe,
            rightNowTitle = nowTitle,
            rightNowDetail = nowDetail,
            rightNowTone = nowTone,
            localTip = localTip,
            monthCalendar = monthCalendar
        )
    }

    fun adviseForDates(destination: String, start: Calendar, end: Calendar): TripDateCheck {
        val clean = destination.trim().ifBlank { "this destination" }
        val advice = advise(clean)
        val startMonth = start.get(Calendar.MONTH).coerceIn(0, 11)
        val endMonth = end.get(Calendar.MONTH).coerceIn(0, 11)
        val startStatus = advice.monthCalendar[startMonth]
        val endStatus = advice.monthCalendar[endMonth]
        val worstTone = listOf(startStatus.tone, endStatus.tone).maxByOrNull {
            when (it) {
                AdviceTone.IDEAL -> 0
                AdviceTone.CROWDED -> 1
                AdviceTone.CAUTION -> 2
            }
        } ?: AdviceTone.IDEAL

        val monthSpan = if (startMonth == endMonth) startStatus.month else "${startStatus.month}–${endStatus.month}"
        return when (worstTone) {
            AdviceTone.IDEAL -> TripDateCheck(
                title = "✅ Great dates for $clean ($monthSpan)",
                message = "Your selected dates fall in a comfortable window. ${advice.bestTime}",
                tone = AdviceTone.IDEAL
            )
            AdviceTone.CROWDED -> TripDateCheck(
                title = "⚠ Peak / Rush window in $clean ($monthSpan)",
                message = "${advice.rushTimes} Tip: ${advice.localTip}",
                tone = AdviceTone.CROWDED
            )
            AdviceTone.CAUTION -> TripDateCheck(
                title = "🚫 Caution advised for $clean ($monthSpan)",
                message = "${advice.avoidOrUnsafe} Better window: ${advice.bestTime}",
                tone = AdviceTone.CAUTION
            )
        }
    }

    private fun evaluateRightNow(
        monthName: String,
        monthTone: AdviceTone,
        weather: WeatherSnapshot?
    ): Triple<String, String, AdviceTone> {
        if (weather != null) {
            val desc = weather.description.lowercase(Locale.US)
            val temp = weather.temperature
            if (desc.contains("thunderstorm") || desc.contains("snow") || temp >= 40.0 || temp <= 0.0 || weather.wind >= 40.0) {
                return Triple(
                    "🚫 Caution right now ($monthName · ${temp.toInt()}°C)",
                    "Live conditions show ${weather.description} (${temp.toInt()}°C, wind ${weather.wind.toInt()} km/h). Plan carefully or avoid exposed travel.",
                    AdviceTone.CAUTION
                )
            }
            if (desc.contains("rain") || desc.contains("fog") || temp >= 35.0) {
                val tone = if (monthTone == AdviceTone.CAUTION) AdviceTone.CAUTION else AdviceTone.CROWDED
                return Triple(
                    "⚠ Mixed conditions right now ($monthName · ${temp.toInt()}°C)",
                    "Currently ${weather.description} (${temp.toInt()}°C). Check local alerts and schedule outdoor sights early.",
                    tone
                )
            }
        }
        return when (monthTone) {
            AdviceTone.IDEAL -> Triple(
                "✅ Good time to go ($monthName)",
                if (weather != null) "Current weather is ${weather.temperature.toInt()}°C (${weather.description}) in a pleasant travel month."
                else "$monthName falls in a generally comfortable, low-stress travel season here.",
                AdviceTone.IDEAL
            )
            AdviceTone.CROWDED -> Triple(
                "⚠ High rush / festival season ($monthName)",
                "Expect heavier tourist or festival crowds around $monthName — book stays early or go mid-week.",
                AdviceTone.CROWDED
            )
            AdviceTone.CAUTION -> Triple(
                "🚫 Off-season / caution ($monthName)",
                "$monthName often brings weather extremes or closures here. Check the avoid window below before booking.",
                AdviceTone.CAUTION
            )
        }
    }

    private fun inferFromGeography(name: String, regionOrCountry: String, latitude: Double?): TimingProfile {
        val text = "$name $regionOrCountry".lowercase(Locale.US)
        val isIndia = text.contains("india") || listOf(
            "pradesh", "rajasthan", "kerala", "karnataka", "tamil nadu", "maharashtra",
            "gujarat", "assam", "meghalaya", "uttarakhand", "himachal", "bengal", "odisha", "bihar"
        ).any { text.contains(it) }

        if (isIndia) {
            return TimingProfile(
                keywords = emptyList(),
                bestTime = "Oct to Mar — pleasant winter/post-monsoon weather for sightseeing.",
                rushTimes = "Diwali / Kartik week (Oct–Nov), Christmas–New Year (late Dec), and major festival weekends.",
                avoidOrUnsafe = "May–Jun intense summer heat (40°C+) in plains, or Jul–Aug heavy monsoon waterlogging/hillslides.",
                localTip = "Weekday mornings outside major festival holidays give the smoothest experience.",
                tones = tones("IICCXXCCICCI")
            )
        }

        if (latitude != null && latitude < -15.0) {
            // Southern Hemisphere (seasons reversed)
            return TimingProfile(
                keywords = emptyList(),
                bestTime = "Sep to Nov & Mar to May (spring & autumn) — comfortable temperatures and steady skies.",
                rushTimes = "Dec–Feb southern summer holidays and Easter break.",
                avoidOrUnsafe = "Jun–Aug peak winter cold/storms in southern latitudes and peak heat in inland areas (Jan–Feb).",
                localTip = "Shoulder months (Oct–Nov & Mar–Apr) offer great daylight with fewer crowds.",
                tones = tones("CCIIIXXXIIIC")
            )
        }

        if (latitude != null && kotlin.math.abs(latitude) >= 35.0) {
            // Temperate Northern Hemisphere
            return TimingProfile(
                keywords = emptyList(),
                bestTime = "Apr to Jun & Sep to Oct — mild temperatures, long daylight and lighter crowds.",
                rushTimes = "Jul–Aug summer vacation peak and late Dec holiday season.",
                avoidOrUnsafe = "Jan–Feb freezing winter weather / short days and Jul–Aug midday heatwaves.",
                localTip = "Visit in May or September to avoid peak summer queues.",
                tones = tones("XXIIICCCIIXC")
            )
        }

        // Tropical / Equatorial default
        return TimingProfile(
            keywords = emptyList(),
            bestTime = "Nov to Mar — drier skies, gentle breezes and comfortable outdoor sightseeing.",
            rushTimes = "Dec–Jan holiday season and local festival long weekends.",
            avoidOrUnsafe = "Peak wet monsoon / cyclone months (typically Jun–Sep) when heavy rains disrupt local transit.",
            localTip = "Check the 7-day forecast before locking outdoor excursions.",
            tones = tones("IIICCXXXXICC")
        )
    }

    fun buildTimingCard(context: Context, advice: TravelTimingAdvice): LinearLayout {
        fun dp(v: Int) = (v * context.resources.displayMetrics.density).toInt()
        fun shape(color: Int, r: Int = 14) = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(r).toFloat()
        }

        val ink = 0xFF172B4D.toInt()
        val muted = 0xFF5E6C84.toInt()
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(Color.WHITE, 18)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        val header = TextView(context).apply {
            text = "🗓 Best time, rush & safety guide"
            textSize = 17f
            setTextColor(ink)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, dp(6))
        }
        card.addView(header)

        // Right-now live banner
        val (bannerBg, bannerFg) = toneColors(advice.rightNowTone)
        val nowBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(bannerBg, 12)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        nowBox.addView(TextView(context).apply {
            text = advice.rightNowTitle
            textSize = 13.5f
            setTextColor(bannerFg)
            setTypeface(typeface, Typeface.BOLD)
        })
        nowBox.addView(TextView(context).apply {
            text = advice.rightNowDetail
            textSize = 12f
            setTextColor(ink)
            setPadding(0, dp(3), 0, 0)
        })
        card.addView(nowBox, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        // 12-month visual strip (2 rows of 6 months for clean fit)
        val stripLabel = TextView(context).apply {
            text = "Month-by-month outlook"
            textSize = 12f
            setTextColor(muted)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, dp(6))
        }
        card.addView(stripLabel)

        listOf(advice.monthCalendar.take(6), advice.monthCalendar.drop(6)).forEach { half ->
            val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            half.forEach { m ->
                val (mBg, mFg) = toneColors(m.tone)
                val pill = TextView(context).apply {
                    text = m.month
                    gravity = Gravity.CENTER
                    textSize = 11.5f
                    setTextColor(mFg)
                    setTypeface(typeface, Typeface.BOLD)
                    background = shape(mBg, 9)
                    setPadding(0, dp(6), 0, dp(6))
                }
                row.addView(pill, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                })
            }
            card.addView(row, LinearLayout.LayoutParams(-1, -2))
        }

        val legend = TextView(context).apply {
            text = "● Green: Perfect   ● Amber: Rush / Festival   ● Red: Avoid / Unsafe"
            textSize = 10.5f
            setTextColor(muted)
            setPadding(0, dp(5), 0, dp(10))
        }
        card.addView(legend)

        fun addAdviceRow(badgeText: String, bodyText: String, tone: AdviceTone) {
            val (bgC, fgC) = toneColors(tone)
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = shape(0xFFF7F9FC.toInt(), 12)
                setPadding(dp(12), dp(9), dp(12), dp(9))
            }
            val pill = TextView(context).apply {
                text = badgeText
                textSize = 11f
                setTextColor(fgC)
                setTypeface(typeface, Typeface.BOLD)
                background = shape(bgC, 8)
                setPadding(dp(8), dp(3), dp(8), dp(3))
            }
            val body = TextView(context).apply {
                text = bodyText
                textSize = 12.5f
                setTextColor(ink)
                setPadding(0, dp(5), 0, 0)
            }
            row.addView(pill, LinearLayout.LayoutParams(-2, -2))
            row.addView(body)
            card.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }

        addAdviceRow("✅ PERFECT TIME TO VISIT", advice.bestTime, AdviceTone.IDEAL)
        addAdviceRow("⚠ HEAVY RUSH / FESTIVAL CROWDS", advice.rushTimes, AdviceTone.CROWDED)
        addAdviceRow("🚫 NOT RECOMMENDED / UNSAFE", advice.avoidOrUnsafe, AdviceTone.CAUTION)

        val tipView = TextView(context).apply {
            text = "💡 Local tip: ${advice.localTip}"
            textSize = 12f
            setTextColor(0xFF0052B4.toInt())
            background = shape(0xFFEAF3FF.toInt(), 10)
            setPadding(dp(11), dp(8), dp(11), dp(8))
        }
        card.addView(tipView, LinearLayout.LayoutParams(-1, -2))

        return card
    }

    fun toneColors(tone: AdviceTone): Pair<Int, Int> = when (tone) {
        AdviceTone.IDEAL -> 0xFFE6F7EE.toInt() to 0xFF0B7A43.toInt()
        AdviceTone.CROWDED -> 0xFFFFF4E0.toInt() to 0xFFB25E00.toInt()
        AdviceTone.CAUTION -> 0xFFFDECEC.toInt() to 0xFFC62828.toInt()
    }
}
