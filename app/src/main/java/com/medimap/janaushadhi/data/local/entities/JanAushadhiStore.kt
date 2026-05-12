package com.medimap.janaushadhi.data.local.entities

data class JanAushadhiStore(
    val id: Int,
    val name: String,
    val address: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String = "",
    val openHours: String = "9:00 AM - 6:00 PM",
    val isOpenNow: Boolean = true
)

// Simulated store database for major Indian cities
object StoreDatabase {
    val stores = listOf(
        // Bengaluru
        JanAushadhiStore(1,  "Jan-Aushadhi Kendra - Jayanagar",        "Shop No. 12, 4th Block, Jayanagar, Bengaluru",         "Bengaluru", 12.9279, 77.5936, "080-26570123"),
        JanAushadhiStore(2,  "Jan-Aushadhi Kendra - Rajajinagar",       "No. 5, 1st Block, Rajajinagar, Bengaluru",             "Bengaluru", 12.9944, 77.5543, "080-23504567"),
        JanAushadhiStore(3,  "Jan-Aushadhi Kendra - BTM Layout",        "Shop 8, BTM 2nd Stage, Bengaluru",                    "Bengaluru", 12.9166, 77.6101, "080-26783456"),
        JanAushadhiStore(4,  "Jan-Aushadhi Kendra - Koramangala",       "45, 5th Block, Koramangala, Bengaluru",                "Bengaluru", 12.9352, 77.6245, "080-25503214"),
        JanAushadhiStore(5,  "Jan-Aushadhi Kendra - Whitefield",        "Hoodi Circle, Whitefield, Bengaluru",                 "Bengaluru", 12.9698, 77.7500, "080-28456789"),
        JanAushadhiStore(6,  "Jan-Aushadhi Kendra - Electronic City",   "Phase 1, Electronic City, Bengaluru",                 "Bengaluru", 12.8456, 77.6603, "080-27890234"),
        JanAushadhiStore(7,  "Jan-Aushadhi Kendra - Yeshwanthpur",      "Near Metro Station, Yeshwanthpur, Bengaluru",         "Bengaluru", 13.0285, 77.5510, "080-23457890"),
        // Mumbai
        JanAushadhiStore(8,  "Jan-Aushadhi Kendra - Andheri",           "Plot 22, Andheri West, Mumbai",                       "Mumbai",    19.1197, 72.8464, "022-26354567"),
        JanAushadhiStore(9,  "Jan-Aushadhi Kendra - Dadar",             "S.G. Barve Marg, Dadar, Mumbai",                     "Mumbai",    19.0186, 72.8427, "022-24326789"),
        JanAushadhiStore(10, "Jan-Aushadhi Kendra - Borivali",          "Western Express Hwy, Borivali, Mumbai",               "Mumbai",    19.2355, 72.8565, "022-28912345"),
        // Delhi
        JanAushadhiStore(11, "Jan-Aushadhi Kendra - Lajpat Nagar",      "Central Market, Lajpat Nagar-II, New Delhi",          "Delhi",     28.5676, 77.2434, "011-29834567"),
        JanAushadhiStore(12, "Jan-Aushadhi Kendra - Rohini",            "Sector 11, Rohini, New Delhi",                        "Delhi",     28.7041, 77.1025, "011-27051234"),
        // Chennai
        JanAushadhiStore(13, "Jan-Aushadhi Kendra - Anna Nagar",        "Plot 56, Anna Nagar West, Chennai",                   "Chennai",   13.0901, 80.2119, "044-26212345"),
        JanAushadhiStore(14, "Jan-Aushadhi Kendra - T. Nagar",          "Pondy Bazaar, T. Nagar, Chennai",                    "Chennai",   13.0418, 80.2341, "044-24349876"),
        // Hyderabad
        JanAushadhiStore(15, "Jan-Aushadhi Kendra - Ameerpet",          "Ameerpet Main Rd, Hyderabad",                         "Hyderabad", 17.4375, 78.4482, "040-23567890"),
        JanAushadhiStore(16, "Jan-Aushadhi Kendra - Secunderabad",      "MG Road, Secunderabad, Hyderabad",                   "Hyderabad", 17.4399, 78.4983, "040-27891234"),
        // Pune
        JanAushadhiStore(17, "Jan-Aushadhi Kendra - Kothrud",           "Paud Road, Kothrud, Pune",                            "Pune",      18.5074, 73.8077, "020-25467890"),
        JanAushadhiStore(18, "Jan-Aushadhi Kendra - Aundh",             "DP Road, Aundh, Pune",                                "Pune",      18.5603, 73.8078, "020-27654321"),
    )
}
