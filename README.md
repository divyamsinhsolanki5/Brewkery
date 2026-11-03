# Brewkery Artisans - Android App

A native Android application built for **Brewkery Artisans**, an artisanal coffee and bakery brand[cite: 1, 14, 20]. The application allows users to browse menu items by categories, customize their beverages and pastries with dynamic options and real-time pricing calculations, manage their cart, and track order dispatch tickets[cite: 1, 3].

---

## 📱 Features

- **Store & Delivery Info**: Real-time store status, flat delivery fees, and estimated fulfillment windows[cite: 1, 20].
- **Catalog Browsing**: Category filtering (All Items, Hot Coffee, Cold Brews, Artisan Bakery) and instant keyword search[cite: 1, 20].
- **Item Customizer**: Flexible customization engine supporting dynamic size selections, alternative milk choices, and sugar preferences with live price updates[cite: 1, 33, 37].
- **Shopping Cart & Checkout**: Real-time price breakdown calculating subtotal, configurable sales tax, and delivery fee[cite: 1, 3].
- **Order Dispatch Tracker**: Interactive post-checkout ticket confirmation displaying live order status[cite: 1, 3, 10].

---

## 🛠️ Tech Stack & Architecture

- **UI Framework**: Jetpack Compose & Material 3[cite: 1, 17]
- **Language**: Kotlin[cite: 1]
- **Architecture**: MVVM (Model-View-ViewModel) with Unidirectional Data Flow (UDF)[cite: 2]
- **State Management**: Kotlin Coroutines & StateFlow[cite: 2]
- **Networking**: Retrofit 2 & OkHttp 3 with Gson Converter[cite: 2]
- **Image Loading**: Coil Compose[cite: 2]
- **Navigation**: Jetpack Navigation Compose[cite: 18]

---

## 🏗️ Project Structure

```text
com.example.brewkery
├── data
│   ├── ApiService.kt        # Retrofit interface and network client
│   └── Models.kt            # Data transfer objects with custom field mapping
├── screens
│   ├── CartScreen.kt        # Cart item review and price breakdown
│   ├── ItemDetailScreen.kt  # Customization selection with price calculation
│   ├── MenuScreen.kt        # Store banner, categories, search, and list
│   └── OrderStatusScreen.kt  # Order ticket dispatch status
├── ui.theme
│   ├── Color.kt
│   ├── Theme.kt
│   └── Type.kt
├── viewmodel
│   └── BrewkeryViewModel.kt # Business logic, API calls, and state management
└── MainActivity.kt          # Compose NavHost route orchestration