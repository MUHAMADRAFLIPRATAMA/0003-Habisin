package com.example.habisin.data.dummy

/** Toko pada daftar "Toko terdekat" dan halaman detail toko. */
data class Store(
    val id: Long,
    val name: String,
    val address: String,
    val distanceKm: Double,
    val rating: Double,
    val reviewCount: Int,
    val isOpen: Boolean,
    val productCount: Int,
    val openHours: String,
)

object DummyStores {
    val list: List<Store> = listOf(
        Store(
            id = 1,
            name = "Toko Roti Sari",
            address = "Jl. Cihampelas No. 112, Bandung",
            distanceKm = 0.8,
            rating = 4.8,
            reviewCount = 126,
            isOpen = true,
            productCount = 8,
            openHours = "07.00 - 21.00",
        ),
        Store(
            id = 2,
            name = "Warung Bu Tini",
            address = "Jl. Dago Asri No. 7, Bandung",
            distanceKm = 1.4,
            rating = 4.6,
            reviewCount = 89,
            isOpen = true,
            productCount = 12,
            openHours = "09.00 - 20.00",
        ),
        Store(
            id = 3,
            name = "Warkop Susu",
            address = "Jl. Sukajadi No. 45, Bandung",
            distanceKm = 2.1,
            rating = 4.4,
            reviewCount = 54,
            isOpen = false,
            productCount = 6,
            openHours = "10.00 - 23.00",
        ),
        Store(
            id = 4,
            name = "Dapur Nusantara",
            address = "Jl. Setiabudi No. 210, Bandung",
            distanceKm = 3.2,
            rating = 4.7,
            reviewCount = 203,
            isOpen = true,
            productCount = 15,
            openHours = "08.00 - 22.00",
        ),
    )

    fun byId(id: Long): Store? = list.firstOrNull { it.id == id }
}
