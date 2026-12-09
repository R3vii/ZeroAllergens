package com.example.zeroallergens

object AllergenChecker {

    /**
     * Czerwona lista (pewny gluten / zboża glutenowe).
     */
    val RED_KEYWORDS: List<String> = listOf(
        // Podstawowe zboża glutenowe i ich odmiany
        "pszenica", "żyto", "jęczmień", "owies", "orkisz", "gluten", "słód",
        "pszenżyto", "kamut", "samopsza", "płaskurka", "durum", "semolina",
        "pszenna", "pszenny", "pszenne", "żytnia", "żytni", "żytnie",
        "jęczmienna", "jęczmienny", "jęczmienne", "orkiszowa", "orkiszowy", "orkiszowe",
        // Przetwory zbożowe / mączne
        "mąka pszenna", "mąka żytnia", "mąka jęczmienna", "kasza manna", "kuskus",
        "bulgur", "kasza jęczmienna", "pęczak", "mazurska", "perłowa",
        "płatki pszenne", "płatki jęczmienne", "płatki żytnie", "płatki owsiane",
        "müsli", "kasza owsiana", "kaszka błyskawiczna zbożowa", "kaszka mleczno-zbożowa",
        "makaron pszenny", "makaron żytni", "pierogi", "pyzy", "kopytka", "naleśniki",
        "pieczywo", "chleb", "bułka", "bagietka", "maca", "pumpernikiel",
        "pieczywo chrupkie", "precel", "herbatnik", "ciastko", "wafel", "biszkopt",
        "pierniczek", "sucharek", "paluszek", "pizza", "bułka tarta",
        // Dodatki i składniki
        "skrobia pszenna", "białko pszenne", "błonnik pszenny", "otręby pszenne",
        "słód jęczmienny", "ekstrakt słodowy", "ocet słodowy",
        "sos sojowy", "zakwas z mąki zawierającej gluten", "prażona cebulka",
        "panierka", "potrawy panierowane", "seitan",
        // Inne (PL)
        "komunikanty z mąki pszennej", "opłatki świąteczne", "zwykły proszek do pieczenia",
        "kawa zbożowa", "kakao owsiane", "napoje słodzone słodem jęczmiennym", "piwo",
        // EN gluten keywords
        "wheat", "rye", "barley", "oats", "oat", "spelt", "malt", "triticale",
        "wheat flour", "rye flour", "barley flour", "barley malt", "malt extract",
        "malt vinegar", "wheat starch", "wheat protein", "breadcrumbs", "couscous",
        "oatmeal", "rolled oats", "wheat bran"
    )

    /**
     * Pomarańczowa lista (ostrzeżenia o śladowych ilościach i potencjalnym zanieczyszczeniu).
     */
    val ORANGE_KEYWORDS: List<String> = listOf(
        // Pełne frazy ostrzegawcze (MayContain) - najwyższy priorytet
        "może zawierać zboża zawierające gluten",
        "może zawierać śladowe ilości glutenu",
        "może zawierać śladowe ilości pszenicy",
        "może zawierać śladowe ilości żyta",
        "może zawierać śladowe ilości jęczmienia",
        "may contain cereals containing gluten",
        "may contain traces of gluten",
        "may contain traces of wheat",
        "może zawierać gluten",
        "może zawierać pszenicę",
        "może zawierać żyto",
        "może zawierać jęczmień",
        "może zawierać owies",
        "may contain gluten",
        "may contain wheat",
        "may contain barley",
        "may contain rye",
        "may contain oats",
        // Skrobie i syropy (tylko z wyraźnym oznaczeniem pszenicy)
        "skrobia modyfikowana (z pszenicy)", "syrop glukozowo-fruktozowy (z pszenicy)",
        "maltodekstryna (z pszenicy)",
        // Słodkie i przekąski
        "aromat słodowy", "guma do żucia", "żelki", "galaretka", "cukierek nadziewany",
        "baton", "kisiel", "budyń", "puding", "lody", "czekolada", "czekoladka",
        "chipsy", "cukier wanilinowy",
        // Przyprawy i sosy
        "przyprawa", "vegeta", "curry", "musztarda", "keczup", "sos", "zupa w proszku",
        "dip", "dressing", "kostka bulionowa", "posypka", "dekoracja do ciast",
        // Produkty białkowe i przetworzone
        "białko roślinne", "błonnik roślinny", "wędlina", "szynka", "konserwa rybna",
        "konserwa mięsna", "kaszanka", "pasztetowa", "pasztet", "parówka", "kotlecik mielony",
        "pulpet", "hamburger", "kotlecik sojowy", "pasztet sojowy",
        // Ostrzeżenia i inne
        "preparat do odchudzania", "lek", "suplement diety",
        "preparat wielowitaminowy", "aromat",
        "majonez", "gotowy sos", "sałatka z majonezem", "chrzan", "fasola w puszce",
        "placek ziemniaczany", "owoce suszone", "wsad owocowy",
        // Napoje
        "kawa rozpuszczalna", "napój kawowy", "czekolada do picia", "alkohol z dodatkiem smakowym",
        // Mleczne
        "napój mleczny z dodatkiem słodu jęczmiennego",
        // Drożdże
        "drożdże piwne", "drożdże spożywcze"
    ).sortedByDescending { it.length }

