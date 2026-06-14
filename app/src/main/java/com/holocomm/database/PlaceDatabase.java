package com.holocomm.database;

import com.holocomm.navigation.Destination;
import com.holocomm.navigation.Destination.Category;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PlaceDatabase
 *
 * Stores real GPS coordinates for navigable destinations.
 * In production this would be fetched from Firebase / backend.
 *
 * The database is seeded with example coordinates around Hyderabad, India.
 * Replace the lat/lng values with actual coordinates of your target venue.
 *
 * Keyword → Destination matching enables OCR-triggered navigation:
 * When camera sees "Platform 3" → lookup → get GPS → calculate bearing → show arrow.
 */
public class PlaceDatabase {

    private static PlaceDatabase instance;
    private final List<Destination> destinations = new ArrayList<>();
    private final Map<String, List<String>> keywordMap = new HashMap<>(); // keyword → destination IDs

    // ── Singleton ──────────────────────────────────────────────────────────
    public static PlaceDatabase getInstance() {
        if (instance == null) instance = new PlaceDatabase();
        return instance;
    }

    private PlaceDatabase() {
        seedDatabase();
        buildKeywordMap();
    }

    // ── Seed with real-world-like data ─────────────────────────────────────
    private void seedDatabase() {

        // ── RAILWAY STATION (Hyderabad Secunderabad) ──
        add("plat_1", "Platform 1",  17.4399, 78.5001, Category.PLATFORM,
                "Passenger platform 1", "24/7", 0);
        add("plat_2", "Platform 2",  17.4401, 78.5005, Category.PLATFORM,
                "Passenger platform 2", "24/7", 0);
        add("plat_3", "Platform 3",  17.4403, 78.5009, Category.PLATFORM,
                "Passenger platform 3", "24/7", 0);
        add("plat_4", "Platform 4",  17.4405, 78.5013, Category.PLATFORM,
                "Passenger platform 4", "24/7", 0);
        add("station_exit", "Station Main Exit", 17.4395, 78.4990, Category.EMERGENCY_EXIT,
                "Main exit to auto stand", "24/7", 0);
        add("station_info", "Station Info Desk", 17.4398, 78.4998, Category.INFORMATION_DESK,
                "Ticket & enquiry counter", "5AM–11PM", 0);

        // ── HOSPITAL (Apollo Hospitals Hyderabad area) ──
        add("hosp_emergency", "Emergency Ward",   17.4215, 78.4510, Category.HOSPITAL,
                "24/7 Emergency", "24/7", 0);
        add("hosp_opd",       "OPD Reception",    17.4217, 78.4512, Category.HOSPITAL,
                "Out-Patient Dept", "8AM–8PM", 1);
        add("hosp_pharmacy",  "Hospital Pharmacy", 17.4218, 78.4514, Category.HOSPITAL,
                "Medicine counter", "8AM–10PM", 0);
        add("hosp_icu",       "ICU / Critical Care", 17.4220, 78.4516, Category.HOSPITAL,
                "Intensive Care Unit", "24/7", 2);

        // ── AIRPORT (Hyderabad RGIA) ──
        add("gate_b1", "Gate B1",   17.2403, 78.4294, Category.AIRPORT_GATE,
                "Boarding gate B1", "5AM–12AM", 2);
        add("gate_b6", "Gate B6",   17.2406, 78.4298, Category.AIRPORT_GATE,
                "Boarding gate B6 – Boarding", "5AM–12AM", 2);
        add("terminal2_exit", "Terminal 2 Exit", 17.2400, 78.4290, Category.EMERGENCY_EXIT,
                "Main terminal exit to pickup", "24/7", 0);
        add("airport_info",  "Airport Help Desk", 17.2402, 78.4292, Category.INFORMATION_DESK,
                "Flight info & assistance", "24/7", 0);

        // ── MALL (Inorbit Mall Hyderabad) ──
        add("food_court",  "Food Court",    17.4304, 78.4062, Category.FOOD_COURT,
                "3rd Floor – All restaurants", "10AM–10PM", 3);
        add("mall_exit_a", "Exit A – North", 17.4308, 78.4058, Category.EMERGENCY_EXIT,
                "North exit to parking", "10AM–10PM", 0);
        add("mall_exit_b", "Exit B – South", 17.4300, 78.4065, Category.EMERGENCY_EXIT,
                "South exit to main road", "10AM–10PM", 0);
        add("parking",     "Basement Parking", 17.4302, 78.4060, Category.PARKING,
                "B1 & B2 parking levels", "10AM–11PM", -1);

        // ── METRO STATION ──
        add("metro_platform1", "Metro Platform 1 – Blue Line", 17.4325, 78.4101, Category.METRO_STATION,
                "Towards LB Nagar", "5AM–11PM", 1);
        add("metro_platform2", "Metro Platform 2 – Blue Line", 17.4327, 78.4103, Category.METRO_STATION,
                "Towards Miyapur",  "5AM–11PM", 1);
        add("metro_exit",      "Metro Station Exit",           17.4320, 78.4098, Category.EMERGENCY_EXIT,
                "Street level exit", "5AM–11PM", 0);

        // ── BUS STOPS ──
        add("bus_stop_14", "Bus Stop #14", 17.4350, 78.4450, Category.BUS_STOP,
                "Routes: 5, 14, 42, 218", "5AM–11PM", 0);
        add("bus_stop_27", "Bus Stop #27", 17.4355, 78.4460, Category.BUS_STOP,
                "Routes: 27, 33, 88", "5AM–11PM", 0);

        // ── EMERGENCY EXITS (generic building) ──
        add("exit_east",  "Emergency Exit – East Wing",  17.3860, 78.4877, Category.EMERGENCY_EXIT,
                "Staircase B → Assembly Point A", "24/7", 0);
        add("exit_west",  "Emergency Exit – West Wing",  17.3855, 78.4870, Category.EMERGENCY_EXIT,
                "Staircase A → Assembly Point B", "24/7", 0);
        add("exit_north", "Emergency Exit – North Wing", 17.3870, 78.4875, Category.EMERGENCY_EXIT,
                "Roof access stairs", "24/7", 3);
    }

