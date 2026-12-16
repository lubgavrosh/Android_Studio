package com.example.travelmate.data.repository

import com.example.travelmate.data.model.Category
import com.example.travelmate.data.model.Destination

object DestinationRepository {

    private fun place(
        id: Int,
        name: String,
        country: String,
        category: String,
        price: Int,
        rating: Double,
        hours: Int,
        description: String
    ): Destination {
        val cat = Category.entries.firstOrNull {
            it.name == category
        } ?: Category.entries.first()

        return Destination(
            id = id,
            name = name,
            country = country,
            category = cat,
            price = price,
            rating = rating,
            durationHours = hours,
            description = description,
            imageName = "foto$id",
            tags = setOf(name, country, cat.label)
        )
    }

    fun getDestinations(): List<Destination> {
        return listOf(
            place(1, "Morskie Oko", "Polska",
                "MOUNTAINS", 150, 4.9, 6,
                "Malownicze jezioro położone w Tatrach."),
            place(2, "Kraków", "Polska",
                "CITY", 350, 4.8, 8,
                "Historyczne miasto z pięknym Starym Miastem."),
            place(3, "Zakopane", "Polska",
                "MOUNTAINS", 450, 4.7, 10,
                "Popularny ośrodek turystyczny w Tatrach."),
            place(4, "Kopalnia soli w Wieliczce", "Polska",
                "CULTURE", 500, 4.8, 5,
                "Zabytkowa kopalnia soli wpisana na listę UNESCO."),
            place(5, "Sopot", "Polska",
                "BEACH", 600, 4.5, 12,
                "Nadmorski kurort ze słynnym drewnianym molo."),
            place(6, "Wrocław", "Polska",
                "CITY", 650, 4.7, 10,
                "Miasto mostów i krasnali z urokliwym Rynkiem."),
            place(7, "Puszcza Białowieska", "Polska",
                "NATURE", 700, 4.6, 12,
                "Ostatni nizinny las pierwotny w Europie i dom żubrów."),
            place(8, "Praga", "Czechy",
                "CITY", 900, 4.8, 16,
                "Stolica Czech z Mostem Karola i Zamkiem Praskim."),
            place(9, "Budapeszt", "Węgry",
                "CITY", 1100, 4.7, 18,
                "Miasto term, mostów i panoramy nad Dunajem."),
            place(10, "Wiedeń", "Austria",
                "CULTURE", 1300, 4.8, 18,
                "Cesarskie pałace, muzea i kawiarnie z tradycją."),
            place(11, "Dubrownik", "Chorwacja",
                "BEACH", 1400, 4.8, 20,
                "Perła Adriatyku otoczona średniowiecznymi murami."),
            place(12, "Split", "Chorwacja",
                "BEACH", 1500, 4.6, 16,
                "Nadmorskie miasto z Pałacem Dioklecjana."),
            place(13, "Rzym", "Włochy",
                "CULTURE", 1600, 4.8, 24,
                "Koloseum, Forum Romanum i Watykan w jednym mieście."),
            place(14, "Barcelona", "Hiszpania",
                "CITY", 1700, 4.7, 24,
                "Architektura Gaudiego, tapas i plaże w centrum miasta."),
            place(15, "Wenecja", "Włochy",
                "CULTURE", 1800, 4.6, 14,
                "Miasto na wodzie z kanałami i gondolami."),
            place(16, "Santorini", "Grecja",
                "BEACH", 1900, 4.9, 20,
                "Białe domy, błękitne kopuły i spektakularne zachody słońca."),
            place(17, "Ateny", "Grecja",
                "CULTURE", 2000, 4.6, 20,
                "Akropol i kolebka europejskiej cywilizacji."),
            place(18, "Paryż", "Francja",
                "CITY", 2100, 4.8, 28,
                "Wieża Eiffla, Luwr i urokliwe bulwary nad Sekwaną."),
            place(19, "Lizbona", "Portugalia",
                "CITY", 2200, 4.7, 22,
                "Pagórkowate miasto z żółtymi tramwajami i widokami na Tag."),
            place(20, "Madera", "Portugalia",
                "NATURE", 2300, 4.8, 24,
                "Wyspa wiecznej wiosny z lewadami i klifami."),
            place(21, "Fiordy Norwegii", "Norwegia",
                "NATURE", 2400, 4.9, 30,
                "Strome klify, wodospady i krystalicznie czysta woda."),
            place(22, "Interlaken", "Szwajcaria",
                "MOUNTAINS", 2500, 4.8, 24,
                "Baza wypadowa w Alpy Berneńskie między dwoma jeziorami."),
            place(23, "Złoty Krąg", "Islandia",
                "NATURE", 2550, 4.9, 28,
                "Gejzery, wodospad Gullfoss i park narodowy Thingvellir."),
            place(24, "Londyn", "Wielka Brytania",
                "CITY", 2600, 4.8, 30,
                "Słynne zabytki i atrakcje turystyczne."),
            place(25, "Zermatt", "Szwajcaria",
                "MOUNTAINS", 2900, 4.9, 30,
                "Alpejska miejscowość u stóp Matterhornu.")
        )
    }
}