    val GLUTEN_KEYWORDS: List<String> get() = RED_KEYWORDS

    val GLUTEN_EXPLANATIONS: Map<String, String> = mapOf(
        "pszenica"  to "Pszenica jest zbożem glutenowym. Osoby z celiakią i nietolerancją glutenu powinny jej unikać.",
        "pszenna"   to "Wskazuje na pochodzenie z pszenicy — zboża glutenowego.",
        "pszenny"   to "Wskazuje na pochodzenie z pszenicy — zboża glutenowego.",
        "pszenne"   to "Wskazuje na pochodzenie z pszenicy — zboża glutenowego.",
        "żytnia"    to "Wskazuje na pochodzenie z żyta — zboża zawierającego gluten.",
        "żytni"     to "Wskazuje na pochodzenie z żyta — zboża zawierającego gluten.",
        "żytnie"    to "Wskazuje na pochodzenie z żyta — zboża zawierającego gluten.",
        "jęczmienna" to "Wskazuje na pochodzenie z jęczmienia — zboża zawierającego gluten.",
        "jęczmienny" to "Wskazuje na pochodzenie z jęczmienia — zboża zawierającego gluten.",
        "jęczmienne" to "Wskazuje na pochodzenie z jęczmienia — zboża zawierającego gluten.",
        "żyto"      to "Żyto zawiera gluten. Produkty żytnie mogą powodować reakcje u osób z celiakią.",
        "jęczmień"  to "Jęczmień jest zbożem glutenowym. Osoby z celiakią i nietolerancją powinny go unikać.",
        "owies"     to "Zwykły owies może zawierać gluten (zanieczyszczenie krzyżowe). Bezpieczne są tylko owsy certyfikowane jako bezglutenowe.",
        "orkisz"    to "Orkisz (spelta) to stara odmiana pszenicy — zawiera gluten i jest niebezpieczny dla osób z celiakią.",
        "gluten"    to "Produkt bezpośrednio zawiera gluten lub jego pochodne.",
        "słód"      to "Słód jest zazwyczaj produkowany z jęczmienia — zboża glutenowego.",
        "pszenżyto" to "Pszenżyto (triticale) to krzyżówka pszenicy i żyta — zawiera gluten.",
        "kamut"     to "Kamut (pszenica khorasan) to odmiana pszenicy — zawiera gluten.",
        "samopsza"  to "Samopsza (einkorn) to stara odmiana pszenicy — zawiera gluten.",
        "płaskurka" to "Płaskurka (emmer) to odmiana pszenicy — zawiera gluten.",
        "durum"     to "Durum to twarda odmiana pszenicy — zawiera gluten.",
        "semolina"  to "Semolina to mąka z pszenicy durum — zawiera gluten.",
        "kasza manna" to "Kasza manna jest wytwarzana z pszenicy — zawiera gluten.",
        "kuskus"    to "Kuskus jest wytwarzany z pszenicy — zawiera gluten.",
        "bulgur"    to "Bulgur powstaje z pszenicy — zawiera gluten.",
        "kasza jęczmienna" to "Kasza jęczmienna (pęczak, mazurska, perłowa) zawiera gluten.",
        "sos sojowy" to "Tradycyjny sos sojowy jest często warzony z pszenicą — zawiera gluten.",
        "ocet słodowy" to "Ocet słodowy jest wytwarzany ze słodu jęczmiennego — zawiera gluten.",
        "seitan"    to "Seitan to czysty gluten pszenny — najwyższe ryzyko dla osób z celiakią.",
        "kawa zbożowa" to "Kawa zbożowa zazwyczaj zawiera jęczmień lub żyto — zawiera gluten.",
        "piwo"      to "Piwo jest warzone z jęczmienia — zawiera gluten.",
        "wheat"     to "Wheat is a gluten-containing cereal.",
        "barley"    to "Barley is a gluten-containing cereal.",
        "rye"       to "Rye is a gluten-containing cereal.",
        "oats"      to "Regular oats may contain gluten due to cross-contamination unless certified gluten-free.",
        "spelt"     to "Spelt is an ancient wheat variety and contains gluten.",
        "malt"      to "Malt is usually derived from barley and contains gluten."
    )

