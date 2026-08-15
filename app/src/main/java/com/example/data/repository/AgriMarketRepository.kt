package com.example.data.repository

import com.example.data.local.AgriPriceDao
import com.example.data.local.FavoriteCommodityEntity
import com.example.data.local.MarketplaceListingEntity
import com.example.data.local.PriceAlertEntity
import com.example.data.local.PriceReportEntity
import com.example.data.model.*
import com.example.data.remote.GeminiAiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AgriMarketRepository(
    private val dao: AgriPriceDao,
    private val geminiService: GeminiAiService
) {

    // 1. Static Master Commodities List
    val commodities: List<Commodity> = listOf(
        // Cereals
        Commodity(
            id = "cereal_teff_white",
            nameEn = "White Teff (Magna)",
            nameAm = "ነጭ ጤፍ (ማግኛ)",
            nameOm = "Xaafoi Adii (Maangaa)",
            category = CommodityCategory.CEREALS,
            unit = "Quintal (100kg)",
            grade = "Grade 1 Super",
            basePrice = 10400.0,
            previousPrice = 9950.0,
            minPrice = 8800.0,
            maxPrice = 11200.0,
            supplyLevel = "Moderate",
            demandLevel = "Very High",
            primaryRegion = "East Gojjam / Shewa",
            seasonalPeak = "Jan - Mar",
            iconEmoji = "🌾",
            description = "Premium Ethiopian white staple grain, highly sought after in urban centers and export diaspora."
        ),
        Commodity(
            id = "cereal_teff_sergegna",
            nameEn = "Mixed Teff (Sergegna)",
            nameAm = "ሰርገኛ ጤፍ",
            nameOm = "Xaafoi Walmakaa",
            category = CommodityCategory.CEREALS,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 9100.0,
            previousPrice = 8900.0,
            minPrice = 8200.0,
            maxPrice = 9600.0,
            supplyLevel = "Balanced",
            demandLevel = "High",
            primaryRegion = "Oromia / Amhara",
            seasonalPeak = "Dec - Mar",
            iconEmoji = "🌾",
            description = "Richly nutritious mixed teff grain with balanced iron and mineral profile."
        ),
        Commodity(
            id = "cereal_wheat",
            nameEn = "Durum Wheat",
            nameAm = "የዳቦ / የዱረም ስንዴ",
            nameOm = "Qamadii Duriimii",
            category = CommodityCategory.CEREALS,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 5850.0,
            previousPrice = 6100.0,
            minPrice = 5200.0,
            maxPrice = 6400.0,
            supplyLevel = "High",
            demandLevel = "High",
            primaryRegion = "Bale / Arsi / West Shewa",
            seasonalPeak = "Nov - Feb",
            iconEmoji = "🌾",
            description = "High protein milling wheat harvested across the Arsi-Bale highlands."
        ),
        Commodity(
            id = "cereal_barley",
            nameEn = "Food Barley",
            nameAm = "የገብስ እህል",
            nameOm = "Garbuu Nyaataa",
            category = CommodityCategory.CEREALS,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 5400.0,
            previousPrice = 5300.0,
            minPrice = 4800.0,
            maxPrice = 5900.0,
            supplyLevel = "Balanced",
            demandLevel = "Moderate",
            primaryRegion = "North Shewa / Tigray",
            seasonalPeak = "Dec - Feb",
            iconEmoji = "🌾",
            description = "High-altitude staple crop widely used for Enjera and traditional Kinche porridge."
        ),
        Commodity(
            id = "cereal_maize",
            nameEn = "White Maize (Corn)",
            nameAm = "ነጭ በቆሎ",
            nameOm = "Boqqolloo Adii",
            category = CommodityCategory.CEREALS,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 3750.0,
            previousPrice = 3600.0,
            minPrice = 3200.0,
            maxPrice = 4300.0,
            supplyLevel = "High",
            demandLevel = "High",
            primaryRegion = "West Gojjam / Jimma / Wollega",
            seasonalPeak = "Oct - Jan",
            iconEmoji = "🌽",
            description = "Abundant grain used for household consumption and feed mills throughout Ethiopia."
        ),
        Commodity(
            id = "cereal_sorghum",
            nameEn = "Red Sorghum",
            nameAm = "ቀይ ማሽላ",
            nameOm = "Misingaa Diimaa",
            category = CommodityCategory.CEREALS,
            unit = "Quintal (100kg)",
            grade = "Grade 2",
            basePrice = 4600.0,
            previousPrice = 4750.0,
            minPrice = 4100.0,
            maxPrice = 5100.0,
            supplyLevel = "Moderate",
            demandLevel = "Moderate",
            primaryRegion = "Hararghe / South Wollo",
            seasonalPeak = "Nov - Jan",
            iconEmoji = "🌾",
            description = "Drought-resilient staple grain prominent in Eastern and Northern Ethiopia."
        ),

        // Pulses
        Commodity(
            id = "pulse_chickpeas",
            nameEn = "Kabuli Chickpeas",
            nameAm = "የካቡሊ ሽንብራ",
            nameOm = "Shimbiroo Kaabulii",
            category = CommodityCategory.PULSES,
            unit = "Quintal (100kg)",
            grade = "Export Grade A",
            basePrice = 8600.0,
            previousPrice = 8300.0,
            minPrice = 7800.0,
            maxPrice = 9400.0,
            supplyLevel = "Moderate",
            demandLevel = "High",
            primaryRegion = "Gondar / East Shewa",
            seasonalPeak = "Jan - Apr",
            iconEmoji = "🫘",
            description = "Large white chickpeas with strong export and domestic Shiro demand."
        ),
        Commodity(
            id = "pulse_lentils",
            nameEn = "Red Lentils",
            nameAm = "ቀይ ምስር",
            nameOm = "Misira Diimaa",
            category = CommodityCategory.PULSES,
            unit = "Quintal (100kg)",
            grade = "Grade 1 Split",
            basePrice = 12500.0,
            previousPrice = 12900.0,
            minPrice = 11200.0,
            maxPrice = 13800.0,
            supplyLevel = "Low",
            demandLevel = "Very High",
            primaryRegion = "South Wollo / North Shewa",
            seasonalPeak = "Dec - Feb",
            iconEmoji = "🫘",
            description = "Premium pulse crop essential for Ethiopian fasting Wot dishes."
        ),
        Commodity(
            id = "pulse_haricot_beans",
            nameEn = "White Haricot Beans",
            nameAm = "ነጭ ቦሎቄ",
            nameOm = "Boloqqee Adii",
            category = CommodityCategory.PULSES,
            unit = "Quintal (100kg)",
            grade = "ECX Grade 1",
            basePrice = 6400.0,
            previousPrice = 6200.0,
            minPrice = 5700.0,
            maxPrice = 7100.0,
            supplyLevel = "Balanced",
            demandLevel = "High",
            primaryRegion = "Rift Valley / Sidama",
            seasonalPeak = "Nov - Feb",
            iconEmoji = "🫘",
            description = "Major commercial cash pulse traded through Ethiopian Commodity Exchange."
        ),
        Commodity(
            id = "pulse_peas",
            nameEn = "Green Field Peas",
            nameAm = "አረንጓዴ አተር",
            nameOm = "Atara Magariisaa",
            category = CommodityCategory.PULSES,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 7200.0,
            previousPrice = 7000.0,
            minPrice = 6500.0,
            maxPrice = 7900.0,
            supplyLevel = "Balanced",
            demandLevel = "Moderate",
            primaryRegion = "West Gojjam / Arsi",
            seasonalPeak = "Dec - Mar",
            iconEmoji = "🫘",
            description = "Key legume for traditional Kik and Shiro preparations."
        ),

        // Oilseeds
        Commodity(
            id = "oilseed_sesame",
            nameEn = "Humera White Sesame",
            nameAm = "የሁመራ ነጭ ሰሊጥ",
            nameOm = "Saaliixa Adii Humaraa",
            category = CommodityCategory.OILSEEDS,
            unit = "Quintal (100kg)",
            grade = "Export Grade 1",
            basePrice = 18800.0,
            previousPrice = 17900.0,
            minPrice = 16500.0,
            maxPrice = 20500.0,
            supplyLevel = "Low",
            demandLevel = "Very High",
            primaryRegion = "Tigray / Amhara Lowlands",
            seasonalPeak = "Nov - Feb",
            iconEmoji = "🌱",
            description = "World renowned premium Ethiopian white sesame with superior sweet aroma."
        ),
        Commodity(
            id = "oilseed_niger",
            nameEn = "Niger Seed (Nug)",
            nameAm = "የኑግ ፍሬ",
            nameOm = "Nuugii",
            category = CommodityCategory.OILSEEDS,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 9800.0,
            previousPrice = 9600.0,
            minPrice = 8900.0,
            maxPrice = 10600.0,
            supplyLevel = "Moderate",
            demandLevel = "High",
            primaryRegion = "Gojjam / Gondar / Welega",
            seasonalPeak = "Dec - Mar",
            iconEmoji = "🌻",
            description = "Indigenous Ethiopian oilseed delivering the highest quality edible cooking oil."
        ),
        Commodity(
            id = "oilseed_soybean",
            nameEn = "Yellow Soybean",
            nameAm = "ቢጫ አኩሪ አተር",
            nameOm = "Soybiinii Keelloo",
            category = CommodityCategory.OILSEEDS,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 5200.0,
            previousPrice = 5400.0,
            minPrice = 4600.0,
            maxPrice = 5800.0,
            supplyLevel = "High",
            demandLevel = "High",
            primaryRegion = "Benishangul / Jimma",
            seasonalPeak = "Nov - Feb",
            iconEmoji = "🌱",
            description = "High-protein industrial oilseed with surging demand for domestic edible oil processors."
        ),
        Commodity(
            id = "oilseed_sunflower",
            nameEn = "Sunflower Seed",
            nameAm = "የሱፍ ፍሬ",
            nameOm = "Ija Sufa",
            category = CommodityCategory.OILSEEDS,
            unit = "Quintal (100kg)",
            grade = "Grade 1",
            basePrice = 8900.0,
            previousPrice = 8700.0,
            minPrice = 8100.0,
            maxPrice = 9600.0,
            supplyLevel = "Moderate",
            demandLevel = "Moderate",
            primaryRegion = "Central Highlands",
            seasonalPeak = "Dec - Mar",
            iconEmoji = "🌻",
            description = "Prized oil crop used for traditional fasting dishes (Fitfit) and premium edible oil."
        ),

        // Vegetables
        Commodity(
            id = "veg_onion",
            nameEn = "Red Onion (Habesha)",
            nameAm = "ቀይ ሽንኩርት (ሀበሻ)",
            nameOm = "Shunkurtii Diimaa",
            category = CommodityCategory.VEGETABLES,
            unit = "Kg",
            grade = "Grade 1 Fresh",
            basePrice = 64.0,
            previousPrice = 58.0,
            minPrice = 48.0,
            maxPrice = 78.0,
            supplyLevel = "Moderate",
            demandLevel = "Very High",
            primaryRegion = "Meki / Ziway / Koka",
            seasonalPeak = "Year-round (Irrigation)",
            iconEmoji = "🧅",
            description = "Everyday Ethiopian cooking essential sourced heavily from the Great Rift Valley."
        ),
        Commodity(
            id = "veg_tomato",
            nameEn = "Salad Tomato",
            nameAm = "የሰላጣ ቲማቲም",
            nameOm = "Timaatima Salaaxaa",
            category = CommodityCategory.VEGETABLES,
            unit = "Kg",
            grade = "Grade 1 Fresh",
            basePrice = 48.0,
            previousPrice = 56.0,
            minPrice = 35.0,
            maxPrice = 65.0,
            supplyLevel = "High",
            demandLevel = "High",
            primaryRegion = "Awash / Ziway / Hawassa",
            seasonalPeak = "Oct - May",
            iconEmoji = "🍅",
            description = "Freshly harvested tomatoes from rift valley drip irrigation schemes."
        ),
        Commodity(
            id = "veg_potato",
            nameEn = "Red/White Potato",
            nameAm = "የኢትዮጵያ ድንች",
            nameOm = "Dinnicha Itoophiyaa",
            category = CommodityCategory.VEGETABLES,
            unit = "Kg",
            grade = "Large Size",
            basePrice = 36.0,
            previousPrice = 34.0,
            minPrice = 28.0,
            maxPrice = 44.0,
            supplyLevel = "High",
            demandLevel = "Balanced",
            primaryRegion = "Jeldu / Shashamane / Gedo",
            seasonalPeak = "Aug - Nov",
            iconEmoji = "🥔",
            description = "Highland starch staple widely produced across West Shewa."
        ),
        Commodity(
            id = "veg_cabbage",
            nameEn = "Green Cabbage",
            nameAm = "ጥቅል ጎመን",
            nameOm = "Raafuu Maraa",
            category = CommodityCategory.VEGETABLES,
            unit = "Kg",
            grade = "Fresh Crisp",
            basePrice = 28.0,
            previousPrice = 30.0,
            minPrice = 20.0,
            maxPrice = 38.0,
            supplyLevel = "High",
            demandLevel = "Moderate",
            primaryRegion = "Holeta / Debre Birhan",
            seasonalPeak = "Year-round",
            iconEmoji = "🥬",
            description = "Crisp, highland leafy vegetable cultivated in surrounding urban green belts."
        ),
        Commodity(
            id = "veg_carrot",
            nameEn = "Sweet Orange Carrot",
            nameAm = "ካሮት",
            nameOm = "Kaarotii Mi'aawaa",
            category = CommodityCategory.VEGETABLES,
            unit = "Kg",
            grade = "Clean Washed",
            basePrice = 42.0,
            previousPrice = 40.0,
            minPrice = 32.0,
            maxPrice = 52.0,
            supplyLevel = "Moderate",
            demandLevel = "Balanced",
            primaryRegion = "Kombolcha / Alemaya",
            seasonalPeak = "Year-round",
            iconEmoji = "🥕",
            description = "Sweet high-carotene root vegetable grown extensively in Eastern Oromia."
        ),

        // Fruits
        Commodity(
            id = "fruit_banana",
            nameEn = "Cavendish Banana",
            nameAm = "የአርባ ምንጭ ሙዝ",
            nameOm = "Muuzii Arbaa Miincii",
            category = CommodityCategory.FRUITS,
            unit = "Kg",
            grade = "Grade 1 Sweet",
            basePrice = 45.0,
            previousPrice = 42.0,
            minPrice = 35.0,
            maxPrice = 55.0,
            supplyLevel = "Balanced",
            demandLevel = "High",
            primaryRegion = "Arba Minch / Gamo",
            seasonalPeak = "Year-round",
            iconEmoji = "🍌",
            description = "Famed sweet tropical bananas grown along Lake Chamo and Abaya valleys."
        ),
        Commodity(
            id = "fruit_mango",
            nameEn = "Fresh Mango",
            nameAm = "የአሶሳ ማንጎ",
            nameOm = "Maangoo Asosaa",
            category = CommodityCategory.FRUITS,
            unit = "Kg",
            grade = "Large Tree-Ripened",
            basePrice = 65.0,
            previousPrice = 75.0,
            minPrice = 50.0,
            maxPrice = 90.0,
            supplyLevel = "Moderate",
            demandLevel = "High",
            primaryRegion = "Assosa / Gambella / Awash",
            seasonalPeak = "Apr - Jul",
            iconEmoji = "🥭",
            description = "Juicy tropical mangoes shipped from Western lowlands."
        ),
        Commodity(
            id = "fruit_orange",
            nameEn = "Sweet Orange",
            nameAm = "የአዋሽ ብርቱካን",
            nameOm = "Burtukaana Awaash",
            category = CommodityCategory.FRUITS,
            unit = "Kg",
            grade = "Juicy Sweet",
            basePrice = 55.0,
            previousPrice = 52.0,
            minPrice = 42.0,
            maxPrice = 70.0,
            supplyLevel = "Balanced",
            demandLevel = "Moderate",
            primaryRegion = "Upper Awash Agro-Industry",
            seasonalPeak = "Jul - Oct",
            iconEmoji = "🍊",
            description = "Sweet citrus crop harvested in fertile river basin orchards."
        ),
        Commodity(
            id = "fruit_avocado",
            nameEn = "Hass Avocado",
            nameAm = "የሀስ አቮካዶ",
            nameOm = "Avokaadoo Haasi",
            category = CommodityCategory.FRUITS,
            unit = "Kg",
            grade = "Export Quality",
            basePrice = 78.0,
            previousPrice = 72.0,
            minPrice = 60.0,
            maxPrice = 95.0,
            supplyLevel = "Moderate",
            demandLevel = "Very High",
            primaryRegion = "Sidama / SNNPR / Jimma",
            seasonalPeak = "May - Sep",
            iconEmoji = "🥑",
            description = "High-oil buttery avocado gaining huge global export demand from Ethiopia."
        ),

        // Cash Crops
        Commodity(
            id = "cash_coffee_yirgacheffe",
            nameEn = "Yirgacheffe Coffee (Grade 1)",
            nameAm = "ይርጋጨፌ ታጠበ ቡና (ደረጃ 1)",
            nameOm = "Buna Yirgaacafee Qulqulluu",
            category = CommodityCategory.CASH_CROPS,
            unit = "Quintal (100kg)",
            grade = "Specialty Washed Grade 1",
            basePrice = 38500.0,
            previousPrice = 36800.0,
            minPrice = 34000.0,
            maxPrice = 42000.0,
            supplyLevel = "Low",
            demandLevel = "Extreme 🔥",
            primaryRegion = "Gedeo / Yirgacheffe",
            seasonalPeak = "Dec - Apr",
            iconEmoji = "☕",
            description = "World benchmark floral and citrus specialty Arabica coffee."
        ),
        Commodity(
            id = "cash_coffee_jimma",
            nameEn = "Jimma Sun-Dried Coffee",
            nameAm = "የጅማ ፀሐይ የደረቀ ቡና",
            nameOm = "Buna Jimmaa Aduun Goge",
            category = CommodityCategory.CASH_CROPS,
            unit = "Quintal (100kg)",
            grade = "Commercial Grade 4/5",
            basePrice = 24800.0,
            previousPrice = 24200.0,
            minPrice = 22000.0,
            maxPrice = 27500.0,
            supplyLevel = "High",
            demandLevel = "High",
            primaryRegion = "Jimma / Kaffa",
            seasonalPeak = "Nov - Mar",
            iconEmoji = "☕",
            description = "Rich bodied natural Arabica coffee originating from the birthplace of coffee."
        ),
        Commodity(
            id = "cash_chat",
            nameEn = "Harar Aweday Chat / Khat",
            nameAm = "የሀረር አወዳይ ጫት",
            nameOm = "Jimmata Awwadaay",
            category = CommodityCategory.CASH_CROPS,
            unit = "Kg",
            grade = "Fresh Urata Export",
            basePrice = 850.0,
            previousPrice = 920.0,
            minPrice = 600.0,
            maxPrice = 1200.0,
            supplyLevel = "Moderate",
            demandLevel = "High",
            primaryRegion = "East Hararghe / Aweday",
            seasonalPeak = "Year-round",
            iconEmoji = "🌿",
            description = "High-value perennial cash crop with massive daily trading volume in Aweday market."
        ),
        Commodity(
            id = "cash_cotton",
            nameEn = "Raw Ginned Cotton",
            nameAm = "ጥጥ (ያልተፈተለ)",
            nameOm = "Jirbii Qulqullina Qabu",
            category = CommodityCategory.CASH_CROPS,
            unit = "Quintal (100kg)",
            grade = "Medium Staple",
            basePrice = 14200.0,
            previousPrice = 13800.0,
            minPrice = 12500.0,
            maxPrice = 15600.0,
            supplyLevel = "Balanced",
            demandLevel = "High",
            primaryRegion = "Afar / Metema / Arba Minch",
            seasonalPeak = "Nov - Feb",
            iconEmoji = "☁️",
            description = "Vital raw material supporting Ethiopia's expanding textile industrial parks."
        )
    )

    // 2. Ethiopian Regional Markets List
    val markets: List<Market> = listOf(
        Market(
            id = "mkt_addis_ababa",
            nameEn = "Addis Ababa (Ehil Berenda / Mercato)",
            nameAm = "አዲስ አበባ (እህል በረንዳ / መርካቶ)",
            nameOm = "Finfinnee (Ehil Berenda / Markaatoo)",
            region = "Addis Ababa",
            zone = "Central Terminal",
            mainMarketplace = "Mercato Ehil Berenda",
            activeTraders = 1240,
            operatingDays = "Mon - Sat (24h wholesale)",
            latitude = 9.03,
            longitude = 38.74,
            isEcxHub = true
        ),
        Market(
            id = "mkt_adama",
            nameEn = "Adama (Wonji Road Grain Hub)",
            nameAm = "አዳማ (ወንጂ መንገድ የእህል ማዕከል)",
            nameOm = "Adaamaa (Gabaa Midhaanii)",
            region = "Oromia",
            zone = "East Shewa",
            mainMarketplace = "Wonji Road Market",
            activeTraders = 820,
            operatingDays = "Mon - Sat",
            latitude = 8.54,
            longitude = 39.27,
            isEcxHub = true
        ),
        Market(
            id = "mkt_bahir_dar",
            nameEn = "Bahir Dar (Abay Grain Market)",
            nameAm = "ባሕር ዳር (የዓባይ እህል ገበያ)",
            nameOm = "Bahir Daar (Gabaa Abbayyaa)",
            region = "Amhara",
            zone = "West Gojjam",
            mainMarketplace = "Abay Mado Market",
            activeTraders = 580,
            operatingDays = "Tue, Sat",
            latitude = 11.59,
            longitude = 37.39,
            isEcxHub = true
        ),
        Market(
            id = "mkt_hawassa",
            nameEn = "Hawassa (Tabor Agri Market)",
            nameAm = "ሐዋሳ (ታቦር የግብርና ገበያ)",
            nameOm = "Hawaasaa (Gabaa Taabor)",
            region = "Sidama",
            zone = "Hawassa City",
            mainMarketplace = "Mount Tabor Central Market",
            activeTraders = 640,
            operatingDays = "Mon, Thu, Sat",
            latitude = 7.05,
            longitude = 38.47,
            isEcxHub = true
        ),
        Market(
            id = "mkt_jimma",
            nameEn = "Jimma (Hirmata Central Market)",
            nameAm = "ጅማ (ሂርማታ ማዕከላዊ ገበያ)",
            nameOm = "Jimmaa (Gabaa Hirmata)",
            region = "Oromia",
            zone = "Jimma Zone",
            mainMarketplace = "Hirmata Commercial Hub",
            activeTraders = 750,
            operatingDays = "Daily",
            latitude = 7.67,
            longitude = 36.83,
            isEcxHub = true
        ),
        Market(
            id = "mkt_dire_dawa",
            nameEn = "Dire Dawa (Taiwan & Ashawa Market)",
            nameAm = "ድሬዳዋ (ታይዋን እና አሻዋ ገበያ)",
            nameOm = "Dirre Dhawaa (Gabaa Ashaawaa)",
            region = "Dire Dawa",
            zone = "Eastern Gateway",
            mainMarketplace = "Ashawa Commodity Hub",
            activeTraders = 690,
            operatingDays = "Daily",
            latitude = 9.59,
            longitude = 41.86,
            isEcxHub = true
        ),
        Market(
            id = "mkt_harar",
            nameEn = "Harar (Artegna Market)",
            nameAm = "ሐረር (አርተኛ ገበያ)",
            nameOm = "Harar (Gabaa Artegna)",
            region = "Harari",
            zone = "Historic Harar",
            mainMarketplace = "Artegna Gate",
            activeTraders = 390,
            operatingDays = "Mon, Thu, Sat",
            latitude = 9.31,
            longitude = 42.12,
            isEcxHub = false
        ),
        Market(
            id = "mkt_haramaya",
            nameEn = "Haramaya / Aweday Market",
            nameAm = "ሐረማያ / አወዳይ ገበያ",
            nameOm = "Haramayaa / Awwadaay",
            region = "Oromia",
            zone = "East Hararghe",
            mainMarketplace = "Aweday 24/7 Agro-Market",
            activeTraders = 920,
            operatingDays = "24 Hours Daily",
            latitude = 9.38,
            longitude = 42.01,
            isEcxHub = false
        ),
        Market(
            id = "mkt_shashemene",
            nameEn = "Shashemene (Awasho Agri Hub)",
            nameAm = "ሻሸመኔ (አዋሾ የግብርና ማዕከል)",
            nameOm = "Shashamannee (Gabaa Awaashoo)",
            region = "Oromia",
            zone = "West Arsi",
            mainMarketplace = "Awasho Crossroad Market",
            activeTraders = 880,
            operatingDays = "Daily",
            latitude = 7.20,
            longitude = 38.60,
            isEcxHub = true
        ),
        Market(
            id = "mkt_nekemte",
            nameEn = "Nekemte (Bake Jama Market)",
            nameAm = "ነቀምቴ (ባቄ ጃማ ገበያ)",
            nameOm = "Naqamtee (Gabaa Baaqee Jaamaa)",
            region = "Oromia",
            zone = "East Welega",
            mainMarketplace = "Bake Jama Commercial Area",
            activeTraders = 460,
            operatingDays = "Wed, Sat",
            latitude = 9.08,
            longitude = 36.54,
            isEcxHub = true
        ),
        Market(
            id = "mkt_gondar",
            nameEn = "Gondar (Arada Central Market)",
            nameAm = "ጎንደር (አራዳ ማዕከላዊ ገበያ)",
            nameOm = "Gondar (Gabaa Araadaa)",
            region = "Amhara",
            zone = "Central Gondar",
            mainMarketplace = "Arada Grain Terminal",
            activeTraders = 510,
            operatingDays = "Mon, Sat",
            latitude = 12.60,
            longitude = 37.46,
            isEcxHub = true
        ),
        Market(
            id = "mkt_mekelle",
            nameEn = "Mekelle (Kedamay Weyane Market)",
            nameAm = "መቀሌ (ቀዳማይ ወያነ ገበያ)",
            nameOm = "Maqalee (Gabaa Qadaamaay)",
            region = "Tigray",
            zone = "Mekelle Zone",
            mainMarketplace = "Kedamay Weyane Grain Court",
            activeTraders = 630,
            operatingDays = "Mon - Sat",
            latitude = 13.50,
            longitude = 39.47,
            isEcxHub = true
        )
    )

    // 3. Market Price Comparison Records
    fun getMarketPricesForCommodity(commodityId: String): List<MarketPriceRecord> {
        val commodity = commodities.find { it.id == commodityId } ?: commodities.first()
        val base = commodity.basePrice

        return markets.map { market ->
            val variance = when (market.id) {
                "mkt_addis_ababa" -> 1.08 // Capital city premium
                "mkt_adama" -> 0.98 // Producer hub
                "mkt_bahir_dar" -> 0.94 // Grain belt source
                "mkt_hawassa" -> 1.02
                "mkt_jimma" -> if (commodity.category == CommodityCategory.CASH_CROPS) 0.92 else 0.96
                "mkt_dire_dawa" -> 1.06 // Consumption terminal
                "mkt_harar" -> 1.05
                "mkt_haramaya" -> 1.04
                "mkt_shashemene" -> 0.97 // Rift Valley transit
                "mkt_nekemte" -> 0.93 // Western producer
                "mkt_gondar" -> 0.95
                "mkt_mekelle" -> 1.07
                else -> 1.0
            }

            val price = Math.round(base * variance * 10.0) / 10.0
            val prevPrice = Math.round(price * 0.97 * 10.0) / 10.0
            val supply = if (variance < 0.96) "High" else if (variance > 1.05) "Low" else "Normal"
            val demand = if (variance > 1.03) "High" else "Normal"

            MarketPriceRecord(
                id = "${commodity.id}_${market.id}",
                commodityId = commodity.id,
                marketId = market.id,
                marketNameEn = market.nameEn,
                region = market.region,
                pricePerQuintal = price,
                previousPrice = prevPrice,
                supplyLevel = supply,
                demandLevel = demand,
                grade = commodity.grade,
                dateUpdated = "Today 08:30 AM",
                isVerified = true,
                enumeratorName = "MoA / ECX Enumerator",
                transportCostToCapital = when (market.id) {
                    "mkt_addis_ababa" -> 0.0
                    "mkt_adama" -> 90.0
                    "mkt_shashemene" -> 180.0
                    "mkt_hawassa" -> 220.0
                    "mkt_bahir_dar" -> 320.0
                    "mkt_jimma" -> 260.0
                    "mkt_nekemte" -> 240.0
                    "mkt_gondar" -> 420.0
                    "mkt_dire_dawa" -> 340.0
                    "mkt_mekelle" -> 480.0
                    else -> 200.0
                }
            )
        }
    }

    // 4. Historical Sparkline Generator
    fun getHistoricalPrices(commodityId: String, range: String = "7d"): List<HistoricalPricePoint> {
        val commodity = commodities.find { it.id == commodityId } ?: commodities.first()
        val base = commodity.basePrice

        return when (range) {
            "7d" -> listOf(
                HistoricalPricePoint("Mon", base * 0.96, 1240),
                HistoricalPricePoint("Tue", base * 0.97, 1310),
                HistoricalPricePoint("Wed", base * 0.985, 1180),
                HistoricalPricePoint("Thu", base * 0.975, 1420),
                HistoricalPricePoint("Fri", base * 0.99, 1600),
                HistoricalPricePoint("Sat", base * 1.01, 1850),
                HistoricalPricePoint("Today", base, 1720)
            )
            "30d" -> listOf(
                HistoricalPricePoint("W1", base * 0.91, 5600),
                HistoricalPricePoint("W2", base * 0.93, 6200),
                HistoricalPricePoint("W3", base * 0.97, 7100),
                HistoricalPricePoint("W4", base, 7800)
            )
            else -> listOf(
                HistoricalPricePoint("Sep", base * 0.82, 18000),
                HistoricalPricePoint("Nov", base * 0.88, 22000),
                HistoricalPricePoint("Jan", base * 0.94, 29000),
                HistoricalPricePoint("Mar", base * 1.05, 34000),
                HistoricalPricePoint("May", base * 0.98, 24000),
                HistoricalPricePoint("Jul", base * 1.02, 28000),
                HistoricalPricePoint("Aug", base, 31000)
            )
        }
    }

    // 5. Pre-calculated AI Prediction with Gemini Backup
    fun getAiPrediction(commodityId: String): AiMarketPrediction {
        val commodity = commodities.find { it.id == commodityId } ?: commodities.first()
        val base = commodity.basePrice

        return when (commodity.category) {
            CommodityCategory.CEREALS -> AiMarketPrediction(
                commodityId = commodity.id,
                commodityName = commodity.nameEn,
                currentAvgPrice = base,
                predictedPrice7Days = Math.round(base * 1.035 * 10.0) / 10.0,
                predictedPrice30Days = Math.round(base * 1.08 * 10.0) / 10.0,
                trendDirection = "UP",
                confidencePercent = 89,
                keyFactors = listOf(
                    "High urban holiday consumption surge",
                    "Lower farm-gate arrivals from Gojjam belt",
                    "Transport diesel fuel adjustment (+4%)"
                ),
                bestMarketToSell = "Addis Ababa (Ehil Berenda)",
                bestSellingPrice = Math.round(base * 1.08).toDouble(),
                transportArbitrageProfit = Math.round(base * 0.08 - 120.0).toDouble(),
                seasonalAdvice = "Holding stock for 2-3 weeks will maximize returns before new regional arrivals."
            )
            CommodityCategory.CASH_CROPS -> AiMarketPrediction(
                commodityId = commodity.id,
                commodityName = commodity.nameEn,
                currentAvgPrice = base,
                predictedPrice7Days = Math.round(base * 1.02 * 10.0) / 10.0,
                predictedPrice30Days = Math.round(base * 1.06 * 10.0) / 10.0,
                trendDirection = "UP",
                confidencePercent = 94,
                keyFactors = listOf(
                    "Strong international arabica export differentials",
                    "ECX warehouse stock quality grade premiums",
                    "Direct exporter sourcing programs"
                ),
                bestMarketToSell = "ECX Central Terminal / Addis Ababa",
                bestSellingPrice = Math.round(base * 1.06).toDouble(),
                transportArbitrageProfit = 2200.0,
                seasonalAdvice = "Prime export washed grades command highest margins currently."
            )
            CommodityCategory.VEGETABLES -> AiMarketPrediction(
                commodityId = commodity.id,
                commodityName = commodity.nameEn,
                currentAvgPrice = base,
                predictedPrice7Days = Math.round(base * 0.94 * 10.0) / 10.0,
                predictedPrice30Days = Math.round(base * 0.91 * 10.0) / 10.0,
                trendDirection = "DOWN",
                confidencePercent = 82,
                keyFactors = listOf(
                    "Rift valley irrigation bumper harvest",
                    "High perishability in warm weather",
                    "Heavy market supply influx in Adama & Mercato"
                ),
                bestMarketToSell = "Dire Dawa / Eastern Corridor",
                bestSellingPrice = Math.round(base * 1.15).toDouble(),
                transportArbitrageProfit = 14.0,
                seasonalAdvice = "Sell immediately upon harvest to avoid post-harvest spoilage discounts."
            )
            else -> AiMarketPrediction(
                commodityId = commodity.id,
                commodityName = commodity.nameEn,
                currentAvgPrice = base,
                predictedPrice7Days = Math.round(base * 1.01 * 10.0) / 10.0,
                predictedPrice30Days = Math.round(base * 1.04 * 10.0) / 10.0,
                trendDirection = "STABLE",
                confidencePercent = 85,
                keyFactors = listOf(
                    "Balanced industrial demand from oil and milling factories",
                    "Steady regional cooperative collection rates"
                ),
                bestMarketToSell = "Addis Ababa / Adama",
                bestSellingPrice = Math.round(base * 1.05).toDouble(),
                transportArbitrageProfit = Math.round(base * 0.05 - 100.0).toDouble(),
                seasonalAdvice = "Current price levels offer balanced margins above average production costs."
            )
        }
    }

    // 6. Gemini Dynamic Live Advisory
    suspend fun queryGeminiAdvisor(prompt: String, language: AppLanguage, context: String = ""): String {
        return geminiService.getMarketAdvice(prompt, language, context)
    }

    // 7. Seed Initial Marketplace Listings
    val sampleListings = listOf(
        MarketplaceListingEntity(
            id = 1,
            sellerName = "Girma Alemayehu (Galata Farmers Coop)",
            sellerRole = "Farmer Cooperative",
            commodityId = "cereal_teff_white",
            commodityName = "White Teff Magna (150 Quintals)",
            quantityQuintals = 150.0,
            pricePerQuintal = 9800.0,
            marketLocation = "Ada'a / Bishoftu",
            region = "Oromia",
            contactPhone = "+251911234567",
            acceptedPayments = "Telebirr,CBE,Awash",
            isVerified = true,
            notes = "Direct harvest from Ada'a fertile plains. Machine cleaned, no stones, purity guaranteed.",
            createdAt = System.currentTimeMillis() - 3600000 * 4
        ),
        MarketplaceListingEntity(
            id = 2,
            sellerName = "Bekele Tadesse (Bale Grains)",
            sellerRole = "Commercial Farmer",
            commodityId = "cereal_wheat",
            commodityName = "High Grade Durum Wheat (300 Quintals)",
            quantityQuintals = 300.0,
            pricePerQuintal = 5650.0,
            marketLocation = "Robe / Bale",
            region = "Oromia",
            contactPhone = "+251912345678",
            acceptedPayments = "CBE,Telebirr",
            isVerified = true,
            notes = "Suitable for large flour mills and pasta producers. Moisture level 11.5%.",
            createdAt = System.currentTimeMillis() - 3600000 * 12
        ),
        MarketplaceListingEntity(
            id = 3,
            sellerName = "Aster Mulugeta (Ziway Agro Farm)",
            sellerRole = "Irrigation Grower",
            commodityId = "veg_onion",
            commodityName = "Fresh Red Onion Habesha (80 Quintals)",
            quantityQuintals = 80.0,
            pricePerQuintal = 5800.0, // 58 ETB/kg
            marketLocation = "Ziway / Batu",
            region = "Oromia",
            contactPhone = "+251913456789",
            acceptedPayments = "Telebirr,eBirr,Awash",
            isVerified = true,
            notes = "Freshly pulled from fields. Graded by size in 50kg mesh bags.",
            createdAt = System.currentTimeMillis() - 3600000 * 20
        ),
        MarketplaceListingEntity(
            id = 4,
            sellerName = "Abdurahman Ahmed (Harar Aweday Exporters)",
            sellerRole = "Licensed Trader",
            commodityId = "oilseed_sesame",
            commodityName = "Humera White Sesame (90 Quintals)",
            quantityQuintals = 90.0,
            pricePerQuintal = 18200.0,
            marketLocation = "Dire Dawa Dry Port",
            region = "Dire Dawa",
            contactPhone = "+251914567890",
            acceptedPayments = "CBE,Awash,Telebirr",
            isVerified = true,
            notes = "Export certified grade 1 white sesame, ECX warehouse receipt available.",
            createdAt = System.currentTimeMillis() - 3600000 * 28
        ),
        MarketplaceListingEntity(
            id = 5,
            sellerName = "Tsegaye Wolde (Gedeo Coffee Union)",
            sellerRole = "Cooperative Union",
            commodityId = "cash_coffee_yirgacheffe",
            commodityName = "Yirgacheffe Washed Grade 1 (50 Bags)",
            quantityQuintals = 50.0,
            pricePerQuintal = 37900.0,
            marketLocation = "Dilla / Yirgacheffe",
            region = "SNNPR / Sidama",
            contactPhone = "+251915678901",
            acceptedPayments = "CBE,Awash,Telebirr,M-Pesa",
            isVerified = true,
            notes = "Cup score 88.5 with Jasmine and bergamot floral notes. Fair trade certified.",
            createdAt = System.currentTimeMillis() - 3600000 * 36
        )
    )

    // 8. Room Data Flows
    val allFavorites: Flow<List<String>> = dao.getAllFavorites().map { list -> list.map { it.commodityId } }
    val allAlerts: Flow<List<PriceAlertEntity>> = dao.getAllAlerts()
    val allListings: Flow<List<MarketplaceListingEntity>> = dao.getAllListings()
    val allCustomPriceReports: Flow<List<PriceReportEntity>> = dao.getAllPriceReports()

    suspend fun toggleFavorite(commodityId: String, isCurrentlyFav: Boolean) {
        if (isCurrentlyFav) {
            dao.deleteFavorite(commodityId)
        } else {
            dao.insertFavorite(FavoriteCommodityEntity(commodityId))
        }
    }

    suspend fun addPriceAlert(alert: PriceAlertEntity) = dao.insertAlert(alert)
    suspend fun deletePriceAlert(alert: PriceAlertEntity) = dao.deleteAlert(alert)
    suspend fun togglePriceAlert(id: Long, isActive: Boolean) = dao.toggleAlert(id, isActive)

    suspend fun createMarketplaceListing(listing: MarketplaceListingEntity) = dao.insertListing(listing)
    suspend fun deleteMarketplaceListing(listing: MarketplaceListingEntity) = dao.deleteListing(listing)

    suspend fun submitPriceReport(report: PriceReportEntity) = dao.insertPriceReport(report)
    suspend fun verifyPriceReport(id: Long, isVerified: Boolean) = dao.updateReportVerification(id, isVerified)
}
