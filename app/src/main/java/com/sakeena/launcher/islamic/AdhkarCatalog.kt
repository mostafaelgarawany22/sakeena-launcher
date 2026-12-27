package com.sakeena.launcher.islamic

enum class DhikrCategory {
    PRODUCTIVITY,
    MORNING,
    EVENING,
    SAKINAH_VERSES
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val arabicText: String,
    val source: String,
    val isQuran: Boolean = false,
    val repeatCount: Int = 1
)

object AdhkarCatalog {

    val items: List<DhikrItem> = listOf(
        // Productivity, Knowledge & Focus Duas
        DhikrItem(
            id = "p1",
            category = DhikrCategory.PRODUCTIVITY,
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            source = "سنن ابن ماجه"
        ),
        DhikrItem(
            id = "p2",
            category = DhikrCategory.PRODUCTIVITY,
            arabicText = "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي",
            source = "سورة طه • ٢٥-٢٦",
            isQuran = true
        ),
        DhikrItem(
            id = "p3",
            category = DhikrCategory.PRODUCTIVITY,
            arabicText = "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
            source = "صحيح ابن حبان"
        ),
        DhikrItem(
            id = "p4",
            category = DhikrCategory.PRODUCTIVITY,
            arabicText = "وَقُل رَّبِّ زِدْنِي عِلْمًا",
            source = "سورة طه • ١١٤",
            isQuran = true
        ),
        DhikrItem(
            id = "p5",
            category = DhikrCategory.PRODUCTIVITY,
            arabicText = "اللَّهُمَّ انْفَعْنِي بِمَا عَلَّمْتَنِي، وَعَلِّمْنِي مَا يَنْفَعُنِي، وَزِدْنِي عِلْمًا",
            source = "سنن الترمذي"
        ),
        DhikrItem(
            id = "p6",
            category = DhikrCategory.PRODUCTIVITY,
            arabicText = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
            source = "المستدرك على الصحيحين"
        ),

        // Morning Adhkar
        DhikrItem(
            id = "m1",
            category = DhikrCategory.MORNING,
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            source = "صحيح مسلم"
        ),
        DhikrItem(
            id = "m2",
            category = DhikrCategory.MORNING,
            arabicText = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            source = "سنن الترمذي"
        ),
        DhikrItem(
            id = "m3",
            category = DhikrCategory.MORNING,
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            source = "سنن أبي داود",
            repeatCount = 3
        ),
        DhikrItem(
            id = "m4",
            category = DhikrCategory.MORNING,
            arabicText = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا",
            source = "سنن أبي داود",
            repeatCount = 3
        ),

        // Evening Adhkar
        DhikrItem(
            id = "e1",
            category = DhikrCategory.EVENING,
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            source = "صحيح مسلم"
        ),
        DhikrItem(
            id = "e2",
            category = DhikrCategory.EVENING,
            arabicText = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ",
            source = "سنن الترمذي"
        ),
        DhikrItem(
            id = "e3",
            category = DhikrCategory.EVENING,
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            source = "صحيح مسلم",
            repeatCount = 3
        ),
        DhikrItem(
            id = "e4",
            category = DhikrCategory.EVENING,
            arabicText = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            source = "سنن أبي داود",
            repeatCount = 7
        ),

        // Verses of Tranquility (آيات السكينة)
        DhikrItem(
            id = "q1",
            category = DhikrCategory.SAKINAH_VERSES,
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            source = "سورة الرعد • ٢٨",
            isQuran = true
        ),
        DhikrItem(
            id = "q2",
            category = DhikrCategory.SAKINAH_VERSES,
            arabicText = "هُوَ الَّذِي أَنزَلَ السَّكِينَةَ فِي قُلُوبِ الْمُؤْمِنِينَ",
            source = "سورة الفتح • ٤",
            isQuran = true
        ),
        DhikrItem(
            id = "q3",
            category = DhikrCategory.SAKINAH_VERSES,
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            source = "سورة الشرح • ٥-٦",
            isQuran = true
        ),
        DhikrItem(
            id = "q4",
            category = DhikrCategory.SAKINAH_VERSES,
            arabicText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
            source = "سورة الطلاق • ٣",
            isQuran = true
        ),
        DhikrItem(
            id = "q5",
            category = DhikrCategory.SAKINAH_VERSES,
            arabicText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            source = "سورة البقرة • ٢٨٦",
            isQuran = true
        )
    )

    val quickTasbihPhrases = listOf(
        "سُبْحَانَ اللَّهِ",
        "الْحَمْدُ لِلَّهِ",
        "اللَّهُ أَكْبَرُ",
        "لَا إِلَهَ إِلَّا اللَّهُ",
        "أَسْتَغْفِرُ اللَّهَ",
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ"
    )

    fun byCategory(category: DhikrCategory): List<DhikrItem> = items.filter { it.category == category }
}