    val UNCERTAIN_EXPLANATIONS: Map<String, String> = mapOf(
        "może zawierać zboża zawierające gluten" to "Informacja producenta o możliwym zanieczyszczeniu krzyżowym zbożami zawierającymi gluten.",
        "może zawierać śladowe ilości glutenu" to "Informacja producenta o możliwej obecności śladowych ilości glutenu.",
        "może zawierać gluten" to "Informacja producenta o możliwej obecności glutenu (zanieczyszczenie krzyżowe).",
        "skrobia modyfikowana (z pszenicy)" to "Skrobia modyfikowana ze wskazanym pochodzeniem pszenicznym zawiera gluten.",
        "syrop glukozowo-fruktozowy (z pszenicy)" to "Syrop z wyraźnym oznaczeniem pochodzenia pszenicznego.",
        "maltodekstryna (z pszenicy)" to "Maltodekstryna z wyraźnym oznaczeniem pochodzenia pszenicznego."
    )

    /**
     * Tworzy wyrażenie regularne dopasowujące słowo kluczowe jako pełne słowo.
     */
    fun createWordRegex(keyword: String): Regex {
        val trimmed = keyword.trim()
        val escapedParts = trimmed.split(Regex("\\s+")).map { Regex.escape(it) }
        val pattern = escapedParts.joinToString(separator = "\\s+")
        return "(?i)(?<=^|[^\\p{L}])$pattern(?=$|[^\\p{L}])".toRegex()
    }

    /**
     * Sprawdza, czy [text] zawiera [keyword] jako całe słowo.
     */
    fun containsWord(text: String, keyword: String): Boolean {
        return createWordRegex(keyword).containsMatchIn(text)
    }

    /**
     * Maskuje pełne frazy ostrzegawcze spacjami.
     */
    fun maskWarningPhrases(text: String): String {
        var result = text
        ORANGE_KEYWORDS.sortedByDescending { it.length }.forEach { keyword ->
            val regex = createWordRegex(keyword)
            result = regex.replace(result) { matchResult ->
                " ".repeat(matchResult.value.length)
            }
        }
        return result
    }

    fun findGlutenKeyword(ingredientName: String): String? {
        val cleaned = maskWarningPhrases(ingredientName)
        return RED_KEYWORDS.sortedByDescending { it.length }.firstOrNull { keyword ->
            containsWord(cleaned, keyword)
        }
    }

    fun findUncertainKeyword(ingredientName: String): String? =
        ORANGE_KEYWORDS.sortedByDescending { it.length }.firstOrNull { keyword ->
            containsWord(ingredientName, keyword)
        }

    /**
     * Sprawdza dopasowanie słowa kluczowego z listy bezpośrednich alergenów dla wybranych preferencji.
     */
    fun findMatchingDirectAllergen(
        token: String,
        userPreferences: Set<AllergenType> = AllergenPreferences.selectedAllergens.value
    ): Pair<AllergenType, String>? {
        for (allergen in userPreferences) {
            val matchedKeyword = allergen.keywords.sortedByDescending { it.length }.firstOrNull { kw ->
                containsWord(token, kw)
            }
            if (matchedKeyword != null) {
                return Pair(allergen, matchedKeyword)
            }
        }
        return null
    }

    /**
     * Sprawdza dopasowanie ostrzeżeń o śladowych ilościach (MayContain) dla wybranych preferencji.
     */
    fun findMatchingMayContainAllergen(
        token: String,
        userPreferences: Set<AllergenType> = AllergenPreferences.selectedAllergens.value
    ): Pair<AllergenType, String>? {
        for (allergen in userPreferences) {
            val matchedWarning = allergen.mayContainKeywords.sortedByDescending { it.length }.firstOrNull { kw ->
                containsWord(token, kw)
            }
            if (matchedWarning != null) {
                return Pair(allergen, matchedWarning)
            }
        }
        return null
    }

