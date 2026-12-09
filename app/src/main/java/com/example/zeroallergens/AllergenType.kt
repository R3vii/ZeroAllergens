package com.example.zeroallergens

import androidx.annotation.StringRes

/**
 * Typy alergenów obsługiwane przez aplikację ZeroAllergens.
 * Każdy typ posiada zlokalizowane zasoby nazwy/przykładów oraz dwujęzyczne (PL + EN) słowa kluczowe,
 * frazy ostrzeżeń o śladowych ilościach oraz tagi Open Food Facts.
 */
enum class AllergenType(
    @param:StringRes val displayNameRes: Int,
    val displayName: String,
    val emoji: String,
    @param:StringRes val exampleIngredientsRes: Int,
    val exampleIngredients: String,
    val keywords: List<String>,
    val mayContainKeywords: List<String>,
    val openFoodFactsTags: List<String>
) {
    GLUTEN(
        displayNameRes = R.string.allergen_gluten_name,
        displayName = "Gluten",
        emoji = "🌾",
        exampleIngredientsRes = R.string.allergen_gluten_examples,
        exampleIngredients = "pszenica, żyto, jęczmień, owies, orkisz, słód, gluten",
        keywords = listOf(
            // PL
            "pszenica", "żyto", "jęczmień", "owies", "orkisz", "gluten", "słód",
            "pszenżyto", "kamut", "samopsza", "płaskurka", "durum", "semolina",
            "pszenna", "pszenny", "pszenne", "żytnia", "żytni", "żytnie",
            "jęczmienna", "jęczmienny", "jęczmienne", "orkiszowa", "orkiszowy", "orkiszowe",
            "mąka pszenna", "mąka żytnia", "mąka jęczmienna", "kasza manna", "kuskus",
            "bulgur", "kasza jęczmienna", "pęczak", "mazurska", "perłowa",
            "płatki pszenne", "płatki jęczmienne", "płatki żytnie", "płatki owsiane",
            "müsli", "kasza owsiana", "makaron pszenny", "makaron żytni",
            "bułka tarta", "panierka", "seitan", "słód jęczmienny", "ekstrakt słodowy",
            "ocet słodowy", "kawa zbożowa", "piwo",
            // EN
            "wheat", "rye", "barley", "oats", "oat", "spelt", "malt", "triticale",
            "wheat flour", "rye flour", "barley flour", "barley malt", "malt extract",
            "malt vinegar", "wheat starch", "wheat protein", "breadcrumbs", "couscous",
            "oatmeal", "rolled oats", "wheat bran"
        ),
        mayContainKeywords = listOf(
            "może zawierać zboża zawierające gluten",
            "może zawierać śladowe ilości glutenu",
            "może zawierać śladowe ilości pszenicy",
            "może zawierać śladowe ilości żyta",
            "może zawierać śladowe ilości jęczmienia",
            "może zawierać gluten", "może zawierać pszenicę", "może zawierać żyto",
            "może zawierać jęczmień", "może zawierać owies",
            "may contain cereals containing gluten",
            "may contain traces of gluten", "may contain traces of wheat",
            "may contain gluten", "may contain wheat", "may contain barley",
            "may contain rye", "may contain oats"
        ),
        openFoodFactsTags = listOf("en:gluten", "en:wheat", "en:cereals-containing-gluten", "en:barley", "en:rye", "en:oats")
    ),

    LACTOSE(
        displayNameRes = R.string.allergen_lactose_name,
        displayName = "Laktoza i mleko",
        emoji = "🥛",
        exampleIngredientsRes = R.string.allergen_lactose_examples,
        exampleIngredients = "mleko, laktoza, serwatka, śmietana, masło, kazeina, jogurt",
        keywords = listOf(
            // PL
            "mleko", "mleka", "mlekiem", "mleku", "mleczny", "mleczna", "mleczne", "mlecznych",
            "laktoza", "laktozy", "laktozę",
            "serwatka", "serwatki", "serwatkowy", "serwatkowa", "serwatkowe", "białko serwatkowe",
            "śmietana", "śmietanka", "śmietanki", "śmietany", "śmietankowy", "śmietankowa",
            "masło", "maślany", "maślanka", "maślanki", "masła",
            "kazeina", "kazeiny", "kazeinian", "kazeinian sodu", "kazeinian wapnia",
            "twaróg", "twarogu", "twarożek", "jogurt", "jogurtu", "kefir", "kefiru",
            "ser", "sera", "sery", "parmezan", "mozzarella", "gouda", "cheddar",
            "odtłuszczone mleko w proszku", "pełne mleko w proszku", "mleko w proszku",
            // EN
            "milk", "whole milk", "skimmed milk", "milk powder", "skimmed milk powder",
            "lactose", "whey", "whey powder", "whey protein", "cream", "butter",
            "buttermilk", "casein", "sodium caseinate", "cheese", "yogurt", "yoghurt", "ghee"
        ),
        mayContainKeywords = listOf(
            "może zawierać mleko", "może zawierać laktozę", "może zawierać śladowe ilości mleka",
            "może zawierać produkty mleczne",
            "may contain milk", "may contain lactose", "may contain dairy", "may contain traces of milk"
        ),
        openFoodFactsTags = listOf("en:milk", "en:lactose", "en:dairy")
    ),

    NUTS(
        displayNameRes = R.string.allergen_nuts_name,
        displayName = "Orzechy i arachidy",
        emoji = "🥜",
        exampleIngredientsRes = R.string.allergen_nuts_examples,
        exampleIngredients = "orzechy, migdały, laskowe, włoskie, nerkowca, pistacje, fistaszki",
        keywords = listOf(
            // PL
            "orzechy", "orzech", "orzechów", "orzechami", "orzeszki", "orzeszków",
            "orzeszki ziemne", "orzechy ziemne", "arachidowe", "arachidowy", "arachidowa", "arachidy", "fistaszki",
            "migdały", "migdałów", "migdał", "migdałowy", "migdałowa",
            "orzechy laskowe", "orzechów laskowych", "laskowy", "laskowe",
            "orzechy włoskie", "orzechów włoskich", "włoski", "włoskie",
            "nerkowce", "orzechy nerkowca", "nerkowiec",
            "pistacje", "pistacji", "pistacjowy",
            "orzechy pekan", "pekan", "makadamia", "orzechy makadamia", "orzechy brazylijskie",
            // EN
            "nuts", "tree nuts", "peanut", "peanuts", "groundnut", "groundnuts",
            "almond", "almonds", "hazelnut", "hazelnuts", "walnut", "walnuts",
            "cashew", "cashews", "pistachio", "pistachios", "pecan", "pecans",
            "macadamia", "brazil nut", "brazil nuts"
        ),
        mayContainKeywords = listOf(
            "może zawierać orzechy", "może zawierać orzeszki ziemne", "może zawierać orzeszki arachidowe",
            "może zawierać arachidy", "może zawierać migdały", "może zawierać inne orzechy",
            "może zawierać śladowe ilości orzechów",
            "may contain nuts", "may contain peanuts", "may contain tree nuts",
            "may contain traces of nuts", "may contain traces of peanuts"
        ),
        openFoodFactsTags = listOf("en:nuts", "en:peanuts", "en:almonds", "en:hazelnuts", "en:walnuts", "en:cashews", "en:pistachios")
    ),

    SOY(
        displayNameRes = R.string.allergen_soy_name,
        displayName = "Soja",
        emoji = "🌱",
        exampleIngredientsRes = R.string.allergen_soy_examples,
        exampleIngredients = "soja, lecytyna sojowa, białko sojowe, tofu",
        keywords = listOf(
            // PL
            "soja", "soi", "soję", "sojowy", "sojowa", "sojowe", "sojowych", "sojowym",
            "lecytyna sojowa", "lecytyny sojowej", "białko sojowe", "izolat białka sojowego",
            "mąka sojowa", "olej sojowy", "tofu", "edamame", "tempeh",
            // EN
            "soy", "soya", "soybean", "soybeans", "soy lecithin", "soya lecithin",
            "soy protein", "soy flour", "soybean oil"
        ),
        mayContainKeywords = listOf(
            "może zawierać soję", "może zawierać soje", "może zawierać śladowe ilości soi",
            "may contain soy", "may contain soya", "may contain soybeans", "may contain traces of soy"
        ),
        openFoodFactsTags = listOf("en:soybeans", "en:soy")
    ),

    EGGS(
        displayNameRes = R.string.allergen_eggs_name,
        displayName = "Jaja",
        emoji = "🥚",
        exampleIngredientsRes = R.string.allergen_eggs_examples,
        exampleIngredients = "jaja, jajko, białko jaja, żółtko, albumina",
        keywords = listOf(
            // PL
            "jaja", "jajo", "jajko", "jajka", "jajek", "jajami",
            "białko jaja", "białko jaj", "białka jaj",
            "żółtko", "żółtka", "żółtek", "żółtko jaja",
            "jaja w proszku", "proszek jajeczny", "masa jajowa",
            "albumina", "lizozym z jaja",
            // EN
            "egg", "eggs", "egg white", "egg yolk", "egg powder", "dried egg",
            "albumin", "albumen", "lysozyme"
        ),
        mayContainKeywords = listOf(
            "może zawierać jaja", "może zawierać jajka", "może zawierać śladowe ilości jaj",
            "may contain egg", "may contain eggs", "may contain traces of eggs"
        ),
        openFoodFactsTags = listOf("en:eggs", "en:egg")
    ),

    SESAME(
        displayNameRes = R.string.allergen_sesame_name,
        displayName = "Sezam",
        emoji = "🥯",
        exampleIngredientsRes = R.string.allergen_sesame_examples,
        exampleIngredients = "sezam, nasiona sezamu, olej sezamowy, tahini",
        keywords = listOf(
            // PL
            "sezam", "sezamu", "sezamem", "sezamowy", "sezamowa", "sezamowe",
            "nasiona sezamu", "ziarna sezamu", "olej sezamowy", "pasta sezamowa", "tahini",
            // EN
            "sesame", "sesame seed", "sesame seeds", "sesame oil", "sesame paste"
        ),
        mayContainKeywords = listOf(
            "może zawierać sezam", "może zawierać nasiona sezamu", "może zawierać śladowe ilości sezamu",
            "may contain sesame", "may contain sesame seeds", "may contain traces of sesame"
        ),
        openFoodFactsTags = listOf("en:sesame-seeds", "en:sesame")
    ),

    MUSTARD(
        displayNameRes = R.string.allergen_mustard_name,
        displayName = "Gorczyca",
        emoji = "🟡",
        exampleIngredientsRes = R.string.allergen_mustard_examples,
        exampleIngredients = "gorczyca, musztarda, ziarna gorczycy",
        keywords = listOf(
            "gorczyca", "gorczycy", "gorczycę", "ziarna gorczycy", "musztarda", "musztardy",
            "mustard", "mustard seed", "mustard seeds", "mustard flour"
        ),
        mayContainKeywords = listOf(
            "może zawierać gorczycę", "może zawierać śladowe ilości gorczycy",
            "may contain mustard", "may contain traces of mustard"
        ),
        openFoodFactsTags = listOf("en:mustard")
    ),

    CELERY(
        displayNameRes = R.string.allergen_celery_name,
        displayName = "Seler",
        emoji = "🥬",
        exampleIngredientsRes = R.string.allergen_celery_examples,
        exampleIngredients = "seler, seler naciowy, sól selerowa",
        keywords = listOf(
            "seler", "selera", "selerem", "selerowy", "selerowa", "selerowe", "seler naciowy",
            "celery", "celeriac", "celery salt", "celery seed"
        ),
        mayContainKeywords = listOf(
            "może zawierać seler", "może zawierać śladowe ilości selera",
            "may contain celery", "may contain traces of celery"
        ),
        openFoodFactsTags = listOf("en:celery")
    ),

    FISH(
        displayNameRes = R.string.allergen_fish_name,
        displayName = "Ryby",
        emoji = "🐟",
        exampleIngredientsRes = R.string.allergen_fish_examples,
        exampleIngredients = "ryby, łosoś, tuńczyk, dorsz, sos rybny",
        keywords = listOf(
            "ryba", "ryby", "ryb", "rybny", "rybna", "łosoś", "tuńczyk", "dorsz", "śledź", "makrela", "sardynki", "anchois",
            "fish", "salmon", "tuna", "cod", "herring", "mackerel", "sardines", "anchovy", "anchovies", "fish sauce"
        ),
        mayContainKeywords = listOf(
            "może zawierać ryby", "może zawierać śladowe ilości ryb",
            "may contain fish", "may contain traces of fish"
        ),
        openFoodFactsTags = listOf("en:fish")
    ),

    CRUSTACEANS(
        displayNameRes = R.string.allergen_crustaceans_name,
        displayName = "Skorupiaki",
        emoji = "🦐",
        exampleIngredientsRes = R.string.allergen_crustaceans_examples,
        exampleIngredients = "krewetki, kraby, homary, raki",
        keywords = listOf(
            "skorupiaki", "skorupiaków", "krewetki", "krewetka", "krab", "kraby", "homar", "homary", "rak", "raki", "langusta",
            "crustacean", "crustaceans", "shrimp", "shrimps", "prawn", "prawns", "crab", "lobster", "crayfish"
        ),
        mayContainKeywords = listOf(
            "może zawierać skorupiaki", "może zawierać śladowe ilości skorupiaków",
            "may contain crustaceans", "may contain shellfish", "may contain traces of crustaceans"
        ),
        openFoodFactsTags = listOf("en:crustaceans")
    ),

    MOLLUSCS(
        displayNameRes = R.string.allergen_molluscs_name,
        displayName = "Mięczaki",
        emoji = "🦪",
        exampleIngredientsRes = R.string.allergen_molluscs_examples,
        exampleIngredients = "małże, ostrygi, kalmary, ośmiornica",
        keywords = listOf(
            "mięczaki", "mięczaków", "małże", "ostrygi", "kalmary", "kałamarnica", "ośmiornica", "ślimaki", "przegrzebki",
            "mollusc", "molluscs", "mollusks", "mussel", "mussels", "oyster", "oysters", "squid", "calamari", "octopus", "clam", "clams", "scallop"
        ),
        mayContainKeywords = listOf(
            "może zawierać mięczaki", "może zawierać śladowe ilości mięczaków",
            "may contain molluscs", "may contain mollusks", "may contain traces of molluscs"
        ),
        openFoodFactsTags = listOf("en:molluscs")
    ),

    LUPIN(
        displayNameRes = R.string.allergen_lupin_name,
        displayName = "Łubin",
        emoji = "🫘",
        exampleIngredientsRes = R.string.allergen_lupin_examples,
        exampleIngredients = "łubin, mąka łubinowa",
        keywords = listOf(
            "łubin", "łubinu", "łubinowy", "łubinowa", "mąka łubinowa",
            "lupin", "lupine", "lupin flour", "lupin bean"
        ),
        mayContainKeywords = listOf(
            "może zawierać łubin", "może zawierać śladowe ilości łubinu",
            "may contain lupin", "may contain lupine", "may contain traces of lupin"
        ),
        openFoodFactsTags = listOf("en:lupin")
    ),

    SULPHITES(
        displayNameRes = R.string.allergen_sulphites_name,
        displayName = "Siarczyny",
        emoji = "🧪",
        exampleIngredientsRes = R.string.allergen_sulphites_examples,
        exampleIngredients = "siarczyny, dwutlenek siarki, E220–E228",
        keywords = listOf(
            "siarczyny", "siarczynów", "dwutlenek siarki", "pirosiarczyn", "e220", "e221", "e222", "e223", "e224", "e226", "e227", "e228",
            "sulphite", "sulphites", "sulfite", "sulfites", "sulfur dioxide", "sulphur dioxide", "metabisulphite", "metabisulfite"
        ),
        mayContainKeywords = listOf(
            "może zawierać siarczyny", "może zawierać dwutlenek siarki",
            "may contain sulphites", "may contain sulfites", "may contain sulfur dioxide"
        ),
        openFoodFactsTags = listOf("en:sulphur-dioxide-and-sulphites")
    )
}
