package com.example.zeroallergens

object AllergenChecker {

/**
 * Czerwona lista (pewny gluten / ryzyko zanieczyszczenia krzyżowego):
 * pszenica, żyto, jęczmień, owies, orkisz, gluten, słód, pszenżyto, kamut,
 * samopsza, płaskurka, durum, semolina, kasza manna, kuskus, bulgur,
 * kasza jęczmienna, pęczak, mazurska, perłowa, müsli, kasza owsiana,
 * makaron pszenny, makaron żytni, pieczywo, bułka tarta, panierka, seitan,
 * słód jęczmienny, ekstrakt słodowy, ocet słodowy, sos sojowy, zakwas,
 * prażona cebulka, kawa zbożowa, piwo, napoje słodzone słodem jęczmiennym
 */
val RED_KEYWORDS: List<String> = listOf(
    // Podstawowe zboża glutenowe i ich odmiany
    "pszenica", "żyto", "jęczmień", "owies", "orkisz", "gluten", "słód",
    "pszenżyto", "kamut", "samopsza", "płaskurka", "durum", "semolina",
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
    // Inne
    "komunikanty z mąki pszennej", "opłatki świąteczne", "zwykły proszek do pieczenia",
    "kawa zbożowa", "kakao owsiane", "napoje słodzone słodem jęczmiennym", "piwo"
)

/**
 * Pomarańczowa lista (potencjalne źródła / niepewne składniki):
 * UWAGA: skrobia modyfikowana, syrop glukozowo-fruktozowy, maltodekstryna
 * BEZ oznaczenia "(z pszenicy)" są zgodnie z prawem UE BEZGLUTENOWE.
 * Tylko z wyraźnym oznaczeniem "(z pszenicy)" stanowią ryzyko.
 */
val ORANGE_KEYWORDS: List<String> = listOf(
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
    "może zawierać", "śladowe ilości", "preparat do odchudzania", "lek", "suplement diety",
    "preparat wielowitaminowy", "aromat",
    "majonez", "gotowy sos", "sałatka z majonezem", "chrzan", "fasola w puszce",
    "placek ziemniaczany", "owoce suszone", "wsad owocowy",
    // Napoje
    "kawa rozpuszczalna", "napój kawowy", "czekolada do picia", "alkohol z dodatkiem smakowym",
    // Mleczne
    "napój mleczny z dodatkiem słodu jęczmiennego",
    // Drożdże (potencjalne ryzyko)
    "drożdże piwne", "drożdże spożywcze"
)

/** Zachowane dla kompatybilności */
val GLUTEN_KEYWORDS: List<String> get() = RED_KEYWORDS

/**
 * Mapuje czerwone słowa kluczowe glutenu na czytelne wyjaśnienie dla użytkownika.
 */
val GLUTEN_EXPLANATIONS: Map<String, String> = mapOf(
    "pszenica"  to "Pszenica jest zbożem glutenowym. Osoby z celiakią i nietolerancją glutenu powinny jej unikać.",
    "żyto"      to "Żyto zawiera gluten. Produkty żytnie mogą powodować reakcje u osób z celiakią.",
    "jęczmień"  to "Jęczmień jest zbożem glutenowym. Osoby z celiakią i nietolerancją powinny go unikać.",
    "owies"     to "Zwykły owies może zawierać gluten (zanieczyszczenie krzyżowe). Bezpieczne są tylko owsy certyfikowane jako bezglutenowe.",
    "orkisz"    to "Orkisz (spelta) to stara odmiana pszenicy — zawiera gluten i jest niebezpieczny dla osób z celiakią.",
    "gluten"    to "Produkt bezpośrednio zawiera gluten lub jego pochodne.",
    "słód"      to "Słód jest zazwyczaj produkowany z jęczmienia — zboża glutenowego.",
    "pszenżyto" to "Pszenżyto (triticale) to krzyżówka pszenicy i żyta — zawiera gluten i jest przeciwwskazane przy celiakii.",
    "kamut"     to "Kamut (pszenica khorasan) to odmiana pszenicy — zawiera gluten.",
    "samopsza"  to "Samopsza (einkorn) to stara odmiana pszenicy — zawiera gluten.",
    "płaskurka" to "Płaskurka (emmer) to odmiana pszenicy — zawiera gluten.",
    "durum"     to "Durum to twarda odmiana pszenicy — zawiera gluten.",
    "semolina"  to "Semolina to mąka z pszenicy durum — zawiera gluten.",
    "kasza manna" to "Kasza manna jest wytwarzana z pszenicy — zawiera gluten.",
    "kuskus"    to "Kuskus jest wytwarzany z pszenicy — zawiera gluten.",
    "bulgur"    to "Bulgur powstaje z pszenicy — zawiera gluten.",
    "kasza jęczmienna" to "Kasza jęczmienna (pęczak, mazurska, perłowa) zawiera gluten.",
    "sos sojowy" to "Tradycyjny sos sojowy jest często warzony z pszenicą — zawiera gluten, chyba że oznaczono jako tamari bez pszenicy.",
    "ocet słodowy" to "Ocet słodowy jest wytwarzany ze słodu jęczmiennego — zawiera gluten.",
    "seitan"    to "Seitan to czysty gluten pszenny — najwyższe ryzyko dla osób z celiakią.",
    "kawa zbożowa" to "Kawa zbożowa zazwyczaj zawiera jęczmień lub żyto — zawiera gluten.",
    "piwo"      to "Piwo jest warzone z jęczmienia — zawiera gluten (z wyjątkiem piwa bezglutenowego)."
)

/**
 * Mapuje pomarańczowe słowa kluczowe (potencjalne źródła / niepewne składniki) na wyjaśnienie.
 */
val UNCERTAIN_EXPLANATIONS: Map<String, String> = mapOf(
    "skrobia modyfikowana (z pszenicy)" to "Skrobia modyfikowana z wyraźnym oznaczeniem pochodzenia pszenicznego zawiera gluten. Bez takiego oznaczenia jest bezglutenowa.",
    "syrop glukozowo-fruktozowy (z pszenicy)" to "Syrop z wyraźnym oznaczeniem pochodzenia pszenicznego zawiera gluten. Bez takiego oznaczenia jest bezglutenowy.",
    "maltodekstryna (z pszenicy)" to "Maltodekstryna z wyraźnym oznaczeniem pochodzenia pszenicznego może zawierać gluten. Bez takiego oznaczenia jest bezglutenowa.",
    "aromat słodowy" to "Aromat słodowy może być pozyskiwany ze słodu jęczmiennego zawierającego gluten.",
    "białko roślinne" to "Białko roślinne bez sprecyzowania gatunku rośliny może zawierać frakcje glutenu pszennego.",
    "błonnik roślinny" to "Błonnik roślinny może pochodzić ze zbóż glutenowych (np. błonnik pszenny lub owsiany).",
    "może zawierać" to "Ostrzeżenie producenta o możliwym zanieczyszczeniu krzyżowym glutenem w zakładzie produkcyjnym.",
    "śladowe ilości" to "Możliwość występowania śladowych ilości glutenu ze wspólnej linii produkcyjnej.",
    "drożdże piwne" to "W pojedynczych próbkach drożdży wykryto poziom glutenu blisko progu 20 ppm, większość jest bezpieczna, ale istnieje potencjalne ryzyko.",
    "drożdże spożywcze" to "Niektóre drożdże spożywcze mogą zawierać śladowe ilości glutenu, zaleca się wybierać produkty z certyfikatem bezglutenowym.",
    "wędlina" to "Wędliny mogą zawierać bułkę tartą, skrobię pszenną lub hydrolizat białka pszennego.",
    "parówka" to "Parówki mogą zawierać bułkę tartą lub skrobię pszenną.",
    "pasztet" to "Pasztet może zawierać bułkę tartą lub mąkę pszenną jako wypełniacz.",
    "przyprawa" to "Mieszanki przypraw mogą zawierać mąkę pszenną jako wypełniacz lub przeciwzbrylacz.",
    "vegeta" to "Vegeta i podobne mieszanki przypraw mogą zawierać mąkę pszenną lub gluten.",
    "kostka bulionowa" to "Kostki bulionowe mogą zawierać gluten (mąka pszenna, ekstrakt słodowy).",
    "zupa w proszku" to "Zupy w proszku często zawierają mąkę pszenną jako zagęstnik lub makaron.",
    "guma do żucia" to "Guma do żucia może zawierać gluten jako substancję wiążącą.",
    "żelki" to "Żelki mogą zawierać słód jęczmienny lub syrop glukozowy pochodzenia pszenicznego.",
    "baton" to "Batony mogą zawierać słód jęczmienny lub płatki zbożowe zawierające gluten.",
    "czekolada" to "Czekolada może zawierać słód jęczmienny lub śladowe ilości glutenu.",
    "chipsy" to "Chipsy mogą zawierać gluten w przyprawach lub jako składnik panierki.",
    "kawa rozpuszczalna" to "Niektóre aromatyzowane kawy rozpuszczalne mogą zawierać pochodne jęczmienia.",
    "napój kawowy" to "Napoje kawowe typu 2 w 1 mogą zawierać pochodne jęczmienia lub gluten.",
    "lek" to "Leki spoza UE mogą zawierać gluten jako wypełniacz, należy sprawdzić ulotkę.",
    "suplement diety" to "Suplementy diety mogą zawierać skrobię pszenną lub gluten jako wypełniacz."
)

