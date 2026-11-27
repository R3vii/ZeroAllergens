package com.example.zeroallergens

/**
 * Typy alergenów obsługiwane przez aplikację ZeroAllergens.
 * Każdy typ zawiera polską nazwę, emoji, przykładowy opis składników,
 * słowa kluczowe obecności bezpośredniej, słowa ostrzeżeń o zanieczyszczeniu krzyżowym
 * oraz tagi zgodne ze standardem Open Food Facts.
 */
enum class AllergenType(
    val displayName: String,
    val emoji: String,
    val exampleIngredients: String,
    val keywords: List<String>,
    val mayContainKeywords: List<String>,
    val openFoodFactsTags: List<String>
) {
    GLUTEN(
        displayName = "Gluten",
        emoji = "🌾",
        exampleIngredients = "pszenica, żyto, jęczmień, owies, orkisz, słód, gluten",
        keywords = listOf(
            // Podstawowe zboża glutenowe i ich odmiany
            "pszenica", "żyto", "jęczmień", "owies", "orkisz", "gluten", "słód",
            "pszenżyto", "kamut", "samopsza", "płaskurka", "durum", "semolina",
            "pszenna", "pszenny", "pszenne", "żytnia", "żytni", "żytnie",
            "jęczmienna", "jęczmienny", "jęczmienne", "orkiszowa", "orkiszowy", "orkiszowe",
            // Przetwory zbożowe / mączne
            "mąka pszenna", "mąka żytnia", "mąka jęczmienna", "kasza manna", "kuskus",
            "bulgur", "kasza jęczmienna", "pęczak", "mazurska", "perłowa",
            "płatki pszenne", "płatki jęczmienne", "płatki żytnie", "płatki owsiane",
            "müsli", "kasza owsiana", "makaron pszenny", "makaron żytni",
            "bułka tarta", "panierka", "seitan", "słód jęczmienny", "ekstrakt słodowy",
            "ocet słodowy", "kawa zbożowa", "piwo"
        ),
        mayContainKeywords = listOf(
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
            "may contain oats"
        ),
        openFoodFactsTags = listOf("en:gluten", "en:wheat", "en:cereals-containing-gluten", "en:barley", "en:rye", "en:oats")
    ),

    LACTOSE(
        displayName = "Laktoza i mleko",
        emoji = "🥛",
        exampleIngredients = "mleko, laktoza, serwatka, śmietana, masło, kazeina, twaróg, jogurt",
        keywords = listOf(
            "mleko", "mleka", "mlekiem", "mleku", "mleczny", "mleczna", "mleczne", "mlecznych",
            "laktoza", "laktozy", "laktozę",
            "serwatka", "serwatki", "serwatkowy", "serwatkowa", "serwatkowe", "białko serwatkowe",
            "śmietana", "śmietanka", "śmietanki", "śmietany", "śmietankowy", "śmietankowa",
            "masło", "maślany", "maślanka", "maślanki", "masła",
            "kazeina", "kazeiny", "kazeinian", "kazeinian sodu", "kazeinian wapnia",
            "twaróg", "twarogu", "twarożek", "jogurt", "jogurtu", "kefir", "kefiru",
            "ser", "sera", "sery", "parmezan", "mozzarella", "gouda", "cheddar",
            "odtłuszczone mleko w proszku", "pełne mleko w proszku", "mleko w proszku"
        ),
        mayContainKeywords = listOf(
            "może zawierać mleko",
            "może zawierać laktozę",
            "może zawierać śladowe ilości mleka",
            "może zawierać produkty mleczne",
            "may contain milk",
            "may contain lactose",
            "may contain traces of milk"
        ),
        openFoodFactsTags = listOf("en:milk", "en:lactose", "en:dairy")
    ),

    NUTS(
        displayName = "Orzechy i arachidy",
        emoji = "🥜",
        exampleIngredients = "orzechy, migdały, laskowe, włoskie, nerkowca, pistacje, arachidowe, fistaszki",
        keywords = listOf(
            "orzechy", "orzech", "orzechów", "orzechami", "orzeszki", "orzeszków",
            "orzeszki ziemne", "orzechy ziemne", "arachidowe", "arachidowy", "arachidowa", "arachidy", "fistaszki",
            "migdały", "migdałów", "migdał", "migdałowy", "migdałowa",
            "orzechy laskowe", "orzechów laskowych", "laskowy", "laskowe",
            "orzechy włoskie", "orzechów włoskich", "włoski", "włoskie",
            "nerkowce", "orzechy nerkowca", "nerkowiec",
            "pistacje", "pistacji", "pistacjowy",
            "orzechy pekan", "pekan", "makadamia", "orzechy makadamia", "orzechy brazylijskie"
        ),
        mayContainKeywords = listOf(
            "może zawierać orzechy",
            "może zawierać orzeszki ziemne",
            "może zawierać orzeszki arachidowe",
            "może zawierać arachidy",
            "może zawierać migdały",
            "może zawierać inne orzechy",
            "może zawierać śladowe ilości orzechów",
            "may contain nuts",
            "may contain peanuts",
            "may contain tree nuts",
            "may contain traces of nuts",
            "may contain traces of peanuts"
        ),
        openFoodFactsTags = listOf("en:nuts", "en:peanuts", "en:almonds", "en:hazelnuts", "en:walnuts", "en:cashews", "en:pistachios")
    ),

    SOY(
        displayName = "Soja",
        emoji = "🌱",
        exampleIngredients = "soja, sojowy, sojowa, lecytyna sojowa, tofu",
        keywords = listOf(
            "soja", "soi", "soję",
            "sojowy", "sojowa", "sojowe", "sojowych", "sojowym",
            "lecytyna sojowa", "lecytyny sojowej", "białko sojowe", "izolat białka sojowego",
            "mąka sojowa", "olej sojowy", "tofu", "edamame", "tempeh"
        ),
        mayContainKeywords = listOf(
            "może zawierać soję",
            "może zawierać soje",
            "może zawierać śladowe ilości soi",
            "may contain soy",
            "may contain soybeans",
            "may contain traces of soy"
        ),
        openFoodFactsTags = listOf("en:soybeans", "en:soy")
    ),

    EGGS(
        displayName = "Jaja",
        emoji = "🥚",
        exampleIngredients = "jaja, jajko, białko jaja, żółtko, albumina",
        keywords = listOf(
            "jaja", "jajo", "jajko", "jajka", "jajek", "jajami",
            "białko jaja", "białko jaj", "białka jaj",
            "żółtko", "żółtka", "żółtek", "żółtko jaja",
            "jaja w proszku", "proszek jajeczny", "masa jajowa",
            "albumina", "lizozym z jaja"
        ),
        mayContainKeywords = listOf(
            "może zawierać jaja",
            "może zawierać jajka",
            "może zawierać śladowe ilości jaj",
            "may contain eggs",
            "may contain traces of eggs"
        ),
        openFoodFactsTags = listOf("en:eggs", "en:egg")
    ),

    SESAME(
        displayName = "Sezam",
        emoji = "🥯",
        exampleIngredients = "sezam, sezamowy, tahini",
        keywords = listOf(
            "sezam", "sezamu", "ziarna sezamu", "nasiona sezamu",
            "sezamowy", "sezamowa", "sezamowe", "olej sezamowy",
            "tahini", "pasta sezamowa", "chałwa"
        ),
        mayContainKeywords = listOf(
            "może zawierać sezam",
            "może zawierać nasiona sezamu",
            "może zawierać śladowe ilości sezamu",
            "may contain sesame",
            "may contain sesame seeds",
            "may contain traces of sesame"
        ),
        openFoodFactsTags = listOf("en:sesame-seeds", "en:sesame")
    );
}