    private void add(String id, String name, double lat, double lng,
                     Category cat, String desc, String hours, int floor) {
        destinations.add(new Destination(id, name, lat, lng, cat, desc, hours, floor));
    }

    // ── Keyword Map ────────────────────────────────────────────────────────
    private void buildKeywordMap() {
        // platform keywords
        map("platform 1", "plat_1");  map("platform1",  "plat_1");
        map("platform 2", "plat_2");  map("platform2",  "plat_2");
        map("platform 3", "plat_3");  map("platform3",  "plat_3");
        map("platform 4", "plat_4");  map("platform4",  "plat_4");
        map("platform",   "plat_1");  // generic → platform 1
        map("railway",    "station_exit");
        map("train",      "station_exit");
        map("station exit", "station_exit");

        // hospital
        map("emergency",   "hosp_emergency");
        map("casualty",    "hosp_emergency");
        map("opd",         "hosp_opd");
        map("out-patient", "hosp_opd");
        map("pharmacy",    "hosp_pharmacy");
        map("medicine",    "hosp_pharmacy");
        map("icu",         "hosp_icu");
        map("hospital",    "hosp_opd");
        map("clinic",      "hosp_opd");

        // airport
        map("gate b1", "gate_b1"); map("gate b6", "gate_b6");
        map("boarding", "gate_b6");
        map("terminal", "terminal2_exit");
        map("departure","gate_b6");
        map("arrival",  "terminal2_exit");
        map("airport",  "airport_info");

        // mall
        map("food court", "food_court");
        map("restaurant", "food_court");
        map("parking",    "parking");
        map("mall",       "food_court");
        map("exit a",     "mall_exit_a");
        map("exit b",     "mall_exit_b");

        // metro
        map("metro",      "metro_platform1");
        map("blue line",  "metro_platform1");
        map("miyapur",    "metro_platform2");
        map("lb nagar",   "metro_platform1");

        // bus
        map("bus stop",   "bus_stop_14");
        map("bus",        "bus_stop_14");

        // emergency exits
        map("emergency exit", "exit_east");
        map("fire exit",      "exit_east");
        map("exit east",      "exit_east");
        map("exit west",      "exit_west");
        map("exit north",     "exit_north");
        map("exit",           "exit_east");
        map("evacuate",       "exit_east");
    }

    private void map(String keyword, String destinationId) {
        List<String> ids = keywordMap.computeIfAbsent(keyword.toLowerCase(),
                k -> new ArrayList<>());
        ids.add(destinationId);
    }

    // ── Public API ─────────────────────────────────────────────────────────

    /** Find the best matching destination from an OCR text string. */
    public Destination findByOCRText(String ocrText) {
        if (ocrText == null || ocrText.isEmpty()) return null;
        String lower = ocrText.toLowerCase();

        // Try longest keyword match first (most specific)
        String bestKeyword = null;
        int    bestLen     = 0;
        for (String kw : keywordMap.keySet()) {
            if (lower.contains(kw) && kw.length() > bestLen) {
                bestKeyword = kw;
                bestLen     = kw.length();
            }
        }

        if (bestKeyword != null) {
            List<String> ids = keywordMap.get(bestKeyword);
            if (ids != null && !ids.isEmpty()) {
                return findById(ids.get(0));
            }
        }
        return null;
    }

    public Destination findById(String id) {
        for (Destination d : destinations) {
            if (d.getId().equals(id)) return d;
        }
        return null;
    }

    /** Find closest destination to user from given category. */
    public Destination findNearest(double userLat, double userLng, Category category) {
        Destination nearest = null;
        float minDist = Float.MAX_VALUE;
        for (Destination d : destinations) {
            if (category != null && d.getCategory() != category) continue;
            float dist = com.holocomm.navigation.NavigationEngine
                    .calculateDistance(userLat, userLng, d.getLatitude(), d.getLongitude());
            if (dist < minDist) { minDist = dist; nearest = d; }
        }
        return nearest;
    }

    /** Find all destinations within radius (metres). */
    public List<Destination> findNearby(double userLat, double userLng, float radiusM) {
        List<Destination> result = new ArrayList<>();
        for (Destination d : destinations) {
            float dist = com.holocomm.navigation.NavigationEngine
                    .calculateDistance(userLat, userLng, d.getLatitude(), d.getLongitude());
            if (dist <= radiusM) result.add(d);
        }
        return result;
    }

    public List<Destination> getAll() { return destinations; }

    /** Add a new destination at runtime (from Firebase sync). */
    public void addDestination(Destination d) { destinations.add(d); }
}
