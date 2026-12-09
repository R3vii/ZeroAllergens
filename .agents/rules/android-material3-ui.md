---
trigger: glob
globs: ["**/*.kt", "**/*.xml"]
description: Zasady projektowania interfejsu Android w Jetpack Compose z użyciem Material Design 3 (M3) dla projektu ZeroAllergens.
---

# Reguła UI: Android & Material Design 3 (ZeroAllergens)

Wszystkie pliki interfejsu użytkownika (`.kt` w Jetpack Compose oraz `.xml` w `res/`) muszą spełniać poniższe zasady:

1. **Wyłącznie natywne komponenty Material Design 3 (`androidx.compose.material3`)**
   - Używaj natywnych komponentów M3: `Scaffold`, `CenterAlignedTopAppBar`, `NavigationBar`, `ElevatedCard`, `OutlinedCard`, `Button`, `OutlinedButton`, `FilledIconButton`, `IconButton`, `FilterChip`, `AssistChip`, `ListItem`, `Switch`, `ModalBottomSheet`, `PullToRefreshBox`, `Snackbar`, `HorizontalDivider`.
   - Zakaz ręcznego rysowania atrap kart, przycisków czy pasków nawigacji (np. surowych `Box` z własnym cieniem/obramowaniem udających `Card` lub `Button`).

2. **Tokeny `MaterialTheme` i centralne kolory semantyczne**
   - Kolory, typografia i kształty muszą pochodzić z `MaterialTheme.colorScheme.*`, `MaterialTheme.typography.*` oraz `MaterialTheme.shapes.*`.
   - **Zero kolorów wpisywanych na sztywno (`Color(0x...)`) bezpośrednio w ekranach widoków**. Wszystkie kolory marki i kolory semantyczne (bezpieczny, ostrzeżenie, wykryty alergen, ulubione, tryb offline, nieznany skład) muszą być zdefiniowane centralnie w `ui/theme/Color.kt` oraz `ui/theme/Theme.kt` (`AllergenTheme.statusColors`) z wariantami dla motywu jasnego i ciemnego.
   - Zakaz generycznych, fioletowo-niebieskich gradientów typowych dla szablonów AI.

3. **Siatka odstępów 4dp / 8dp, kontrast, typografia i Edge-to-Edge**
   - Stosuj wyłącznie spójną siatkę odstępów będącą wielokrotnością `4.dp` / `8.dp` (`4.dp`, `8.dp`, `12.dp`, `16.dp`, `20.dp`, `24.dp`, `32.dp`).
   - Zachowuj wyraźną hierarchię typograficzną (`headlineSmall`, `titleLarge`, `titleMedium`, `titleSmall`, `bodyMedium`, `bodySmall`, `labelMedium`, `labelSmall`) oraz wysoki kontrast w obu motywach.
   - Wspieraj edge-to-edge poprzez poprawne przekazywanie `innerPadding` z `Scaffold` oraz użycie `statusBarsPadding()`, `navigationBarsPadding()` i `imePadding()`.

4. **Ikony systemowe i czysty minimalizm**
   - Używaj standardowych ikon wektorowych Material Icons (`Icons.Default.*`, `Icons.AutoMirrored.Filled.*`).
   - Unikaj zbędnych cieni, podwójnych ramek („ramka w ramce”, np. obramowanych pól wewnątrz obramowanych kart) oraz nadmiarowych ozdobników.