    /**
     * Analizuje produkt pod kątem aktywnych preferencji alergenów użytkownika.
     * Wykrywa osobno składniki bezpośrednie oraz wzmianki o zanieczyszczeniu krzyżowym.
     */
    fun checkAllergens(
        product: Product,
        userPreferences: Set<AllergenType> = AllergenPreferences.selectedAllergens.value
    ): GlutenStatus {
        val activePreferences = if (userPreferences.isNotEmpty()) userPreferences else setOf(AllergenType.GLUTEN)

        // 1. Sprawdzenie flagi z Firebase dla glutenu, jeśli GLUTEN jest w preferencjach użytkownika
        if (activePreferences.contains(AllergenType.GLUTEN)) {
            product.containsGluten?.let { containsGluten ->
                if (containsGluten) {
                    return GlutenStatus.Dangerous(
                        foundGlutenSources = listOf("Wpis w bazie Firebase (zawiera gluten)"),
                        detectedAllergens = listOf(AllergenType.GLUTEN)
                    )
                }
            }
        }

        val ingredients = (product.ingredientsText ?: product.ingredients_text)?.takeIf { it.isNotBlank() }
        val allergensTags = product.allergensTags ?: product.allergens_tags ?: emptyList()

        if (ingredients == null && allergensTags.isEmpty()) {
            return GlutenStatus.Unknown
        }

        val detectedAllergens = mutableListOf<AllergenType>()
        val detectedSources = mutableListOf<String>()

        val mayContainAllergens = mutableListOf<AllergenType>()
        val mayContainSources = mutableListOf<String>()

        val textToAnalyze = ingredients ?: ""

        for (allergen in activePreferences) {
            // A. Tagi Open Food Facts (np. en:gluten, en:milk, en:nuts)
            val hasOffTag = allergensTags.any { tag ->
                allergen.openFoodFactsTags.any { offTag -> tag.equals(offTag, ignoreCase = true) }
            }
            if (hasOffTag) {
                if (!detectedAllergens.contains(allergen)) {
                    detectedAllergens.add(allergen)
                }
                detectedSources.add("Oznaczenie producenta: ${allergen.displayName}")
                continue
            }

            if (textToAnalyze.isBlank()) continue

            // B. Wzmianki o zanieczyszczeniu krzyżowym (MayContain)
            var cleanedForDirect = textToAnalyze
            var hasMayContain = false

            for (warningPhrase in allergen.mayContainKeywords) {
                val regex = createWordRegex(warningPhrase)
                val matches = regex.findAll(cleanedForDirect).toList()
                if (matches.isNotEmpty()) {
                    hasMayContain = true
                    if (!mayContainSources.contains(warningPhrase)) {
                        mayContainSources.add(warningPhrase)
                    }
                    // Maskujemy frazę ostrzegawczą spacjami
                    matches.forEach { matchResult ->
                        val range = matchResult.range
                        cleanedForDirect = cleanedForDirect.replaceRange(
                            range.first,
                            range.last + 1,
                            " ".repeat(range.last - range.first + 1)
                        )
                    }
                }
            }

            // C. Bezpośrednia obecność składnika
            val directMatches = allergen.keywords.sortedByDescending { it.length }.filter { kw ->
                containsWord(cleanedForDirect, kw)
            }

            if (directMatches.isNotEmpty()) {
                if (!detectedAllergens.contains(allergen)) {
                    detectedAllergens.add(allergen)
                }
                detectedSources.addAll(directMatches)
            } else if (hasMayContain) {
                if (!mayContainAllergens.contains(allergen)) {
                    mayContainAllergens.add(allergen)
                }
            }
        }

        return when {
            detectedAllergens.isNotEmpty() -> {
                GlutenStatus.Dangerous(
                    foundGlutenSources = detectedSources.distinct(),
                    detectedAllergens = detectedAllergens.distinct()
                )
            }
            mayContainAllergens.isNotEmpty() -> {
                GlutenStatus.MayContain(
                    uncertainIngredients = mayContainSources.distinct(),
                    mayContainAllergens = mayContainAllergens.distinct()
                )
            }
            else -> GlutenStatus.Safe
        }
    }

    /**
     * Zachowane dla pełnej kompatybilności wstecznej.
     * Analizuje produkt z uwzględnieniem bieżących preferencji użytkownika.
     */
    fun checkGluten(product: Product): GlutenStatus = checkAllergens(product)
}
