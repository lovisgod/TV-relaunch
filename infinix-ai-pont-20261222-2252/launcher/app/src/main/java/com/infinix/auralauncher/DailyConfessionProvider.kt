package com.infinix.auralauncher

import java.util.Calendar

/**
 * Deterministic daily affirmation/confession generator focused on
 * long life & vitality, wisdom & wealth, and becoming a better human.
 * 100% offline, zero network overhead, automatically rotates every calendar day.
 */
object DailyConfessionProvider {

    private val confessions = listOf(
        "I am blessed with long life, radiant health, abundant wealth, and a heart that lifts everyone around me.",
        "Every day adds strength to my body, wisdom to my finances, and grace to my character.",
        "I live long in peace and vitality; wealth flows to me through excellence, and my kindness leaves lasting light.",
        "My mind is sharp, my body is renewed, my hands create lasting prosperity, and my words bring healing.",
        "I walk in longevity, quiet confidence, growing abundance, and deep compassion for others.",
        "Health anchors my years, discipline multiplies my wealth, and humility makes me a better human every day.",
        "I attract meaningful opportunities, steward my wealth wisely, and treat every person with dignity and warmth.",
        "My years are long and fruitful; my work creates real value, and my presence brings calm and encouragement.",
        "I choose vitality over stress, generosity over greed, and patience over anger today.",
        "Long life, sound health, financial freedom, and a noble spirit are my daily portion.",
        "I grow wealthier in mind, resources, and relationships while staying grounded, honest, and kind.",
        "My body thrives with energy, my decisions build generational wealth, and my empathy deepens every day.",
        "I am grateful for breath, clarity, prosperity, and the chance to make someone else's day lighter.",
        "Goodness, longevity, and abundance follow me because I act with integrity even when no one is watching.",
        "I honor my health, master my craft, multiply my wealth ethically, and lead with love and courage.",
        "Every sunrise brings fresh strength to my years, clarity to my goals, and warmth to my soul.",
        "I am healthy, focused, financially expanding, and committed to leaving every room better than I found it.",
        "Peace guards my heart, wisdom guides my wealth, and longevity crowns my days with joy.",
        "I speak life over my health, attract enduring prosperity, and practice patience, listening, and gratitude.",
        "My life is long, my resources overflow for good, and my character grows stronger and gentler each day.",
        "I build lasting wealth with calm focus, protect my health with wise habits, and serve humanity with joy.",
        "I am resilient in body, abundant in provision, and intentional about becoming a wiser, kinder human.",
        "Vitality flows through me, smart opportunities find me, and my actions reflect integrity and generosity.",
        "I enjoy long, vibrant years surrounded by peace, financial security, and people who feel valued by me.",
        "Today I invest in my longevity, grow my prosperity with purpose, and choose understanding over judgment.",
        "My health is strong, my wealth is steady and growing, and my compassion turns ordinary moments into grace.",
        "I welcome long life, sharp wisdom, ethical abundance, and the discipline to keep improving myself.",
        "Every step I take builds a healthier body, a richer future, and a more generous, trustworthy heart.",
        "I live with gratitude, thrive in good health, prosper in every worthy endeavor, and uplift my community.",
        "My days are numbered in peace and longevity; my work bears abundant fruit, and my spirit stays humble and kind."
    )

    fun getTodayConfession(offsetDays: Int = 0): String {
        val cal = Calendar.getInstance()
        val seed = cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR) + offsetDays
        val idx = ((seed % confessions.size) + confessions.size) % confessions.size
        return confessions[idx]
    }
}