    /**
     * Sprawdza, czy dany tekst składnika zawiera słowo kluczowe z czerwonej listy.
     */
    fun findGlutenKeyword(ingredientName: String): String? =
        RED_KEYWORDS.firstOrNull { keyword ->
            ingredientName.contains(keyword, ignoreCase = true)
        }

    /**
     * Sprawdza, czy dany tekst składnika zawiera słowo kluczowe z pomarańczowej listy.
     */
    fun findUncertainKeyword(ingredientName: String): String? =
        ORANGE_KEYWORDS.firstOrNull { keyword ->
            ingredientName.contains(keyword, ignoreCase = true)
        }

    /**
     * Sprawdza status glutenu dla danego produktu.
     *
     * Priorytet decyzji:
     * 1. Flaga [Product.containsGluten] z bazy Firebase (jeśli dostępna):
     *    - true -> [GlutenStatus.Dangerous]
     *    - false -> [GlutenStatus.Safe]
     * 2. Analiza tekstu składu [Product.ingredientsText]:
     *    - brak składu -> [GlutenStatus.Unknown]
     *    - wykryto składnik z czerwonej listy -> [GlutenStatus.Dangerous]
     *    - NIE wykryto czerwonych, ale wykryto pomarańczowe -> [GlutenStatus.MayContain]
     *    - w przeciwnym razie -> [GlutenStatus.Safe]
     */
    fun checkGluten(product: Product): GlutenStatus {
        // --- 1. Flaga z Firebase ---
        product.containsGluten?.let { firebaseFlag ->
            return if (firebaseFlag) {
                GlutenStatus.Dangerous(listOf("Wpis w bazie Firebase"))
            } else {
                GlutenStatus.Safe
            }
        }

        // --- 2. Analiza tekstu składu ---
        val ingredients = product.ingredientsText?.takeIf { it.isNotBlank() }
            ?: return GlutenStatus.Unknown

        // Sprawdzenie czerwonej listy (pewny gluten)
        val redFound = RED_KEYWORDS.filter { keyword ->
            ingredients.contains(keyword, ignoreCase = true)
        }
        if (redFound.isNotEmpty()) {
            return GlutenStatus.Dangerous(redFound)
        }

        // Sprawdzenie pomarańczowej listy (niepewne składniki)
        val orangeFound = ORANGE_KEYWORDS.filter { keyword ->
            ingredients.contains(keyword, ignoreCase = true)
        }
        if (orangeFound.isNotEmpty()) {
            return GlutenStatus.MayContain(orangeFound)
        }

        return GlutenStatus.Safe
    }
}
