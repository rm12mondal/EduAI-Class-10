package com.example.data.map

import com.example.model.MapBoardDomain
import com.example.model.MapPointingLocation
import com.example.model.MapSymbolType

/**
 * Complete 100 Authentic WBBSE Class 10 (Madhyamik) Map Pointing Locations:
 * - Geography (ভূগোল — ১০ নম্বর): 65 Board-Verified Locations
 * - History (ইতিহাস — ৪ নম্বর): 35 Board-Verified Locations
 *
 * Normalized coordinates (normX, normY in 0f..1f) are calibrated to the custom India outline
 * rendered in InteractiveMapBoardScreen (lat ~ 8°N..37°N mapped to y ~ 0.94..0.06,
 * lon ~ 68°E..97°E mapped to x ~ 0.08..0.94).
 */
object MapPointingBank {

    val allLocations: List<MapPointingLocation> = geographyLocations() + historyLocations()

    fun getByDomain(domain: MapBoardDomain): List<MapPointingLocation> =
        allLocations.filter { it.domain == domain }

    private fun geographyLocations(): List<MapPointingLocation> = listOf(
        MapPointingLocation(
            id = "geo_karakoram", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কারাকোরাম পর্বত ও গডউইন অস্টিন (K2)", nameEn = "Karakoram / K2",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.34f, normY = 0.11f,
            regionHintBn = "উত্তরতম লাদাখ-জম্মু কাশ্মীর সীমান্ত",
            boardTipBn = "বাদামি ত্রিভুজ (▲) দিয়ে শৃঙ্গ K2 এবং বাঁকানো রেখা দিয়ে কারাকোরাম শ্রেণী দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_pamir", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "পামীর গ্রন্থি (পামীর Knot)", nameEn = "Pamir Knot",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.28f, normY = 0.08f,
            regionHintBn = "ভারতের উত্তর-পশ্চিমে বিশ্ব ছাদ উচ্চভূমি",
            boardTipBn = "লাদাখের ঠিক উত্তর-পশ্চিমে পর্বত সংযোগস্থল।"
        ),
        MapPointingLocation(
            id = "geo_zojila", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "যোজিলা পাস (Zoji La)", nameEn = "Zoji La Pass",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.33f, normY = 0.15f,
            regionHintBn = "কাশ্মীর উপত্যকা ও লাদাখের সংযোগকারী গিরিপথ",
            boardTipBn = "পাহাড়ের মাঝে ক্রশ বা পাস চিহ্ন দিয়ে চিহ্নিত করবে।"
        ),
        MapPointingLocation(
            id = "geo_shipkila", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "শিপকি লা গিরিপথ", nameEn = "Shipki La Pass",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.36f, normY = 0.20f,
            regionHintBn = "হিমাচল প্রদেশ ও তিব্বত সীমান্ত",
            boardTipBn = "শতদ্রু নদীর প্রবেশের পথ বরাবর।"
        ),
        MapPointingLocation(
            id = "geo_nathula", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "নাথু লা গিরিপথ", nameEn = "Nathu La Pass",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.77f, normY = 0.35f,
            regionHintBn = "সিকিম ও ভারত-চীন সীমান্ত",
            boardTipBn = "সিকিমের পূর্ব সীমান্তে বিশেষ ঐতিহাসিক গিরিপথ।"
        ),
        MapPointingLocation(
            id = "geo_everest", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মাউন্ট এভারেস্ট (সংলগ্ন হিমালয়)", nameEn = "Mount Everest Region",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.73f, normY = 0.31f,
            regionHintBn = "নেপাল-তিব্বত সীমান্ত",
            boardTipBn = "সর্বোচ্চ শৃঙ্গ ত্রিভুজ চিহ্ন দিয়ে নির্দেশ করবে।"
        ),
        MapPointingLocation(
            id = "geo_kanchenjunga", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কাঞ্চনজঙ্ঘা পর্বতশৃঙ্গ", nameEn = "Kanchenjunga",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.75f, normY = 0.33f,
            regionHintBn = "সিকিম ও নেপাল সীমান্ত",
            boardTipBn = "ভারতের উচ্চতম শৃঙ্গ (সিকিম অংশে) ত্রিভুজ দিয়ে দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_nandadevi", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "নন্দাদেবী পর্বতশৃঙ্গ", nameEn = "Nanda Devi",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.39f, normY = 0.22f,
            regionHintBn = "উত্তরাখণ্ড হিমালয়",
            boardTipBn = "উত্তরাখণ্ডের উচ্চতম শৃঙ্গ।"
        ),
        MapPointingLocation(
            id = "geo_shivalik", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "শিবালিক পর্বতশ্রেণি", nameEn = "Shivalik Range",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.42f, normY = 0.25f,
            regionHintBn = "হিমালয়ের দক্ষিণতম পাদদেশ (উত্তরাখণ্ড-হিমাচল)",
            boardTipBn = "হিমালয়ের সবচেয়ে বাইরের/নিচের ধাপ বরাবর ঢেউখেলানো রেখায় দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_aravalli", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "আরাবল্লী পর্বত", nameEn = "Aravalli Range",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.28f, normY = 0.41f,
            regionHintBn = "রাজস্থান থেকে দিল্লি অভিমুখে তির্যক প্রাচীন ভঙ্গিল পর্বত",
            boardTipBn = "দক্ষিণ-পশ্চিম থেকে উত্তর-পূর্বে রাজস্থানের মাঝ বরাবর চিহ্নিত করবে।"
        ),
        MapPointingLocation(
            id = "geo_vindhya", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "বিন্ধ্য পর্বত", nameEn = "Vindhya Range",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.38f, normY = 0.50f,
            regionHintBn = "মধ্যপ্রদেশে নর্মদা নদীর ঠিক উত্তর তীর বরাবর",
            boardTipBn = "নর্মদা নদীর ঠিক ওপরে অনুভূমিক পর্বত চিহ্ন বসাবে।"
        ),
        MapPointingLocation(
            id = "geo_satpura", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "সাতপুরা স্তূপ পর্বত", nameEn = "Satpura Range",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.37f, normY = 0.55f,
            regionHintBn = "নর্মদা ও তাপ্তি নদীর মধ্যবর্তী স্তূপ পর্বত",
            boardTipBn = "নর্মদার নিচে এবং তাপ্তির ওপরে সাতপুরা দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_nilgiri", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "নীলগিরি পর্বত (দোদাবেতা)", nameEn = "Nilgiri Hills",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.36f, normY = 0.83f,
            regionHintBn = "পশ্চিমঘাট ও পূর্বঘাট পর্বতের মিলনস্থল (তামিলনাড়ু-কেরল)",
            boardTipBn = "দক্ষিণ ভারতে পশ্চিমঘাট ও পূর্বঘাটের সংযোগস্থলে ত্রিভুজ চিহ্ন দেবে।"
        ),
        MapPointingLocation(
            id = "geo_anaimudi", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "আনাইমুদি (দক্ষিণ ভারতের উচ্চতম শৃঙ্গ)", nameEn = "Anaimudi Peak",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.34f, normY = 0.86f,
            regionHintBn = "কেরলের আনামালাই পাহাড়",
            boardTipBn = "দক্ষিণ ভারতের সর্বোচ্চ শৃঙ্গ ত্রিভুজ দিয়ে দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_cardamom", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "এলাচি পাহাড় (কার্ডামম হিলস)", nameEn = "Cardamom Hills",
            symbolType = MapSymbolType.MOUNTAIN, normX = 0.35f, normY = 0.89f,
            regionHintBn = "ভারতের দক্ষিণতম পর্বতশ্রেণি (কেরল-তামিলনাড়ু)",
            boardTipBn = "ভারতের একদম দক্ষিণের পাহাড়ি অঞ্চল।"
        ),
        MapPointingLocation(
            id = "geo_chotanagpur", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "ছোটনাগপুর মালভূমি", nameEn = "Chota Nagpur Plateau",
            symbolType = MapSymbolType.REGION, normX = 0.63f, normY = 0.50f,
            regionHintBn = "ঝাড়খণ্ড ও পশ্চিমবঙ্গের পশ্চিমাংশ (খনিজ ভাণ্ডার)",
            boardTipBn = "শেডিং করে এবং সূচক বক্সে (Index) মালভূমি দেখিয়ে নাম লিখবে।"
        ),
        MapPointingLocation(
            id = "geo_malwa", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মালব মালভূমি", nameEn = "Malwa Plateau",
            symbolType = MapSymbolType.REGION, normX = 0.31f, normY = 0.47f,
            regionHintBn = "মধ্যপ্রদেশ ও রাজস্থান সীমান্ত অঞ্চল",
            boardTipBn = "আরাবল্লী ও বিন্ধ্য পর্বতের মধ্যবর্তী ত্রিভুজাকার মালভূমি।"
        ),
        MapPointingLocation(
            id = "geo_deccan", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "দাক্ষিণাত্য লাভা মালভূমি", nameEn = "Deccan Plateau",
            symbolType = MapSymbolType.REGION, normX = 0.39f, normY = 0.65f,
            regionHintBn = "মহারাষ্ট্র, কর্ণাটক ও তেলেঙ্গানা জুুড়ে বিস্তৃত বেসল্ট শিলা",
            boardTipBn = "দ্বীপকல்ப ভারতের মধ্যভাগের বিস্তীর্ণ অংশ জুড়ে শেডিং।"
        ),
        MapPointingLocation(
            id = "geo_meghalaya", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মেঘালয় মালভূমি (গারো-খাসি-জয়ন্তিয়া)", nameEn = "Meghalaya Plateau",
            symbolType = MapSymbolType.REGION, normX = 0.81f, normY = 0.41f,
            regionHintBn = "অসমের দক্ষিণে উত্তর-পূর্ব ভারতের মেঘালয় রাজ্য",
            boardTipBn = "বাংলাদেশের উত্তর সীমান্তের ঠিক ওপরে চিহ্নিত করবে।"
        ),
        MapPointingLocation(
            id = "geo_gangotri", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "গঙ্গোত্রী হিমবাহ", nameEn = "Gangotri Glacier",
            symbolType = MapSymbolType.REGION, normX = 0.40f, normY = 0.23f,
            regionHintBn = "উত্তরাখণ্ডে গঙ্গার উৎসস্থল",
            boardTipBn = "গঙ্গা নদীর উৎপত্তির হিমবাহ অঞ্চল।"
        ),
        MapPointingLocation(
            id = "geo_ganga", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "গঙ্গা নদী", nameEn = "Ganga River",
            symbolType = MapSymbolType.RIVER, normX = 0.55f, normY = 0.39f,
            regionHintBn = "উত্তরাখণ্ড → উত্তরপ্রদেশ → বিহার → পশ্চিমবঙ্গ হয়ে বঙ্গোপসাগর",
            boardTipBn = "নীল প্রবাহরেখা এঁকে প্রবাহের দিক তীরচিহ্ন দিয়ে দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_brahmaputra", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "ব্রহ্মপুত্র নদী", nameEn = "Brahmaputra River",
            symbolType = MapSymbolType.RIVER, normX = 0.85f, normY = 0.36f,
            regionHintBn = "অরুণাচল ও অসম উপত্যকা দিয়ে প্রবাহিত নদ",
            boardTipBn = "উত্তর-পূর্ব ভারতে পূর্ব থেকে পশ্চিমে প্রবাহিত হয়ে দক্ষিণে বাঁক নেওয়া রেখা দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_yamuna", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "যমুনা নদী (গঙ্গার প্রধান উপনদী)", nameEn = "Yamuna River",
            symbolType = MapSymbolType.RIVER, normX = 0.43f, normY = 0.34f,
            regionHintBn = "যমুনোত্রী থেকে এলাহাবাদে গঙ্গার সঙ্গে সঙ্গম",
            boardTipBn = "গঙ্গার সমান্তরালে প্রবাহিত হয়ে প্রয়াগরাজে মিলিত হয়েছে।"
        ),
        MapPointingLocation(
            id = "geo_narmada", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "নর্মদা নদী (পশ্চিমবাহিনী)", nameEn = "Narmada River",
            symbolType = MapSymbolType.RIVER, normX = 0.35f, normY = 0.53f,
            regionHintBn = "অমরকণ্টক থেকে খাম্বাত উপসাগর (আরব সাগর)",
            boardTipBn = "পশ্চিমদিকে তীরচিহ্ন দিয়ে আরব সাগরের খাম্বাত উপসাগরে মেলাবে।"
        ),
        MapPointingLocation(
            id = "geo_tapti", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "তাপ্তি নদী (পশ্চিমবাহিনী)", nameEn = "Tapti River",
            symbolType = MapSymbolType.RIVER, normX = 0.31f, normY = 0.56f,
            regionHintBn = "সাতপুরা পর্বতের দক্ষিণে আরব সাগর অভিমুখী",
            boardTipBn = "নর্মদার ঠিক নিচে খাম্বাত উপসাগরে পতন।"
        ),
        MapPointingLocation(
            id = "geo_mahanadi", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মহানদী", nameEn = "Mahanadi River",
            symbolType = MapSymbolType.RIVER, normX = 0.60f, normY = 0.59f,
            regionHintBn = "ছত্তিশগড় ও ওড়িশা হয়ে বঙ্গোপসাগর",
            boardTipBn = "চিল্কা হ্রদের সামান্য উত্তরে বঙ্গোপসাগরে পতিত রেখা আঁকবে।"
        ),
        MapPointingLocation(
            id = "geo_godavari", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "গোদাবরী নদী (দক্ষিণ ভারতের গঙ্গা)", nameEn = "Godavari River",
            symbolType = MapSymbolType.RIVER, normX = 0.48f, normY = 0.66f,
            regionHintBn = "মহারাষ্ট্রের নাসিক থেকে অন্ধ্রপ্রদেশ হয়ে বঙ্গোপসাগর",
            boardTipBn = "দক্ষিণ ভারতের দীর্ঘতম নদী—পূর্বদিকে তীরচিহ্ন দেবে।"
        ),
        MapPointingLocation(
            id = "geo_krishna", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কৃষ্ণা নদী", nameEn = "Krishna River",
            symbolType = MapSymbolType.RIVER, normX = 0.44f, normY = 0.72f,
            regionHintBn = "মহাবালেশ্বর থেকে অন্ধ্রপ্রদেশ হয়ে বঙ্গোপসাগর",
            boardTipBn = "গোদাবরীর ঠিক দক্ষিণে পূর্ববাহিনী নদী।"
        ),
        MapPointingLocation(
            id = "geo_kaveri", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কাবেরী নদী", nameEn = "Kaveri River",
            symbolType = MapSymbolType.RIVER, normX = 0.43f, normY = 0.82f,
            regionHintBn = "কর্ণাটক ও তামিলনাড়ু হয়ে বঙ্গোপসাগর",
            boardTipBn = "দক্ষিণ-পূর্ব উপকূলের তামিলনাড়ু বদ্বীপে প্রবাহরেখা দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_damodar", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "দামোদর নদ (বাংলার দুঃখ)", nameEn = "Damodar River",
            symbolType = MapSymbolType.RIVER, normX = 0.69f, normY = 0.48f,
            regionHintBn = "ছোটনাগপুর মালভূমি থেকে হুগলি নদী",
            boardTipBn = "পশ্চিমবঙ্গ ও ঝাড়খণ্ডের ওপর দিয়ে প্রবাহিত।"
        ),
        MapPointingLocation(
            id = "geo_teesta", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "তিস্তা নদী (উত্তরবঙ্গের জীবনরেখা)", nameEn = "Teesta River",
            symbolType = MapSymbolType.RIVER, normX = 0.73f, normY = 0.38f,
            regionHintBn = "সিকিম ও উত্তরবঙ্গ হয়ে বাংলাদেশে প্রবেশ",
            boardTipBn = "সিকিম থেকে নেমে আসা খরস্রোতা নদী।"
        ),
        MapPointingLocation(
            id = "geo_wular", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "উলার হ্রদ (ভারতের বৃহত্তম মিষ্টি জলের হ্রদ)", nameEn = "Wular Lake",
            symbolType = MapSymbolType.REGION, normX = 0.32f, normY = 0.13f,
            regionHintBn = "জম্মু ও কাশ্মীর",
            boardTipBn = "কাশ্মীর উপত্যকার বিখ্যাত গহ্বর হ্রদ।"
        ),
        MapPointingLocation(
            id = "geo_dal", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "ডাল হ্রদ (শ্রীনগর)", nameEn = "Dal Lake",
            symbolType = MapSymbolType.REGION, normX = 0.33f, normY = 0.14f,
            regionHintBn = "শ্রীনগর শহর সংলগ্ন",
            boardTipBn = "পর্যটন সমৃদ্ধ বিখ্যাত হ্রদ।"
        ),
        MapPointingLocation(
            id = "geo_sambhar", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "সম্ভর হ্রদ (ভারতের বৃহত্তম লবণাক্ত জলের হ্রদ)", nameEn = "Sambhar Lake",
            symbolType = MapSymbolType.REGION, normX = 0.25f, normY = 0.40f,
            regionHintBn = "রাজস্থানের জয়পুর সংলগ্ন অন্তঃপ্রহাদী লবণ হ্রদ",
            boardTipBn = "রাজস্থানের মরুপ্রায় অংশে নীল বিন্দু।"
        ),
        MapPointingLocation(
            id = "geo_chilika", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "চিল্কা হ্রদ (বৃহত্তম উপহ্রদ)", nameEn = "Chilika Lake",
            symbolType = MapSymbolType.REGION, normX = 0.63f, normY = 0.62f,
            regionHintBn = "ওড়িশা উপকূলে বঙ্গোপসাগরের তীরে",
            boardTipBn = "ওড়িশার উপকূলীয় খাঁজে নীল রং করে ‘চিল্কা হ্রদ’ লিখবে।"
        ),
        MapPointingLocation(
            id = "geo_pulicat", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "পুলিকট হ্রদ (উপহ্রদ ও উপদ্বীপ)", nameEn = "Pulicat Lake",
            symbolType = MapSymbolType.REGION, normX = 0.44f, normY = 0.79f,
            regionHintBn = "অন্ধ্রপ্রদেশ ও তামিলনাড়ু সীমান্ত",
            boardTipBn = "শ্রীহরিকোটার দক্ষিণে উপকূলীয় উপহ্রদ।"
        ),
        MapPointingLocation(
            id = "geo_vembanad", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "ভেম্বনাদ কয়াল (কেরলের কয়াল অঞ্চল)", nameEn = "Vembanad Kayal",
            symbolType = MapSymbolType.REGION, normX = 0.33f, normY = 0.87f,
            regionHintBn = "কেরল উপকূলের দীর্ঘতম কয়াল বা উপহ্রদ",
            boardTipBn = "কেরলের মালাবার উপকূলের সমান্তরাল জলাভূমি।"
        ),
        MapPointingLocation(
            id = "geo_loktak", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "লোকটাক হ্রদ (উত্তর-পূর্ব ভারত)", nameEn = "Loktak Lake",
            symbolType = MapSymbolType.REGION, normX = 0.88f, normY = 0.45f,
            regionHintBn = "মণিপুর রাজ্যের মিষ্টি জলের হ্রদ",
            boardTipBn = "উত্তর-পূর্বের মণিপুর অংশে ছোট বৃত্তাকার নীল চিহ্ন দেবে।"
        ),
        MapPointingLocation(
            id = "geo_sundarban", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "সুন্দরবন ম্যানগ্রোভ অরণ্য", nameEn = "Sundarbans Mangrove",
            symbolType = MapSymbolType.REGION, normX = 0.72f, normY = 0.53f,
            regionHintBn = "পশ্চিমবঙ্গের দক্ষিণ প্রান্তে গঙ্গা-ব্রহ্মপুত্র বদ্বীপ",
            boardTipBn = "সবুজ শেডিং দিয়ে সূচক বক্সে ‘ম্যানগ্রোভ অরণ্য (সুন্দরবন)’ লিখবে।"
        ),
        MapPointingLocation(
            id = "geo_thar", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "থর মরুভূমি (মরু মৃত্তিকা অঞ্চল)", nameEn = "Thar Desert",
            symbolType = MapSymbolType.REGION, normX = 0.21f, normY = 0.39f,
            regionHintBn = "রাজস্থানের পশ্চিম অংশে আরাবল্লীর পশ্চিমে",
            boardTipBn = "হলুদ/বিন্দু শেডিং দিয়ে মরু অঞ্চল চিহ্নিত করবে।"
        ),
        MapPointingLocation(
            id = "geo_mawsynram", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মৌসিনরাম (সর্বাধিক বৃষ্টিপাত কেন্দ্র)", nameEn = "Mawsynram",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.82f, normY = 0.42f,
            regionHintBn = "মেঘালয়ের খাসি পাহাড়ের দক্ষিণ ঢাল",
            boardTipBn = "ভারতের সর্বাধিক বৃষ্টিপাত যুক্ত স্থান এলে বিন্দু দিয়ে মৌসিনরাম দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_shillong", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "শিলং (মেঘালয়ের রাজধানী)", nameEn = "Shillong",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.83f, normY = 0.41f,
            regionHintBn = "খাসি ও জয়ন্তিয়া পাহাড়ি অঞ্চল",
            boardTipBn = "উত্তর-পূর্ব ভারতের গুরুত্বপূর্ণ শহর।"
        ),
        MapPointingLocation(
            id = "geo_coromandel", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "করমণ্ডল উপকূল (বছরে দুবার বৃষ্টি)", nameEn = "Coromandel Coast",
            symbolType = MapSymbolType.REGION, normX = 0.48f, normY = 0.82f,
            regionHintBn = "তামিলনাড়ুর পূর্ব উপকূল বরাবর",
            boardTipBn = "‘বছরে দুবার বৃষ্টিপাত অঞ্চল’ এলে তামিলনাড়ু উপকূল শেডিং করবে।"
        ),
        MapPointingLocation(
            id = "geo_malabar", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মালাবার উপকূল (কয়াল অঞ্চল)", nameEn = "Malabar Coast",
            symbolType = MapSymbolType.REGION, normX = 0.34f, normY = 0.85f,
            regionHintBn = "কেরল রাজ্যের দক্ষিণ-পশ্চিম উপকূল",
            boardTipBn = "দক্ষিণ-পশ্চিম উপকূল রেখা বরাবর মালাবার উপকূল দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_konkan", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কোঙ্কন উপকূল", nameEn = "Konkan Coast",
            symbolType = MapSymbolType.REGION, normX = 0.28f, normY = 0.62f,
            regionHintBn = "মহারাষ্ট্র ও গোয়া উপকূলবর্তী অঞ্চল",
            boardTipBn = "পশ্চিম ভারতের উত্তর উপকূলভাগ।"
        ),
        MapPointingLocation(
            id = "geo_durgapur", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "দুর্গাপুর (ভারতের রূঢ়)", nameEn = "Durgapur",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.69f, normY = 0.49f,
            regionHintBn = "পশ্চিমবঙ্গের পশ্চিম বর্ধমান জেলা",
            boardTipBn = "‘ভারতের রূঢ়’ বা পূর্ব ভারতের লৌহ-ইস্পাত কেন্দ্র এলে বিন্দু (●) দিয়ে দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_jamshedpur", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "জামশেদপুর (টাটা লৌহ-ইস্পাত)", nameEn = "Jamshedpur",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.65f, normY = 0.52f,
            regionHintBn = "ঝাড়খণ্ডে সুবর্ণরেখা ও খরকাই নদীর সঙ্গমে",
            boardTipBn = "ভারতের প্রথম বেসরকারি লৌহ-ইস্পাত কেন্দ্র (TISCO)।"
        ),
        MapPointingLocation(
            id = "geo_haldia", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "হলদিয়া (পেট্রোরসায়ন ও বন্দর)", nameEn = "Haldia",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.71f, normY = 0.54f,
            regionHintBn = "পশ্চিমবঙ্গের পূর্ব মেদিনীপুরে হলদি ও হুগলি নদীর সঙ্গমে",
            boardTipBn = "‘পূর্ব ভারতের পেট্রোরসায়ন শিল্পকেন্দ্র’ এলে হলদিয়া চিহ্নিত করবে।"
        ),
        MapPointingLocation(
            id = "geo_kolkata", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কলকাতা (প্রাসাদ নগরী ও বন্দর)", nameEn = "Kolkata",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.72f, normY = 0.51f,
            regionHintBn = "হুগলি নদীর পূর্ব তীরে পশ্চিমবঙ্গের রাজধানী",
            boardTipBn = "পূর্ব ভারতের প্রধান মহানগরী ও নদীবন্দর।"
        ),
        MapPointingLocation(
            id = "geo_mumbai", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মুম্বই (ভারতের প্রবেশদ্বার ও আর্থিক রাজধানী)", nameEn = "Mumbai",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.25f, normY = 0.63f,
            regionHintBn = "মহারাষ্ট্র উপকূল আরব সাগর তীরে",
            boardTipBn = "ভারতের প্রধান বন্দর ও বাণিজ্যিক রাজধানী।"
        ),
        MapPointingLocation(
            id = "geo_chennai", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "চেন্নাই (মাদ্রাজ — কৃত্রিম বন্দর)", nameEn = "Chennai",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.47f, normY = 0.80f,
            regionHintBn = "তামিলনাড়ু উপকূল বঙ্গোপসাগর তীরে",
            boardTipBn = "দক্ষিণ ভারতের প্রধান প্রাচীন কৃত্রিম বন্দর।"
        ),
        MapPointingLocation(
            id = "geo_bengaluru", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "বেঙ্গালুরু (ভারতের সিলিকন ভ্যালি)", nameEn = "Bengaluru",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.39f, normY = 0.78f,
            regionHintBn = "দক্ষিণ কর্ণাটক — ভারতের প্রধান তথ্যপ্রযুক্তি কেন্দ্র",
            boardTipBn = "‘ভারতের সিলিকন ভ্যালি’ বা IT হাব এলে বিন্দু (●) দেবে।"
        ),
        MapPointingLocation(
            id = "geo_hyderabad", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "হায়দ্রাবাদ (তথ্যপ্রযুক্তি ও ওষুধ শিল্প)", nameEn = "Hyderabad",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.44f, normY = 0.68f,
            regionHintBn = "তেলেঙ্গানার রাজধানী ও মুসি নদীর তীরে",
            boardTipBn = "দক্ষিণ-মধ্য ভারতের বড় মহানগরী।"
        ),
        MapPointingLocation(
            id = "geo_pune", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "পুনে (মহারাষ্ট্রের শিল্প কেন্দ্র)", nameEn = "Pune",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.29f, normY = 0.65f,
            regionHintBn = "মুম্বইয়ের দক্ষিণ-পূর্বে সহ্যাদ্রী পাদদেশে",
            boardTipBn = "অটোমোবাইল ও শিক্ষা কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "geo_ahmedabad", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "আমদাবাদ (ভারতের ম্যানচেস্টার)", nameEn = "Ahmedabad",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.20f, normY = 0.51f,
            regionHintBn = "গুজরাটের সবরমতী নদীর তীরে বস্ত্রশিল্প কেন্দ্র",
            boardTipBn = "‘ভারতের ম্যানচেস্টার’ বা সুতিবস্ত্র শিল্প।"
        ),
        MapPointingLocation(
            id = "geo_surat", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "সুরাট (হিরে কাট ও টেক্সটাইল)", nameEn = "Surat",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.23f, normY = 0.56f,
            regionHintBn = "গুজরাটে তাপ্তি নদীর মোহনায়",
            boardTipBn = "তাপ্তি নদীর তীরে রত্ন ও বস্ত্রশিল্প শহর।"
        ),
        MapPointingLocation(
            id = "geo_visakhapatnam", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "বিশাখাপত্তনম (ভারতের গভীরতম ও সুরক্ষি ত বন্দর)", nameEn = "Visakhapatnam",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.54f, normY = 0.62f,
            regionHintBn = "অন্ধ্রপ্রদেশ উপকূল",
            boardTipBn = "ডলফিন্স নোজ পাহাড় দ্বারা সুরক্ষিত গভীরতম বন্দর।"
        ),
        MapPointingLocation(
            id = "geo_paradip", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "পারাদ্বীপ বন্দর (ওড়িশা)", nameEn = "Paradip Port",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.64f, normY = 0.60f,
            regionHintBn = "মহানদীর মোহনায় ওড়িশা উপকূল",
            boardTipBn = "কৃত্রিম গভীর জল বন্দর—লোহালবণ রপ্তানি।"
        ),
        MapPointingLocation(
            id = "geo_kandla", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কান্দালা (শুল্কমুক্ত বন্দর / দীনদয়াল বন্দর)", nameEn = "Kandla Port",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.14f, normY = 0.50f,
            regionHintBn = "গুজরাটের কচ্ছ উপসাগরের উত্তর তীরে",
            boardTipBn = "‘ভারতের একটি শুল্কমুক্ত বন্দর’ প্রশ্নে কচ্ছ উপসাগরে কান্দালা দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_kochi", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "কোচি (আرب সাগরের রানি ও প্রাকৃতিক বন্দর)", nameEn = "Kochi Port",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.32f, normY = 0.86f,
            regionHintBn = "কেরল উপকূল ভেম্বনাদ হ্রদের কাছে",
            boardTipBn = "কেরলের প্রধান আন্তর্জাতিক প্রাকৃতিক বন্দর।"
        ),
        MapPointingLocation(
            id = "geo_digboi", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "ডিগবয় (ভারতের প্রাচীনতম তেলখনি)", nameEn = "Digboi Oilfield",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.91f, normY = 0.33f,
            regionHintBn = "অসমের তিনসুকিয়া জেলা",
            boardTipBn = "‘ভারতের প্রাচীনতম তেল উৎপাদক কেন্দ্র’ এলে ডিগবয় দেখাবে।"
        ),
        MapPointingLocation(
            id = "geo_mumbai_high", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "মুম্বই হাই (সামুদ্রিক খনিজ তেল অঞ্চল)", nameEn = "Mumbai High",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.22f, normY = 0.61f,
            regionHintBn = "মুম্বই উপকূল থেকে প্রায় ১৬০ কিমি দূরে আরব সাগর",
            boardTipBn = "‘ভারতের বৃহত্তম খনিজ তেল উৎপাদন কেন্দ্র’ অফশোর রিগ।"
        ),
        MapPointingLocation(
            id = "geo_bhilai", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "ভিলাই (রাষ্ট্রায়ত্ত লোহা-ইস্পাত কেন্দ্র)", nameEn = "Bhilai Steel Plant",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.51f, normY = 0.57f,
            regionHintBn = "ছত্তিশগড় রাজ্য",
            boardTipBn = "সোভিয়েত সহায়তায় প্রতিষ্ঠিত ইস্পাত কারখানা।"
        ),
        MapPointingLocation(
            id = "geo_rourkela", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "রাউরকেলা (ইস্পাত কেন্দ্র — ওড়িশা)", nameEn = "Rourkela Steel Plant",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.59f, normY = 0.54f,
            regionHintBn = "ওড়িশার সুন্দরগড় জেলা",
            boardTipBn = "জার্মান সহায়তায় নির্মিত লোহা-ইস্পাত কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "geo_ankleshwar", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "আঙ্কেলেশ্বর (খনিজ তেল ও গ্যাস)", nameEn = "Ankleshwar",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.24f, normY = 0.55f,
            regionHintBn = "গুজরাট রাজ্য (নর্মদা নদীর কাছে)",
            boardTipBn = "পশ্চিম ভারতের অন্যতম প্রধান খনিজ তেল উৎপাদক অঞ্চল।"
        ),
        MapPointingLocation(
            id = "geo_new_mangaluru", domain = MapBoardDomain.GEOGRAPHY,
            nameBn = "নিউ ম্যাঙ্গালোর বন্দর (কর্নাটক)", nameEn = "New Mangalore Port",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.31f, normY = 0.77f,
            regionHintBn = "কর্নাটক উপকূল আরব সাগর",
            boardTipBn = "কফি ও আকরিক রপ্তানি বন্দর।"
        )
    )

