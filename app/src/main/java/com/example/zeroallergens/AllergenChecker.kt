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
    // Drożdże (potencjalne ryzyko)
    "drożdże piwne", "drożdże spożywcze"
).sortedByDescending { it.length }

/** Zachowane dla kompatybilności */
val GLUTEN_KEYWORDS: List<String> get() = RED_KEYWORDS

/**
 * Mapuje czerwone słowa kluczowe glutenu na czytelne wyjaśnienie dla użytkownika.
 */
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
    "może zawierać zboża zawierające gluten" to "Informacja producenta o możliwym zanieczyszczeniu krzyżowym zbożami zawierającymi gluten w zakładzie produkcyjnym.",
    "może zawierać śladowe ilości glutenu" to "Informacja producenta o możliwej obecności śladowych ilości glutenu ze wspólnej linii produkcyjnej.",
    "może zawierać śladowe ilości pszenicy" to "Informacja producenta o możliwej obecności śladowych ilości pszenicy.",
    "może zawierać śladowe ilości żyta" to "Informacja producenta o możliwej obecności śladowych ilości żyta.",
    "może zawierać śladowe ilości jęczmienia" to "Informacja producenta o możliwej obecności śladowych ilości jęczmienia.",
    "może zawierać gluten" to "Informacja producenta o możliwej obecności glutenu (zanieczyszczenie krzyżowe w zakładzie produkcyjnym).",
    "może zawierać pszenicę" to "Informacja producenta o możliwym zanieczyszczeniu krzyżowym pszenicą.",
    "może zawierać żyto" to "Informacja producenta o możliwym zanieczyszczeniu krzyżowym żytem.",
    "może zawierać jęczmień" to "Informacja producenta o możliwym zanieczyszczeniu krzyżowym jęczmieniem.",
    "może zawierać owies" to "Informacja producenta o możliwym zanieczyszczeniu krzyżowym owsem.",
    "may contain cereals containing gluten" to "Manufacturer warning regarding potential gluten-containing grains cross-contamination.",
    "may contain traces of gluten" to "Manufacturer warning regarding potential traces of gluten.",
    "may contain traces of wheat" to "Manufacturer warning regarding potential traces of wheat.",
    "may contain gluten" to "Manufacturer warning regarding potential gluten cross-contamination in the facility.",
    "may contain wheat" to "Manufacturer warning regarding potential wheat cross-contamination.",
    "may contain barley" to "Manufacturer warning regarding potential barley cross-contamination.",
    "may contain rye" to "Manufacturer warning regarding potential rye cross-contamination.",
    "may contain oats" to "Manufacturer warning regarding potential oats cross-contamination.",
    "skrobia modyfikowana (z pszenicy)" to "Skrobia modyfikowana z wyraźnym oznaczeniem pochodzenia pszenicznego zawiera gluten. Bez takiego oznaczenia jest bezglutenowa.",
    "syrop glukozowo-fruktozowy (z pszenicy)" to "Syrop z wyraźnym oznaczeniem pochodzenia pszenicznego zawiera gluten. Bez takiego oznaczenia jest bezglutenowy.",
    "maltodekstryna (z pszenicy)" to "Maltodekstryna z wyraźnym oznaczeniem pochodzenia pszenicznego może zawierać gluten. Bez takiego oznaczenia jest bezglutenowa.",
    "aromat słodowy" to "Aromat słodowy może być pozyskiwany ze słodu jęczmiennego zawierającego gluten.",
    "białko roślinne" to "Białko roślinne bez sprecyzowania gatunku rośliny może zawierać frakcje glutenu pszennego.",
    "błonnik roślinny" to "Błonnik roślinny może pochodzić ze zbóż glutenowych (np. błonnik pszenny lub owsiany).",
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
     * Zwraca wyrażenie regularne do wyszukiwania danego słowa kluczowego jako całego słowa / frazy,
     * ignorując wielkość liter i traktując wszelkie znaki interpunkcyjne
     * (dwukropki ':', nawiasy '()', procenty '%', przecinki ',', kropki '.', cyfry i spacje)
     * jako separatory wyrazów, a nie części słów.
     */
    fun createWordRegex(keyword: String): Regex {
        val trimmed = keyword.trim()
        val escapedParts = trimmed.split(Regex("\\s+")).map { Regex.escape(it) }
        val pattern = escapedParts.joinToString(separator = "\\s+")
        return "(?i)(?<=^|[^\\p{L}])$pattern(?=$|[^\\p{L}])".toRegex()
    }

    /**
     * Sprawdza, czy [text] zawiera [keyword] jako całe słowo / pełne wyrażenie.
     * Zapobiega dopasowywaniu fragmentów słów (np. "lek" w "mleko").
     */
    fun containsWord(text: String, keyword: String): Boolean {
        return createWordRegex(keyword).containsMatchIn(text)
    }

    /**
     * Maskuje pełne frazy ostrzegawcze (np. "może zawierać gluten", "może zawierać pszenicę") spacjami,
     * aby słowa takie jak "gluten" czy "pszenica" w ich obrębie nie były
     * traktowane jako bezpośredni składnik czerwonej listy.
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

    /**
     * Sprawdza, czy dany tekst składnika zawiera słowo kluczowe z czerwonej listy
     * (z wcześniejszym wykluczeniem pełnych fraz ostrzegawczych typu "może zawierać...").
     */
    fun findGlutenKeyword(ingredientName: String): String? {
        val cleaned = maskWarningPhrases(ingredientName)
        return RED_KEYWORDS.sortedByDescending { it.length }.firstOrNull { keyword ->
            containsWord(cleaned, keyword)
        }
    }

    /**
     * Sprawdza, czy dany tekst składnika zawiera słowo kluczowe z pomarańczowej listy.
     */
    fun findUncertainKeyword(ingredientName: String): String? =
        ORANGE_KEYWORDS.sortedByDescending { it.length }.firstOrNull { keyword ->
            containsWord(ingredientName, keyword)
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
     *    - Krok A: Najpierw sprawdzamy i wykluczamy pełne frazy ostrzegawcze (MayContain).
     *    - Krok B: Sprawdzamy czerwoną listę na tekście oczyszczonym z fraz ostrzegawczych.
     *    - Krok C: Jeśli wykryto bezpośredni gluten -> [GlutenStatus.Dangerous]
     *    - Krok D: Jeśli brak bezpośredniego glutenu, ale wykryto frazy ostrzegawcze -> [GlutenStatus.MayContain]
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

        // KROK A: Najpierw sprawdzamy i zbieramy frazy ostrzegawcze (MayContain),
        // jednocześnie maskując je w tekście dla analizy czerwonej listy.
        val orangeFound = mutableListOf<String>()
        var textForRedAnalysis = ingredients

        ORANGE_KEYWORDS.sortedByDescending { it.length }.forEach { keyword ->
            val regex = createWordRegex(keyword)
            val matches = regex.findAll(textForRedAnalysis).toList()
            if (matches.isNotEmpty()) {
                if (!orangeFound.contains(keyword)) {
                    orangeFound.add(keyword)
                }
                // Maskujemy dopasowaną frazę ostrzegawczą spacjami
                matches.forEach { matchResult ->
                    val range = matchResult.range
                    textForRedAnalysis = textForRedAnalysis.replaceRange(
                        range.first,
                        range.last + 1,
                        " ".repeat(range.last - range.first + 1)
                    )
                }
            }
        }

        // KROK B: Sprawdzenie czerwonej listy (pewny gluten w bezpośrednich składnikach)
        val redFound = RED_KEYWORDS.sortedByDescending { it.length }.filter { keyword ->
            containsWord(textForRedAnalysis, keyword)
        }
        if (redFound.isNotEmpty()) {
            return GlutenStatus.Dangerous(redFound)
        }

        // KROK C: Jeśli NIE wykryto czerwonych, ale wykryto pomarańczowe (np. "może zawierać gluten")
        if (orangeFound.isNotEmpty()) {
            return GlutenStatus.MayContain(orangeFound)
        }

        return GlutenStatus.Safe
    }
}
