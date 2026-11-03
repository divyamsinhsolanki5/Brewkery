package com.example.brewkery.data

import com.google.gson.annotations.SerializedName

data class MenuResponse(
    @SerializedName("store_info") val storeInfo: StoreInfo? = null,
    val categories: List<Category> = emptyList(),
    val items: List<MenuItem> = emptyList()
)

data class StoreInfo(
    val name: String? = "Brewkery Artisans",
    @SerializedName("delivery_estimate") val deliveryEstimate: String? = "20 - 30 mins",
    @SerializedName("delivery_fee") val deliveryFee: Double? = 2.50,
    @SerializedName("est_tax_rate") val estTaxRate: Double? = 0.08,
    @SerializedName("open_status") val openStatus: String? = "Open"
)

data class Category(
    val id: String = "",
    val name: String = "",
    val icon: String = ""
)

data class MenuItem(
    val id: String = "",
    val name: String = "",
    val category: String? = null,
    @SerializedName("category_id") val categoryIdSnake: String? = null,
    @SerializedName("categoryId") val categoryIdCamel: String? = null,
    val image: String? = null,
    val thumbnail: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    val rating: Double = 0.0,
    @SerializedName("rating_count") val ratingCount: Int = 0,
    val reviews: Int = 0,
    @SerializedName("base_price") val basePrice: Double = 0.0,
    val price: Double = 0.0,
    val badge: String? = null
) {
    val finalImageUrl: String
        get() {
            val raw = image ?: thumbnail ?: imageUrl ?: ""
            return if (raw.startsWith("http")) raw else "https://raw.githubusercontent.com/VivekShah138/Brewkery/main/$raw"
        }

    val finalCategory: String
        get() = category ?: categoryIdSnake ?: categoryIdCamel ?: ""

    val finalRatingCount: Int
        get() = if (ratingCount > 0) ratingCount else reviews

    val finalPrice: Double
        get() = if (basePrice > 0.0) basePrice else price
}

data class ItemDetailResponse(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val image: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    val rating: Double = 0.0,
    @SerializedName("base_price") val basePrice: Double = 0.0,
    val price: Double = 0.0,
    val badge: String? = null,
    val ingredients: List<String> = emptyList(),
    val customizations: CustomizationOptions = CustomizationOptions()
) {
    val finalImageUrl: String
        get() {
            val raw = image ?: imageUrl ?: ""
            return if (raw.startsWith("http")) raw else "https://raw.githubusercontent.com/VivekShah138/Brewkery/main/$raw"
        }
    val finalPrice: Double
        get() = if (basePrice > 0.0) basePrice else price
}

data class CustomizationOptions(
    val sizes: List<Option> = emptyList(),
    @SerializedName("milk_options") val milkOptions: List<Option>? = null,
    @SerializedName("sugar_levels") val sugarLevels: List<String>? = null
)

data class Option(
    val name: String? = null,
    val size: String? = null,
    val label: String? = null,
    @SerializedName("price_modifier") val priceModifier: Double? = null,
    @SerializedName("price_bump") val priceBump: Double? = null,
    @SerializedName("extra_cost") val extraCost: Double? = null,
    @SerializedName("price") val altPrice: Double? = null,
    @SerializedName("add_price") val addPrice: Double? = null,
    val default: Boolean = false
) {
    val displayName: String
        get() = name ?: size ?: label ?: "Regular"

    val finalPriceModifier: Double
        get() = priceBump ?: priceModifier ?: extraCost ?: addPrice ?: altPrice ?: 0.0
}