    private fun historyLocations(): List<MapPointingLocation> = listOf(
        MapPointingLocation(
            id = "his_barrackpore", domain = MapBoardDomain.HISTORY,
            nameBn = "ব্যারাকপুর (মঙ্গল পাণ্ডে — ১৮৫৭)", nameEn = "Barrackpore",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.72f, normY = 0.51f,
            regionHintBn = "পশ্চিমবঙ্গের উত্তর ২৪ পরগনা (কলকাতার ঠিক উত্তরে)",
            boardTipBn = "১৮৫৭ মহাবিদ্রোহের প্রথম স্ফুলিঙ্গ ব্যারাকপুরে বিন্দু/তারা (★) চিহ্ন দেবে।"
        ),
        MapPointingLocation(
            id = "his_meerut", domain = MapBoardDomain.HISTORY,
            nameBn = "মিরাট (সিপাহী বিদ্রোহের সূচনা)", nameEn = "Meerut",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.39f, normY = 0.32f,
            regionHintBn = "দিল্লির সামান্য উত্তর-পূর্বে উত্তরপ্রদেশে",
            boardTipBn = "১০ মে ১৮৫৭ মহাবিদ্রোহের আনুষ্ঠানিক সূচনাস্থল—দিল্লির ঠিক পাশে দেখাবে।"
        ),
        MapPointingLocation(
            id = "his_delhi", domain = MapBoardDomain.HISTORY,
            nameBn = "দিল্লি (বাহাদুর শাহ জাফর)", nameEn = "Delhi",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.37f, normY = 0.33f,
            regionHintBn = "যমুনা নদীর তীরে ভারতের রাজধানী",
            boardTipBn = "১৮৫৭ মহাবিদ্রোহের প্রধান কেন্দ্র দিল্লি।"
        ),
        MapPointingLocation(
            id = "his_kanpur", domain = MapBoardDomain.HISTORY,
            nameBn = "কানপুর (নানাসাহেব ও তাঁতিয়া তোপি)", nameEn = "Kanpur",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.47f, normY = 0.39f,
            regionHintBn = "মধ্য উত্তরপ্রদেশে গঙ্গার দক্ষিণ তীরে",
            boardTipBn = "লখনউয়ের ঠিক দক্ষিণ-পশ্চিমে কানপুর চিহ্নিত করবে।"
        ),
        MapPointingLocation(
            id = "his_lucknow", domain = MapBoardDomain.HISTORY,
            nameBn = "লখনউ (বেগম হজরত মহল)", nameEn = "Lucknow",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.49f, normY = 0.38f,
            regionHintBn = "অযোধ্যা / উত্তরপ্রদেশের কেন্দ্রস্থল",
            boardTipBn = "১৮৫৭-এ বেগম হজরত মহলের নেতৃত্বাধীন কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_jhansi", domain = MapBoardDomain.HISTORY,
            nameBn = "ঝাঁসি (রানি লক্ষ্মীবাঈ)", nameEn = "Jhansi",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.42f, normY = 0.43f,
            regionHintBn = "বুন্দেলখণ্ড (উত্তরপ্রদেশ-মধ্যপ্রদেশ সীমান্ত)",
            boardTipBn = "১৮৫৭ মহাবিদ্রোহে রানি লক্ষ্মীবাঈয়ের বীরত্বের কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_gwalior", domain = MapBoardDomain.HISTORY,
            nameBn = "গোয়ালিয়র (তাঁতিয়া তোপির শেষ আশ্রয়)", nameEn = "Gwalior",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.40f, normY = 0.42f,
            regionHintBn = "মধ্যপ্রদেশ উত্তর অংশ",
            boardTipBn = "ঝাঁসির কাছাকাছি মহাবিদ্রোহের অন্যতম কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_bareilly", domain = MapBoardDomain.HISTORY,
            nameBn = "বেরেলি (খান বাহাদুর খান)", nameEn = "Bareilly",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.44f, normY = 0.34f,
            regionHintBn = "উত্তরপ্রদেশের রোহিলাখণ্ড অঞ্চল",
            boardTipBn = "১৮৫৭ বিদ্রোহের রোহিলাখণ্ড কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_faizabad", domain = MapBoardDomain.HISTORY,
            nameBn = "ফৈজাবাদ (মৌলভী আহমদউল্লাহ)", nameEn = "Faizabad",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.51f, normY = 0.38f,
            regionHintBn = "লখনউ ও অযোধ্যা সংলগ্ন",
            boardTipBn = "মহাবিদ্রোহের আরেক বিদ্রোহী কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_arrah", domain = MapBoardDomain.HISTORY,
            nameBn = "আরা / জগদীশপুর (কুনওয়ার সিং)", nameEn = "Arrah / Jagdishpur",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.58f, normY = 0.40f,
            regionHintBn = "বিহার রাজ্য (ভোজপুর জেলা)",
            boardTipBn = "৮০ বছরের বৃদ্ধ কুনওয়ার সিংয়ের নেতৃত্বে বিদ্রোহ।"
        ),
        MapPointingLocation(
            id = "his_dinapore", domain = MapBoardDomain.HISTORY,
            nameBn = "দিনাপুর (সিপাহী ছাউনি বিদ্রোহ)", nameEn = "Dinapore",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.59f, normY = 0.39f,
            regionHintBn = "পাটনা সংলগ্ন গঙ্গা তীর",
            boardTipBn = "১৮৫৭ সালের জুলাই মাসে সিপাহী বিদ্রোহের কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_patna", domain = MapBoardDomain.HISTORY,
            nameBn = "পাটনা (ওয়াহাবি আন্দোলন কেন্দ্র)", nameEn = "Patna",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.58f, normY = 0.39f,
            regionHintBn = "বিহারের রাজধানী গঙ্গার তীরে",
            boardTipBn = "ওয়াহাবি আন্দোলন ও বিহার বিদ্রোহের প্রধান দপ্তর।"
        ),
        MapPointingLocation(
            id = "his_santal", domain = MapBoardDomain.HISTORY,
            nameBn = "সাঁওতাল বিদ্রোহ এলাকা (সাঁওতাল পরগনা / দামিন-ই-কোহ)", nameEn = "Santal Pargana",
            symbolType = MapSymbolType.REGION, normX = 0.67f, normY = 0.46f,
            regionHintBn = "রাজমহল পাহাড় ও ঝাড়খণ্ড-বীরভূম সীমান্ত",
            boardTipBn = "১৮৫৫ হুল বিদ্রোহের এলাকা—ছোট বৃত্ত বা শেডিং করে দেখাবে।"
        ),
        MapPointingLocation(
            id = "his_munda", domain = MapBoardDomain.HISTORY,
            nameBn = "মুন্ডা বিদ্রোহ এলাকা (রাঁচি / ছোটনাগপুর)", nameEn = "Munda Revolt (Ranchi)",
            symbolType = MapSymbolType.REGION, normX = 0.62f, normY = 0.51f,
            regionHintBn = "ঝাড়খণ্ডের রাঁচি-ছোটনাগপুর মালভূমি",
            boardTipBn = "১৮৯৯-১৯০০ বিরসা মুন্ডার উলগুলান এলাকা।"
        ),
        MapPointingLocation(
            id = "his_chuar", domain = MapBoardDomain.HISTORY,
            nameBn = "চুয়াড় বিদ্রোহ এলাকা (মেদিনীপুর-বাঁকুড়া)", nameEn = "Chuar Revolt",
            symbolType = MapSymbolType.REGION, normX = 0.68f, normY = 0.53f,
            regionHintBn = "পশ্চিমবঙ্গের জঙ্গলমহল (মেদিনীপুর, বাঁকুড়া, পুরুলিয়া)",
            boardTipBn = "মেদিনীপুর অঞ্চলে শেডিং দিয়ে ‘চুয়াড় বিদ্রোহ এলাকা’ লিখবে।"
        ),
        MapPointingLocation(
            id = "his_bankura", domain = MapBoardDomain.HISTORY,
            nameBn = "বাঁকুড়া (দুজন সর্দার ও চুয়াড় বিদ্রোহ)", nameEn = "Bankura",
            symbolType = MapSymbolType.REGION, normX = 0.67f, normY = 0.49f,
            regionHintBn = "পশ্চিমবঙ্গের রাঢ় অঞ্চল",
            boardTipBn = "দুজন সর্দারের নেতৃত্বে চুয়াড় বিদ্রোহের বিস্তৃত অংশ।"
        ),
        MapPointingLocation(
            id = "his_barasat", domain = MapBoardDomain.HISTORY,
            nameBn = "বারাসত বিদ্রোহ (তিতুমীরের বাঁশের কেল্লা)", nameEn = "Barasat Revolt",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.73f, normY = 0.50f,
            regionHintBn = "কলকাতার উত্তর-পূর্বে উত্তর ২৪ পরগনা (নারকেলবেড়িয়া)",
            boardTipBn = "১৮৩১ ওয়াহাবি / বারাসত বিদ্রোহের কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_indigo", domain = MapBoardDomain.HISTORY,
            nameBn = "নীল বিদ্রোহের কেন্দ্র (নদীয়া / চৌগাছা)", nameEn = "Indigo Revolt (Nadia)",
            symbolType = MapSymbolType.REGION, normX = 0.73f, normY = 0.49f,
            regionHintBn = "পশ্চিমবঙ্গের নদীয়া ও সংলগ্ন যশোর অঞ্চল",
            boardTipBn = "১৮৫৯-৬০ দিগম্বর ও বিষ্ণুচরণ বিশ্বাসের নেতৃত্বে নীল বিদ্রোহ কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_murshidabad", domain = MapBoardDomain.HISTORY,
            nameBn = "মুর্শিদাবাদ (পলাশী ও ঐতিহাসিক রাজধানী)", nameEn = "Murshidabad",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.71f, normY = 0.45f,
            regionHintBn = "পশ্চিমবঙ্গ ভাগীরথী নদীর তীরে",
            boardTipBn = "বাংলার শেষ স্বাধীন নবাব সিরাজদ্দৌলার রাজধানী।"
        ),
        MapPointingLocation(
            id = "his_calcutta", domain = MapBoardDomain.HISTORY,
            nameBn = "কলকাতা (ইন্ডিয়ান অ্যাসোসিয়েশন / কংগ্রেস প্রতিষ্ঠা)", nameEn = "Calcutta",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.72f, normY = 0.51f,
            regionHintBn = "পশ্চিমবঙ্গের রাজধানী",
            boardTipBn = "জাতীয় আন্দোলন ও সংস্কার সভার মূল প্রাণকেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_shantiniketan", domain = MapBoardDomain.HISTORY,
            nameBn = "শান্তিনিকেতন (বিশ্বভারতী)", nameEn = "Shantiniketan",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.70f, normY = 0.47f,
            regionHintBn = "বীরভূম জেলা, পশ্চিমবঙ্গ",
            boardTipBn = "রবীন্দ্রনাথ ঠাকুরের ব্রহ্মচর্যাশ্রম ও বিশ্বভারতী বিশ্ববিদ্যালয়।"
        ),
        MapPointingLocation(
            id = "his_champaran", domain = MapBoardDomain.HISTORY,
            nameBn = "চম্পারণ (গান্ধীজির প্রথম সত্যাগ্রহ — ১৯১৭)", nameEn = "Champaran",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.61f, normY = 0.38f,
            regionHintBn = "উত্তর-পশ্চিম বিহার (নেপাল সীমান্ত সংলগ্ন)",
            boardTipBn = "১৯১৭ তিনকাঠিয়া প্রথার বিরুদ্ধে নীলচাষিদের সত্যাগ্রহ কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_kheda", domain = MapBoardDomain.HISTORY,
            nameBn = "খেড়া সত্যাগ্রহ (১৯১৮ — গুজরাট)", nameEn = "Kheda Satyagraha",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.19f, normY = 0.53f,
            regionHintBn = "গুজরাট রাজ্য",
            boardTipBn = "গান্ধীজির নেতৃত্বে কৃষকদের খাজনা মকুব আন্দোলন।"
        ),
        MapPointingLocation(
            id = "his_bardoli", domain = MapBoardDomain.HISTORY,
            nameBn = "বারদৌলি (সর্দার প্যাটেলের সত্যাগ্রহ — ১৯২৮)", nameEn = "Bardoli",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.24f, normY = 0.56f,
            regionHintBn = "দক্ষিণ গুজরাট (সুরাট জেলা)",
            boardTipBn = "১৯২৮ খাজনা বৃদ্ধির বিরুদ্ধে বারদৌলি সত্যাগ্রহ—গুজরাটের দক্ষিণ উপকূলের কাছে।"
        ),
        MapPointingLocation(
            id = "his_dandi", domain = MapBoardDomain.HISTORY,
            nameBn = "ডান্ডি (আইন অমান্য ও লবণ সত্যাগ্রহ — ১৯৩০)", nameEn = "Dandi",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.23f, normY = 0.58f,
            regionHintBn = "গুজরাটের নভসারি উপকূলে আরব সাগরের তীরে",
            boardTipBn = "৬ এপ্রিল ১৯৩০ গান্ধীজি এখানে লবণ আইন ভঙ্গ করেন।"
        ),
        MapPointingLocation(
            id = "his_chauri_chaura", domain = MapBoardDomain.HISTORY,
            nameBn = "চৌরিচৌরা (উত্তরপ্রদেশ — ১৯২২)", nameEn = "Chauri Chaura",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.57f, normY = 0.39f,
            regionHintBn = "পূর্ব উত্তরপ্রদেশের গোরখপুর জেলা",
            boardTipBn = "১৯২২ সালের এই ঘটনার পর গান্ধীজি অসহযোগ আন্দোলন প্রত্যাহার করেন।"
        ),
        MapPointingLocation(
            id = "his_chittagong", domain = MapBoardDomain.HISTORY,
            nameBn = "চট্টগ্রাম (মাস্টারদা সূর্য সেনের অস্ত্রাগার লুণ্ঠন — ১৯৩০)", nameEn = "Chittagong",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.84f, normY = 0.53f,
            regionHintBn = "পূর্ববঙ্গ / বাংলাদেশের দক্ষিণ-পূর্ব উপকূল",
            boardTipBn = "১৮ এপ্রিল ১৯৩০ সশস্ত্র বিপ্লবী আন্দোলনের ঐতিহাসিক কেন্দ্র।"
        ),
        MapPointingLocation(
            id = "his_midnapore_heroine", domain = MapBoardDomain.HISTORY,
            nameBn = "মেদিনীপুর (মাতঙ্গিনী হাজরার ভারত ছাড়ো আন্দোলন)", nameEn = "Midnapore (Matangini Hazra)",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.70f, normY = 0.53f,
            regionHintBn = "পশ্চিমবঙ্গ মেদিনীপুর জেলা",
            boardTipBn = "১৯৪২ সালের ভারত ছাড়ো আন্দোলনে শহিদ বৃদ্ধা নেত্রীর স্থান।"
        ),
        MapPointingLocation(
            id = "his_purulia", domain = MapBoardDomain.HISTORY,
            nameBn = "পুরুলিয়া (ভাষাভিত্তিক রাজ্য পুনर्गঠন ও মানভূম)", nameEn = "Purulia",
            symbolType = MapSymbolType.REGION, normX = 0.65f, normY = 0.51f,
            regionHintBn = "পশ্চিমবঙ্গের পশ্চিম প্রান্ত",
            boardTipBn = "১৯৫৬ সালে মানভূম আন্দোলন ও পশ্চিমবঙ্গভুক্তি।"
        ),
        MapPointingLocation(
            id = "his_junagadh", domain = MapBoardDomain.HISTORY,
            nameBn = "দেশীয় রাজ্য জুনাগড় (১৯৪৮)", nameEn = "Junagadh",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.15f, normY = 0.56f,
            regionHintBn = "গুজরাটের সৌরাষ্ট্র উপদ্বীপের দক্ষিণ-পশ্চিম প্রান্ত",
            boardTipBn = "অধ্যায় ৮ থেকে প্রায় প্রতি বছর জুনাগড় বা হায়দ্রাবাদ ম্যাপে আসে!"
        ),
        MapPointingLocation(
            id = "his_hyderabad", domain = MapBoardDomain.HISTORY,
            nameBn = "দেশীয় রাজ্য হায়দ্রাবাদ (অপারেশন পোলো — ১৯৪৮)", nameEn = "Hyderabad",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.44f, normY = 0.68f,
            regionHintBn = "দাক্ষিণাত্যের কেন্দ্রস্থল (বর্তমান তেলেঙ্গানা)",
            boardTipBn = "১৯৪৮ সালে পুলিশি অভিযানে ভারতভুক্ত বৃহত্তম দেশীয় রাজ্য।"
        ),
        MapPointingLocation(
            id = "his_kashmir", domain = MapBoardDomain.HISTORY,
            nameBn = "দেশীয় রাজ্য কাশ্মীর ভারতভুক্তি (১৯৪৭)", nameEn = "Kashmir Princely State",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.33f, normY = 0.14f,
            regionHintBn = "উত্তরতম ভারত সীমান্ত",
            boardTipBn = "রাজা হরি সিংয়ের সই ও ভারতভুক্তি।"
        ),
        MapPointingLocation(
            id = "his_goa", domain = MapBoardDomain.HISTORY,
            nameBn = "গোয়া মুক্তি আন্দোলন (১৯৬১)", nameEn = "Goa Liberation",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.28f, normY = 0.70f,
            regionHintBn = "পশ্চিম উপকূল কোঙ্কন অঞ্চল",
            boardTipBn = "১৯৬১ সালের ডিসেম্বরে পর্তুগাল শাসন থেকে মুক্ত।"
        ),
        MapPointingLocation(
            id = "his_chandannagar", domain = MapBoardDomain.HISTORY,
            nameBn = "চন্দননগর (ফরাসি উপনিবেশ মুক্তি)", nameEn = "Chandannagar",
            symbolType = MapSymbolType.CITY_CENTER, normX = 0.72f, normY = 0.50f,
            regionHintBn = "হুগলি নদীর তীরে পশ্চিমবঙ্গ",
            boardTipBn = "স্বাধীনতার পর ১৯৫২ সালে ভারতের সঙ্গে যুক্ত ফরাসি উপনিবেশ।"
        ),
        MapPointingLocation(
            id = "his_lahore", domain = MapBoardDomain.HISTORY,
            nameBn = "লাহোর কংগ্রেস অধিবেশন (পূর্ণ স্বরাজ — ১৯২৯)", nameEn = "Lahore Session",
            symbolType = MapSymbolType.REVOLT_STAR, normX = 0.29f, normY = 0.25f,
            regionHintBn = "পাঞ্জাব অঞ্চল (ঐতিহাসিক অবিভক্ত ভারত)",
            boardTipBn = "১৯২৯ সালের ডিসেম্বরে জওহরলাল নেহরুর সভাপতিত্বে পূর্ণ স্বরাজ প্রস্তাব।"
        )
    )
}
