import 'package:flutter/material.dart';

void main() {
  runApp(const IWantApp());
}

enum AppLanguage {
  en('EN', 'English'),
  kn('KN', 'ಕನ್ನಡ'),
  hi('HI', 'हिंदी'),
  te('TE', 'తెలుగు'),
  ta('TA', 'தமிழ்'),
  ml('ML', 'മലയാളം');

  final String code;
  final String displayName;
  const AppLanguage(this.code, this.displayName);
}

class IWantApp extends StatefulWidget {
  const IWantApp({super.key});

  @override
  State<IWantApp> createState() => _IWantAppState();
}

class _IWantAppState extends State<IWantApp> {
  bool isDarkMode = true;
  AppLanguage currentLang = AppLanguage.en;

  void toggleTheme() {
    setState(() {
      isDarkMode = !isDarkMode;
    });
  }

  void setLanguage(AppLanguage lang) {
    setState(() {
      currentLang = lang;
    });
  }

  @override
  Widget build(BuildContext context) {
    final gold = isDarkMode ? const Color(0xFFEAB308) : const Color(0xFFB45309);
    final bg = isDarkMode ? const Color(0xFF0B0B0C) : const Color(0xFFF8F9FA);
    final cardBg = isDarkMode ? const Color(0xFF151517) : Colors.white;
    final textPrimary = isDarkMode ? Colors.white : const Color(0xFF141414);
    final textSecondary = isDarkMode ? const Color(0xFFA1A1AA) : const Color(0xFF525252);
    final borderColor = isDarkMode ? const Color(0xFF27272A) : const Color(0xFFE4E4E7);

    return MaterialApp(
      title: 'I WANT • ONE SEARCH. MANY OPTIONS. CHOOSE THE BEST.',
      debugShowCheckedModeBanner: false,
      themeMode: isDarkMode ? ThemeMode.dark : ThemeMode.light,
      darkTheme: ThemeData.dark().copyWith(
        scaffoldBackgroundColor: bg,
        colorScheme: ColorScheme.dark(
          primary: gold,
          surface: cardBg,
          onSurface: textPrimary,
        ),
      ),
      theme: ThemeData.light().copyWith(
        scaffoldBackgroundColor: bg,
        colorScheme: ColorScheme.light(
          primary: gold,
          surface: cardBg,
          onSurface: textPrimary,
        ),
      ),
      home: IWantHomeScreen(
        isDarkMode: isDarkMode,
        currentLang: currentLang,
        gold: gold,
        bg: bg,
        cardBg: cardBg,
        textPrimary: textPrimary,
        textSecondary: textSecondary,
        borderColor: borderColor,
        onToggleTheme: toggleTheme,
        onSelectLanguage: setLanguage,
      ),
    );
  }
}

class CatalogItem {
  final String id;
  final String categoryKey;
  final String subType;
  final String title;
  final String priceText;
  final String source;
  final String badge;
  final String analysis;
  final String bestValuePlatform;
  final String aiSuggestion;
  final bool isAiPick;
  final List<Map<String, String>> quotes;

  CatalogItem({
    required this.id,
    required this.categoryKey,
    required this.subType,
    required this.title,
    required this.priceText,
    required this.source,
    required this.badge,
    required this.analysis,
    this.bestValuePlatform = '',
    this.aiSuggestion = '',
    this.isAiPick = false,
    required this.quotes,
  });
}

class IWantHomeScreen extends StatefulWidget {
  final bool isDarkMode;
  final AppLanguage currentLang;
  final Color gold;
  final Color bg;
  final Color cardBg;
  final Color textPrimary;
  final Color textSecondary;
  final Color borderColor;
  final VoidCallback onToggleTheme;
  final ValueChanged<AppLanguage> onSelectLanguage;

  const IWantHomeScreen({
    super.key,
    required this.isDarkMode,
    required this.currentLang,
    required this.gold,
    required this.bg,
    required this.cardBg,
    required this.textPrimary,
    required this.textSecondary,
    required this.borderColor,
    required this.onToggleTheme,
    required this.onSelectLanguage,
  });

  @override
  State<IWantHomeScreen> createState() => _IWantHomeScreenState();
}

class _IWantHomeScreenState extends State<IWantHomeScreen> {
  final TextEditingController searchController = TextEditingController();
  String searchQuery = '';
  String activeCategory = 'travels';
  String activeSubFilter = 'all';
  int activeTab = 0;
  String mediaSearchStatus = '';

  List<Map<String, String>> savedCarts = [];
  List<Map<String, String>> savedItems = [];
  List<Map<String, String>> priceAlerts = [];
  List<Map<String, String>> askedQuotations = [];
  List<Map<String, String>> backendDeletionQueue = [];

  final Map<AppLanguage, Map<String, String>> translations = {
    AppLanguage.en: {
      'tagline': 'ONE SEARCH. MANY OPTIONS. CHOOSE THE BEST.',
      'searchHint': 'Ask AI what you want (e.g. Rameshwaram Cafe, Moto g57, TVS Raider, AquaPure)...',
      'categoriesTitle': 'Explore Category Portals (3x3 Grid)',
      'savedHub': 'Saved Hub',
      'reports': 'Enquiries & Reports',
      'profile': 'Profile',
      'home': 'Home',
    },
    AppLanguage.kn: {
      'tagline': 'ಒಂದು ಸರ್ಚ್. ಹಲವು ಆಯ್ಕೆಗಳು. ಅತ್ಯುತ್ತಮ ಆಯ್ಕೆ ಮಾಡಿ.',
      'searchHint': 'AI ಯನ್ನು ಕೇಳಿ (ಉದಾ: ರಾಮೇಶ್ವರಂ ಕೆಫೆ, ಮೋಟೋ g57, ಟಿವಿಎಸ್ ರೈಡರ್)...',
      'categoriesTitle': 'ವಿಭಾಗಗಳು & ಪೋರ್ಟಲ್‌ಗಳು (3x3 ಗ್ರಿಡ್)',
      'savedHub': 'ಉಳಿಸಲಾದ ಹಬ್',
      'reports': 'ವರದಿಗಳು',
      'profile': 'ಪ್ರೊಫೈಲ್',
      'home': 'ಹೋಮ್',
    },
    AppLanguage.hi: {
      'tagline': 'एक खोज। अनेक विकल्प। सर्वश्रेष्ठ चुनें।',
      'searchHint': 'AI से पूछें (उदा: Rameshwaram Cafe, Moto g57, TVS Raider)...',
      'categoriesTitle': 'श्रेणियाँ और पोर्टल',
      'savedHub': 'सेव किया गया',
      'reports': 'रिपोर्ट्स',
      'profile': 'प्रोफ़ाइल',
      'home': 'होम',
    },
    AppLanguage.te: {
      'tagline': 'ఒక శోధన. అనేక ఎంపికలు. ఉత్తమమైనదాన్ని ఎంచుకోండి.',
      'searchHint': 'మీకు కావలసినది AI ని అడగండి (ఉదా: Rameshwaram Cafe, Moto g57)...',
      'categoriesTitle': 'ವರ್ಗಗಳು & ಪೋರ್ಟಲ್‌ಗಳು',
      'savedHub': 'సేవ్ చేసినవి',
      'reports': 'నివేదికలు',
      'profile': 'ಪ್ರೊಫೈಲ್',
      'home': 'ಹೋಮ್',
    },
    AppLanguage.ta: {
      'tagline': 'ஒரு தேடல். பல አማர்வுகள். சிறந்ததைத் தேர்ந்தெடுக்கவும்.',
      'searchHint': 'AI இடம் கேட்கவும் (எ.கா. Rameshwaram Cafe, Moto g57)...',
      'categoriesTitle': 'பிரிவுகள் மற்றும் போர்ட்டல்கள்',
      'savedHub': 'சேமிக்கப்பட்டவை',
      'reports': 'அறிக்கைகள்',
      'profile': 'சுயವಿவரಂ',
      'home': 'முகப்பு',
    },
    AppLanguage.ml: {
      'tagline': 'ഒരു തിരച്ചിൽ. നിരവധിയായ ഓപ്ഷനുകൾ. മികച്ചത് തിരഞ്ഞെടുക്കുക.',
      'searchHint': 'AI-യോട് ചോദിക്കുക (ഉദാ: Rameshwaram Cafe, Moto g57)...',
      'categoriesTitle': 'വിഭാഗങ്ങളും പോർട്ടലുകളും',
      'savedHub': 'സേവ് ചെയ്തവ',
      'reports': 'റിപ്പോർട്ടുകൾ',
      'profile': 'ಪ್ರೊಫೈಲ್',
      'home': 'ಹೋಮ್',
    },
  };

  final List<CatalogItem> catalog = [
    // --- 1. TRAVELS, CABS, FLIGHTS & STAYS ---
    CatalogItem(
      id: 'tr_cab_1',
      categoryKey: 'travels',
      subType: 'cabs',
      title: 'City Ride • Koramangala to Kempegowda International Airport (42 km)',
      priceText: '₹580',
      source: 'Ola Cabs vs. Uber vs. Rapido Cab Direct Comparison',
      badge: '★ AI PICK: Rapido Cab (₹580)',
      bestValuePlatform: 'Rapido Cab (Zero Peak Surge Charge - Net ₹580)',
      aiSuggestion: 'AI PICK SUGGESTION: Rapido Cab saves ₹190 with zero airport toll markup.',
      analysis: 'Sedan AC Cab • Free toll advice • 4 mins driver ETA',
      isAiPick: true,
      quotes: [
        {'dealer': 'Rapido Cab Direct', 'price': '₹580', 'eta': '4 Mins Pickup', 'note': 'BEST VALUE: Zero surge rate • Fixed fare', 'isBest': 'true'},
        {'dealer': 'Uber Go / Sedan', 'price': '₹690', 'eta': '3 Mins Pickup', 'note': 'Includes 1.2x surge multiplier', 'isBest': 'false'},
        {'dealer': 'Ola Cabs Prime AC', 'price': '₹740', 'eta': '5 Mins Pickup', 'note': 'Includes 1.3x peak airport surge', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'tr_hotel_1',
      categoryKey: 'travels',
      subType: 'stays',
      title: 'Goa Coastal Beachfront Resort • Premium Sea View Suite with Breakfast',
      priceText: '₹4,850/night',
      source: 'Booking.com vs. Agoda vs. MakeMyTrip vs. Direct Resort Booking',
      badge: '★ AI PICK: Direct Resort (₹4,850)',
      bestValuePlatform: 'Direct Resort Booking (Save ₹950 + Free Buffet Breakfast)',
      aiSuggestion: 'AI PICK SUGGESTION: Direct resort booking saves ₹950 + free early check-in.',
      analysis: 'Direct Beachfront (50m walk) • Infinity Pool • Free Breakfast & Wi-Fi',
      isAiPick: true,
      quotes: [
        {'dealer': 'Direct Resort Official Website', 'price': '₹4,850/night', 'eta': 'Instant Confirmation', 'note': 'BEST VALUE: Free shuttle + buffet breakfast', 'isBest': 'true'},
        {'dealer': 'MakeMyTrip Hotels', 'price': '₹5,200/night', 'eta': 'Instant Confirmation', 'note': 'Includes ₹350 platform service charge', 'isBest': 'false'},
        {'dealer': 'Agoda Stays', 'price': '₹5,400/night', 'eta': 'Instant Confirmation', 'note': 'Room only (Breakfast ₹650 extra)', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'tr_bus_1',
      categoryKey: 'travels',
      subType: 'buses',
      title: 'Bengaluru to Hyderabad • Volvo Multi-Axle AC Sleeper',
      priceText: '₹1,150',
      source: 'redBus vs. AbhiBus vs. MakeMyTrip vs. KSRTC / KAC Direct',
      badge: '★ AI PICK: AbhiBus (₹1,150)',
      bestValuePlatform: 'AbhiBus (Flat ₹180 Instant Code + Zero Convenience Fee)',
      aiSuggestion: 'AI PICK SUGGESTION: Zero service fee on AbhiBus saves ₹180.',
      analysis: 'Live GPS Tracking • Pillow & Blanket • Overnight 9-hr Journey SLA',
      isAiPick: true,
      quotes: [
        {'dealer': 'AbhiBus Booking App', 'price': '₹1,150', 'eta': 'Departs 10:00 PM', 'note': 'BEST VALUE: Flat ₹180 discount + zero fee', 'isBest': 'true'},
        {'dealer': 'KSRTC Direct Official', 'price': '₹1,210', 'eta': 'Departs 09:30 PM', 'note': 'Government KSRTC Swift Sleeper', 'isBest': 'false'},
        {'dealer': 'redBus App', 'price': '₹1,320', 'eta': 'Departs 10:15 PM', 'note': 'Includes ₹45 agent convenience charge', 'isBest': 'false'},
      ],
    ),

    // --- 2. FOOD DELIVERY APP PORTAL ---
    CatalogItem(
      id: 'food_1',
      categoryKey: 'food',
      subType: 'biryani',
      title: 'Meghana Foods • Special Chicken Biryani (Family Pack)',
      priceText: '₹290',
      source: 'Top Pick Restaurant: Meghana Foods • Best App: Ownly / Direct Restaurant vs. Swiggy vs. Zomato',
      badge: '★ BEST APP: Ownly / Direct (Save ₹65)',
      bestValuePlatform: 'Ownly / Direct Restaurant (Save ₹65 vs. Swiggy/Zomato)',
      aiSuggestion: 'TOP RESTAURANT PICK: Meghana Foods • BEST APP: Ownly / Direct at ₹290 (saves ₹65 vs Swiggy/Zomato).',
      analysis: 'Top Restaurant Pick: Meghana Foods • Hot thermal packing • 30 min SLA',
      isAiPick: true,
      quotes: [
        {'dealer': 'Meghana Foods / Direct via Ownly (Best App)', 'price': '₹290', 'eta': '30 Mins', 'note': 'BEST RESTAURANT & BEST APP: Free extra salan + zero surge fee', 'isBest': 'true'},
        {'dealer': 'Swiggy Delivery', 'price': '₹348', 'eta': '35 Mins', 'note': 'Includes ₹35 packaging + platform fee', 'isBest': 'false'},
        {'dealer': 'Zomato Delivery', 'price': '₹355', 'eta': '38 Mins', 'note': 'Includes ₹45 delivery + rain surge fee', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'food_mutton_biryani',
      categoryKey: 'food',
      subType: 'biryani',
      title: 'Mutton Biryani (Nati / Donne / Hyderabadi Dum)',
      priceText: '₹380',
      source: 'Top Pick Restaurant: Shivaji Military / Nagarjuna Style • Best App: Direct / Ownly vs. Zomato vs. Swiggy',
      badge: '★ BEST APP: Direct / Ownly (Save ₹80)',
      bestValuePlatform: 'Direct Restaurant / Ownly (Save ₹80 vs. Zomato/Swiggy)',
      aiSuggestion: 'TOP RESTAURANT PICK: Shivaji Military / Nagarjuna • BEST APP: Direct / Ownly at ₹380.',
      analysis: 'Tender Mutton • Authentic Nati/Hyderabadi spices • Zero rain surge fee',
      isAiPick: true,
      quotes: [
        {'dealer': 'Shivaji Military / Direct via Ownly (Best App)', 'price': '₹380', 'eta': '30 Mins', 'note': 'BEST RESTAURANT & BEST APP: Lowest bill, zero surge', 'isBest': 'true'},
        {'dealer': 'Zomato Delivery', 'price': '₹455', 'eta': '35 Mins', 'note': 'Includes ₹45 packaging + surge fee', 'isBest': 'false'},
        {'dealer': 'Swiggy Delivery', 'price': '₹460', 'eta': '38 Mins', 'note': 'Includes platform fee + delivery charge', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'food_rameshwaram_dosa',
      categoryKey: 'food',
      subType: 'tiffin',
      title: 'The Rameshwaram Cafe • Ghee Podi Masala Dosa & Filter Coffee',
      priceText: '₹160',
      source: 'Top Pick Restaurant: The Rameshwaram Cafe • Best App: Direct Counter / Ownly vs. Swiggy vs. Zomato',
      badge: '★ BEST APP: Direct Counter / Ownly (Save ₹65)',
      bestValuePlatform: 'Ownly / Direct Counter (Save ₹65 vs. Swiggy/Zomato)',
      aiSuggestion: 'TOP RESTAURANT PICK: The Rameshwaram Cafe • BEST APP: Direct / Ownly at ₹160 (saves ₹65).',
      analysis: 'Pure desi ghee roast • Podi masala secret blend • 20 min pickup SLA',
      isAiPick: true,
      quotes: [
        {'dealer': 'The Rameshwaram Cafe / Direct Counter via Ownly', 'price': '₹160', 'eta': '20 Mins', 'note': 'BEST RESTAURANT & BEST APP: Zero packaging markup & hot delivery', 'isBest': 'true'},
        {'dealer': 'Swiggy Delivery', 'price': '₹218', 'eta': '25 Mins', 'note': 'Includes ₹35 delivery + ₹18 packing', 'isBest': 'false'},
        {'dealer': 'Zomato Delivery', 'price': '₹225', 'eta': '28 Mins', 'note': 'Includes platform & rain surge fee', 'isBest': 'false'},
      ],
    ),

    // --- 3. SMARTPHONES, LAPTOPS & ELECTRONICS ---
    CatalogItem(
      id: 'elec_1',
      categoryKey: 'electronics',
      subType: 'smartphones',
      title: 'Moto g57 5G (8GB RAM / 128GB - Snapdragon Processor)',
      priceText: '₹20,899',
      source: 'Flipkart vs. Amazon India vs. Nearby Store • Koramangala',
      badge: '★ AI PICK: Flipkart (₹20,899)',
      bestValuePlatform: 'Flipkart Deals (Flat ₹1,100 Bank Offer + Free Delivery)',
      aiSuggestion: 'AI PICK SUGGESTION: Flipkart bank offer gives lowest price at ₹20,899.',
      analysis: '7000mAh battery • 50MP Sony OIS camera • 1-yr Motorola brand warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Flipkart Super Deals', 'price': '₹20,899', 'eta': 'Tomorrow', 'note': 'BEST VALUE: Flat ₹1,100 bank discount', 'isBest': 'true'},
        {'dealer': 'Amazon India', 'price': '₹21,999', 'eta': '2 Days', 'note': 'Exchange bonus up to ₹3,000', 'isBest': 'false'},
        {'dealer': 'Nearby Brand Store (Koramangala)', 'price': '₹21,499', 'eta': 'Instant Pickup', 'note': 'Includes free tempered glass + back cover', 'isBest': 'false'},
      ],
    ),

    // --- 4. BIKES, CARS & VEHICLES ---
    CatalogItem(
      id: 'veh_1',
      categoryKey: 'vehicles',
      subType: 'bikes',
      title: 'Honda SP 125 • Disc Spec',
      priceText: '₹1,04,500',
      source: 'Verified Showroom • Indiranagar, Bengaluru',
      badge: '★ AI PICK: Ananda Honda',
      bestValuePlatform: 'Ananda Honda (First Year Roadside Assist Included)',
      aiSuggestion: 'AI PICK SUGGESTION: Ananda Honda includes first year roadside assist + immediate delivery.',
      analysis: 'Avg service ₹950/interval • 65 kmpl • 5-yr engine warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Ananda Honda (Indiranagar)', 'price': '₹1,03,800', 'eta': 'Immediate', 'note': 'BEST VALUE: First year roadside assist included', 'isBest': 'true'},
        {'dealer': 'Surakshaa Motors (HSR Layout)', 'price': '₹1,04,500', 'eta': '2 Days', 'note': 'Free helmet + seat cover', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'veh_2',
      categoryKey: 'vehicles',
      subType: 'cars',
      title: 'Maruti Suzuki Brezza / Tata Nexon Compact SUV',
      priceText: '₹9,85,000',
      source: 'Multi-Dealer On-Road Matrix • KA-01 to KA-61 RTO • EMI',
      badge: '★ AI PICK: Pratham Motors Bellandur',
      bestValuePlatform: 'Pratham Motors Bellandur (₹25K Bonus + Free Basic Kit)',
      aiSuggestion: 'AI PICK SUGGESTION: Pratham Motors offers ₹25,000 corporate + exchange bonus with 0% fee.',
      analysis: '5-Star safety • 360° camera • Corporate & exchange bonus',
      isAiPick: true,
      quotes: [
        {'dealer': 'Pratham Motors Bellandur', 'price': '₹9,85,000', 'eta': '3 Days', 'note': 'BEST VALUE: ₹25K bonus + free basic kit', 'isBest': 'true'},
        {'dealer': 'Kropex Auto Koramangala', 'price': '₹9,98,500', 'eta': '5 Days', 'note': 'Includes 3-yr extended warranty', 'isBest': 'false'},
      ],
    ),

    // --- 5. WATER DELIVERY APP ---
    CatalogItem(
      id: 'water_1',
      categoryKey: 'water',
      subType: 'cans',
      title: '20L ISI-Certified RO Drinking Water Can (Doorstep Delivery)',
      priceText: '₹35 / can',
      source: 'AquaPure Plant vs. Bisleri 20L vs. Local Distributor',
      badge: '★ AI PICK: AquaPure Plant Direct',
      bestValuePlatform: 'AquaPure Plant Direct (TDS 65 ppm • 30-min Doorstep Drop)',
      aiSuggestion: 'AI PICK SUGGESTION: Direct plant delivery saves ₹40 per can vs branded jars.',
      analysis: 'TDS 65 ppm verified • Daily 7 AM slot • Free lift delivery',
      isAiPick: true,
      quotes: [
        {'dealer': 'AquaPure Plant Direct', 'price': '₹35 / can', 'eta': 'Daily 7:00 AM', 'note': 'BEST VALUE: TDS 65 ppm • 30-min doorstep drop', 'isBest': 'true'},
        {'dealer': 'Local Authorized Depot', 'price': '₹45 / can', 'eta': 'Same Day Morning', 'note': 'Same-day morning delivery', 'isBest': 'false'},
        {'dealer': 'Bisleri 20L Sealed Jar', 'price': '₹75 / can', 'eta': 'Scheduled Slot', 'note': 'Tamper-proof seal • Scheduled slot', 'isBest': 'false'},
      ],
    ),

    // --- 6. CONSTRUCTION MATERIALS ---
    CatalogItem(
      id: 'const_1',
      categoryKey: 'construction',
      subType: 'cement',
      title: 'UltraTech / ACC OPC 53 Grade Cement (50 kg Bag)',
      priceText: '₹365 / bag',
      source: 'Peenya Yard Direct vs. Yelahanka Depot vs. Local Hardware',
      badge: '★ AI PICK: Peenya Wholesale Yard',
      bestValuePlatform: 'Peenya Wholesale Yard (Free Unloading within 15 km)',
      aiSuggestion: 'AI PICK SUGGESTION: Free tipper unloading within 15 km on 50+ bags.',
      analysis: 'Fresh batch (<15 days) • Free tipper unloading • GST invoice',
      isAiPick: true,
      quotes: [
        {'dealer': 'Peenya Wholesale Yard', 'price': '₹365 / bag', 'eta': 'Same Day', 'note': 'BEST VALUE: Free unloading within 15 km', 'isBest': 'true'},
        {'dealer': 'Yelahanka Builders Hub', 'price': '₹378 / bag', 'eta': 'Tomorrow', 'note': 'Same-day dispatch + GST bill', 'isBest': 'false'},
      ],
    ),

    // --- 7. HOME SERVICES & REPAIRS ---
    CatalogItem(
      id: 'hs_1',
      categoryKey: 'home_services',
      subType: 'appliances',
      title: 'Split / Window AC Foam-Jet Service & Gas Pressure Check',
      priceText: '₹499',
      source: 'Urban Company vs. NoBroker vs. Verified Local Technician',
      badge: '★ AI PICK: Verified Local Pro',
      bestValuePlatform: 'Verified Local Pro (30-Day Rework Warranty Included)',
      aiSuggestion: 'AI PICK SUGGESTION: Includes fixed spare-part rate card + 30-day rework warranty at ₹499.',
      analysis: 'Eco foam-jet cleaning • 30-day rework warranty • Verified ID tech',
      isAiPick: true,
      quotes: [
        {'dealer': 'Verified Local Pro (30-Day Warranty)', 'price': '₹499', 'eta': 'Same Day Slot', 'note': 'BEST VALUE: Fixed rate card + 30-day rework guarantee', 'isBest': 'true'},
        {'dealer': 'NoBroker Home Services', 'price': '₹649', 'eta': 'Scheduled Slot', 'note': 'Includes inspection charge', 'isBest': 'false'},
        {'dealer': 'Urban Company', 'price': '₹799', 'eta': 'Standard Slot', 'note': 'Base service fee + spares extra', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'hs_2',
      categoryKey: 'home_services',
      subType: 'electrician',
      title: 'Electrician, Plumber & Inverter / UPS Setup (Doorstep Visit)',
      priceText: '₹199',
      source: 'Transparent Labor + Part Breakdown • Zero Hidden Visit Fee',
      badge: '★ AI PICK: 60-Min Doorstep Visit',
      bestValuePlatform: 'I WANT Verified Technician (Inspection Fee Waived on Booking)',
      aiSuggestion: 'AI PICK SUGGESTION: Flat ₹199 inspection fee waived if major work is booked.',
      analysis: '60-min SLA dispatch • Uniformed technician • Safety certified',
      isAiPick: true,
      quotes: [
        {'dealer': 'I WANT Verified Technician', 'price': '₹199', 'eta': '60 Mins', 'note': 'BEST VALUE: Visit fee waived if work booked', 'isBest': 'true'},
        {'dealer': 'Urban Company', 'price': '₹299', 'eta': 'Scheduled Slot', 'note': 'Standard visitation charge', 'isBest': 'false'},
      ],
    ),

    // --- 8. RENTAL HOUSES, PGS & PACKERS ---
    CatalogItem(
      id: 'rp_1',
      categoryKey: 'rentals_pg',
      subType: 'houses',
      title: '2BHK Semi-Furnished Independent Floor (Yelahanka / HSR Layout)',
      priceText: '₹18,500/mo',
      source: 'Direct Owner vs. NoBroker vs. Local Broker (Zero Brokerage)',
      badge: '★ AI PICK: Direct Owner (0 Brokerage)',
      bestValuePlatform: 'Direct Owner Listing (Save ₹18,500 upfront brokerage)',
      aiSuggestion: 'AI PICK SUGGESTION: Direct owner contact saves 1 month rent (₹18,500) in broker commission.',
      analysis: 'Zero Brokerage • Cauvery Water + Borewell • Deposit 3 Months',
      isAiPick: true,
      quotes: [
        {'dealer': 'Direct Owner Listing', 'price': '₹18,500/mo', 'eta': 'Immediate Move-In', 'note': 'BEST VALUE: Zero brokerage fee', 'isBest': 'true'},
        {'dealer': 'NoBroker Paid Plan', 'price': '₹18,500/mo', 'eta': 'Instant Contact', 'note': 'Includes ₹999 plan fee', 'isBest': 'false'},
        {'dealer': 'Local Real Estate Broker', 'price': '₹18,500/mo', 'eta': 'On-Site Visit', 'note': 'Requires 1 month rent commission (₹18,500)', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'rp_3',
      categoryKey: 'rentals_pg',
      subType: 'packers',
      title: 'Within-City 1BHK / 2BHK House Shifting (Tata Ace + 2 Helpers)',
      priceText: '₹2,850',
      source: 'Porter vs. NoBroker Packers vs. Local Tempo',
      badge: '★ AI PICK: Porter / Direct Mini-Truck',
      bestValuePlatform: 'Porter Mini-Truck + 2 Helpers (All-Inclusive City Quote)',
      aiSuggestion: 'AI PICK SUGGESTION: Porter + 2 helpers gives lowest all-inclusive shifting quote at ₹2,850.',
      analysis: 'GPS tracked vehicle • Includes loading & unloading • Bubble wrap optional',
      isAiPick: true,
      quotes: [
        {'dealer': 'Porter Mini-Truck + 2 Helpers', 'price': '₹2,850', 'eta': 'Same Day Slot', 'note': 'BEST VALUE: All-inclusive city shifting rate', 'isBest': 'true'},
        {'dealer': 'NoBroker Packers & Movers', 'price': '₹3,690', 'eta': 'Scheduled Slot', 'note': 'Includes premium packing', 'isBest': 'false'},
      ],
    ),

    // --- 9. GROCERIES & QUICK COMMERCE ---
    CatalogItem(
      id: 'gr_1',
      categoryKey: 'groceries',
      subType: 'staples',
      title: '25 kg Sona Masoori Steam Rice + 5L Sunflower Oil + Dal Combo',
      priceText: '₹2,180',
      source: 'BigBasket vs. Blinkit vs. Zepto vs. Swiggy Instamart',
      badge: '★ AI PICK: BigBasket / Wholesale',
      bestValuePlatform: 'BigBasket Wholesale Slot (Save ₹245 over 10-min quick apps)',
      aiSuggestion: 'AI PICK SUGGESTION: BigBasket bulk staple slot saves ₹245 over 10-minute quick apps.',
      analysis: 'Free delivery on bulk cart • Verified quality grain • Doorstep drop',
      isAiPick: true,
      quotes: [
        {'dealer': 'BigBasket / Local Kirana', 'price': '₹2,180', 'eta': 'Tomorrow Morning', 'note': 'BEST VALUE: Zero small-cart fee & bulk price', 'isBest': 'true'},
        {'dealer': 'Zepto SuperSaver', 'price': '₹2,340', 'eta': '10 Mins', 'note': 'Includes ₹15 handling fee', 'isBest': 'false'},
        {'dealer': 'Swiggy Instamart', 'price': '₹2,425', 'eta': '12 Mins', 'note': 'Includes surge & small cart fee', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'gr_2',
      categoryKey: 'groceries',
      subType: 'dairy',
      title: 'Daily Morning Nandini Milk, Curd, Bread & Eggs Basket',
      priceText: '₹195',
      source: 'Zero Handling Fee Comparison • 7 AM Morning Delivery',
      badge: '★ AI PICK: Zepto / Subscription',
      bestValuePlatform: 'Daily Morning Subscription (Zero Handling & Free Drop)',
      aiSuggestion: 'AI PICK SUGGESTION: Zero delivery & handling fee at ₹195 total basket.',
      analysis: 'Fresh daily batch • Guaranteed 7 AM doorstep delivery',
      isAiPick: true,
      quotes: [
        {'dealer': 'Morning Subscription / Kirana', 'price': '₹195', 'eta': '7:00 AM Daily', 'note': 'BEST VALUE: Zero small-cart fee', 'isBest': 'true'},
        {'dealer': 'Zepto Quick', 'price': '₹214', 'eta': '10 Mins', 'note': 'Includes surge & handling', 'isBest': 'false'},
      ],
    ),
  ];

  List<CatalogItem> get filteredCatalog {
    return catalog.where((item) {
      final matchesCat = activeCategory == 'all' || item.categoryKey == activeCategory;
      final q = searchQuery.toLowerCase().trim();
      final matchesSearch = q.isEmpty ||
          item.title.toLowerCase().contains(q) ||
          item.source.toLowerCase().contains(q) ||
          item.badge.toLowerCase().contains(q) ||
          item.bestValuePlatform.toLowerCase().contains(q);

      bool matchesSub = true;
      if (activeSubFilter != 'all') {
        matchesSub = item.subType == activeSubFilter;
      }

      return matchesCat && matchesSearch && matchesSub;
    }).toList();
  }

  void lockQuote(String title, String dealer, String price) {
    setState(() {
      askedQuotations.add({'title': title, 'dealer': dealer, 'price': price, 'date': 'Today'});
    });
    Navigator.of(context).pop();
    setState(() {
      activeTab = 1;
    });
  }

  void requestBackendDeletion(String emailOrPhone) {
    setState(() {
      backendDeletionQueue.add({
        'user': emailOrPhone,
        'status': 'LOGGED_AND_SAVED_IN_BACKEND',
        'timestamp': DateTime.now().toString(),
      });
    });
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          widget.currentLang == AppLanguage.kn
              ? 'ವೈಯಕ್ತಿಕ ಮಾಹಿತಿ ಅಳಿಸುವಿಕೆ ವಿನಂತಿ ಬ್ಯಾಕೆಂಡ್‌ನಲ್ಲಿ ಉಳಿಸಲಾಗಿದೆ.'
              : 'Personal data deletion request logged & saved in backend queue.',
        ),
        backgroundColor: Colors.redAccent,
      ),
    );
  }

  Widget _buildSubFilterChip(String label, String valueKey) {
    final isSelected = activeSubFilter == valueKey;
    return ChoiceChip(
      label: Text(label, style: TextStyle(fontSize: 11, color: isSelected ? Colors.black : widget.textPrimary, fontWeight: FontWeight.bold)),
      selected: isSelected,
      selectedColor: widget.gold,
      backgroundColor: widget.cardBg,
      onSelected: (selected) {
        setState(() {
          activeSubFilter = selected ? valueKey : 'all';
        });
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    final t = translations[widget.currentLang]!;

    return Scaffold(
      appBar: AppBar(
        backgroundColor: widget.bg,
        elevation: 0,
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Text(
                  'I WANT',
                  style: TextStyle(color: widget.gold, fontWeight: FontWeight.w900, fontSize: 22, letterSpacing: 1),
                ),
                const SizedBox(width: 8),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
                  decoration: BoxDecoration(
                    color: widget.gold.withValues(alpha: 0.15),
                    borderRadius: BorderRadius.circular(6),
                    border: Border.all(color: widget.gold.withValues(alpha: 0.4)),
                  ),
                  child: Text(
                    'WEB',
                    style: TextStyle(color: widget.gold, fontSize: 10, fontWeight: FontWeight.bold),
                  ),
                ),
              ],
            ),
            Text(
              t['tagline']!,
              style: TextStyle(color: widget.textSecondary, fontSize: 10, fontWeight: FontWeight.w500),
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: Icon(widget.isDarkMode ? Icons.wb_sunny : Icons.nightlight_round, color: widget.gold),
            onPressed: widget.onToggleTheme,
          ),
          PopupMenuButton<AppLanguage>(
            onSelected: widget.onSelectLanguage,
            icon: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(Icons.language, color: widget.gold, size: 18),
                const SizedBox(width: 4),
                Text(widget.currentLang.code, style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 12)),
              ],
            ),
            itemBuilder: (ctx) => AppLanguage.values.map((lang) {
              return PopupMenuItem<AppLanguage>(
                value: lang,
                child: Text(lang.displayName, style: const TextStyle(fontSize: 13, fontWeight: FontWeight.bold)),
              );
            }).toList(),
          ),
        ],
      ),
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: activeTab,
        onTap: (idx) => setState(() => activeTab = idx),
        selectedItemColor: widget.gold,
        unselectedItemColor: widget.textSecondary,
        backgroundColor: widget.cardBg,
        type: BottomNavigationBarType.fixed,
        items: [
          BottomNavigationBarItem(icon: const Icon(Icons.home), label: t['home']),
          BottomNavigationBarItem(
            icon: Badge(
              label: Text('${savedCarts.length + savedItems.length + priceAlerts.length + askedQuotations.length}'),
              child: const Icon(Icons.bookmark),
            ),
            label: t['savedHub'],
          ),
          BottomNavigationBarItem(icon: const Icon(Icons.assessment), label: t['reports']),
          BottomNavigationBarItem(icon: const Icon(Icons.person), label: t['profile']),
        ],
      ),
      body: IndexedStack(
        index: activeTab,
        children: [
          _buildHomeFeedTab(t),
          _buildSavedHubTab(t),
          _buildEnquiriesAndReportsTab(t),
          _buildProfileTab(t),
        ],
      ),
    );
  }

  // TAB 0: HOME / FEED
  Widget _buildHomeFeedTab(Map<String, String> t) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Voice & Camera Search Input Bar
          Row(
            children: [
              Expanded(
                child: TextField(
                  controller: searchController,
                  onChanged: (val) => setState(() => searchQuery = val),
                  style: TextStyle(color: widget.textPrimary, fontSize: 14),
                  decoration: InputDecoration(
                    hintText: t['searchHint'],
                    prefixIcon: Icon(Icons.auto_awesome, color: widget.gold),
                    filled: true,
                    fillColor: widget.cardBg,
                    contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
                    enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(16), borderSide: BorderSide(color: widget.gold.withValues(alpha: 0.5))),
                    focusedBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(16), borderSide: BorderSide(color: widget.gold, width: 2)),
                  ),
                ),
              ),
              const SizedBox(width: 6),

              // 🎤 Voice Search Button
              IconButton(
                onPressed: () {
                  setState(() {
                    mediaSearchStatus = widget.currentLang == AppLanguage.kn ? '🎤 ಉಚಿತ ಧ್ವನಿ ಹುಡುಕಾಟ ಸಕ್ರಿಯವಾಗಿದೆ...' : '🎤 Listening for voice search...';
                  });
                },
                icon: const Icon(Icons.mic, color: Color(0xFFEAB308)),
                style: IconButton.styleFrom(backgroundColor: widget.cardBg, padding: const EdgeInsets.all(12)),
              ),
              const SizedBox(width: 4),

              // 📷 Camera Search Button
              IconButton(
                onPressed: () {
                  setState(() {
                    mediaSearchStatus = widget.currentLang == AppLanguage.kn ? '📷 ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಲಾಗಿದೆ — ಸೂಕ್ತ ಆಫರ್‌ಗಳನ್ನು ತೋರಿಸಲಾಗುತ್ತಿದೆ' : '📷 Photo attached — Showing matching AI Picks';
                  });
                },
                icon: const Icon(Icons.camera_alt, color: Color(0xFFEAB308)),
                style: IconButton.styleFrom(backgroundColor: widget.cardBg, padding: const EdgeInsets.all(12)),
              ),
            ],
          ),

          if (mediaSearchStatus.isNotEmpty) ...[
            const SizedBox(height: 6),
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
              decoration: BoxDecoration(color: widget.gold.withValues(alpha: 0.15), borderRadius: BorderRadius.circular(8)),
              child: Text(mediaSearchStatus, style: TextStyle(color: widget.gold, fontSize: 11, fontWeight: FontWeight.bold)),
            ),
          ],
          const SizedBox(height: 20),

          Text(
            t['categoriesTitle']!,
            style: TextStyle(color: widget.textPrimary, fontSize: 18, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 12),

          // BALANCED 3x3 DESKTOP GRID (9 CATEGORY PORTALS)
          GridView.count(
            crossAxisCount: MediaQuery.of(context).size.width > 900 ? 3 : (MediaQuery.of(context).size.width > 600 ? 2 : 1),
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            crossAxisSpacing: 10,
            mainAxisSpacing: 10,
            childAspectRatio: 2.2,
            children: [
              _buildCategoryTile('Travels, Flights & Stays', 'Ola/Uber • Buses • Flights • Beach Hotels', Icons.directions_bus, 'travels'),
              _buildCategoryTile('Food Delivery App Portal', 'Zomato vs Swiggy vs Ownly vs Direct', Icons.fastfood, 'food'),
              _buildCategoryTile('Smartphones & Electronics', 'Flipkart vs Amazon vs Nearby Stores', Icons.devices, 'electronics'),
              _buildCategoryTile('Bikes, Cars & Vehicles', 'Showroom Quotes • Insurance & EMI', Icons.directions_car, 'vehicles'),
              _buildCategoryTile('Water Delivery App', '20L RO Cans & 6k/12k Tankers', Icons.water_drop, 'water'),
              _buildCategoryTile('Construction Materials', 'Cement, Steel TMT, Sand & Bricks', Icons.construction, 'construction'),
              _buildCategoryTile('Home Services & Repairs', 'Urban Company vs NoBroker vs Local Pro', Icons.build, 'home_services'),
              _buildCategoryTile('Rental Houses, PGs & Packers', 'Direct Owner 1BHK/2BHK, PGs & Packers', Icons.home, 'rentals_pg'),
              _buildCategoryTile('Groceries & Quick Commerce', 'Zepto vs Blinkit vs Instamart vs Kirana', Icons.shopping_cart, 'groceries'),
            ],
          ),
          const SizedBox(height: 16),

          // DYNAMIC TRAVELS & STAYS SUB-FILTER BAR
          if (activeCategory == 'travels') ...[
            Container(
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: widget.cardBg,
                borderRadius: BorderRadius.circular(14),
                border: Border.all(color: widget.gold.withValues(alpha: 0.4)),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Travels, Cabs, Flights & Stays Comparison Filters',
                    style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13),
                  ),
                  const SizedBox(height: 8),
                  SingleChildScrollView(
                    scrollDirection: Axis.horizontal,
                    child: Row(
                      children: [
                        _buildSubFilterChip('All Travels & Stays', 'all'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Ola, Uber & Rapido Cabs', 'cabs'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Hotels & Beach Stays', 'stays'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('AC Sleeper Buses', 'buses'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Airplane Flights', 'flights'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Train Tickets', 'trains'),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 16),
          ],

          // Active Listings Feed
          ListView.builder(
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            itemCount: filteredCatalog.length,
            itemBuilder: (ctx, idx) {
              final item = filteredCatalog[idx];
              return Container(
                margin: const EdgeInsets.only(bottom: 12),
                padding: const EdgeInsets.all(14),
                decoration: BoxDecoration(
                  color: widget.cardBg,
                  borderRadius: BorderRadius.circular(16),
                  border: Border.all(color: widget.borderColor),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Container(
                          padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
                          decoration: BoxDecoration(
                            color: widget.gold.withValues(alpha: 0.15),
                            borderRadius: BorderRadius.circular(6),
                            border: Border.all(color: widget.gold.withValues(alpha: 0.4)),
                          ),
                          child: Text(item.badge, style: TextStyle(color: widget.gold, fontSize: 10, fontWeight: FontWeight.bold)),
                        ),
                        Text(item.priceText, style: const TextStyle(color: Color(0xFF2E7D32), fontWeight: FontWeight.w900, fontSize: 15)),
                      ],
                    ),
                    const SizedBox(height: 6),
                    Text(item.title, style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 14)),
                    Text(item.source, style: TextStyle(color: widget.textSecondary, fontSize: 11)),
                    if (item.bestValuePlatform.isNotEmpty) ...[
                      const SizedBox(height: 6),
                      Container(
                        padding: const EdgeInsets.all(8),
                        decoration: BoxDecoration(
                          color: Colors.green.withValues(alpha: 0.12),
                          borderRadius: BorderRadius.circular(8),
                          border: Border.all(color: Colors.green.withValues(alpha: 0.3)),
                        ),
                        child: Text(
                          '★ Best Value: ${item.bestValuePlatform}',
                          style: const TextStyle(color: Color(0xFF2E7D32), fontSize: 11, fontWeight: FontWeight.bold),
                        ),
                      ),
                    ],
                    if (item.aiSuggestion.isNotEmpty) ...[
                      const SizedBox(height: 6),
                      Container(
                        padding: const EdgeInsets.all(8),
                        decoration: BoxDecoration(
                          color: Colors.amber.withValues(alpha: 0.12),
                          borderRadius: BorderRadius.circular(8),
                          border: Border.all(color: Colors.amber.withValues(alpha: 0.3)),
                        ),
                        child: Row(
                          children: [
                            const Icon(Icons.auto_awesome, color: Color(0xFFD4AF37), size: 14),
                            const SizedBox(width: 6),
                            Expanded(
                              child: Text(
                                item.aiSuggestion,
                                style: TextStyle(color: widget.textPrimary, fontSize: 11, fontWeight: FontWeight.bold),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ],
                    const SizedBox(height: 10),
                    Row(
                      children: [
                        Expanded(
                          child: ElevatedButton.icon(
                            onPressed: () => _showQuoteModal(item),
                            icon: const Icon(Icons.scale, size: 14),
                            label: const Text('Compare App Prices', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11)),
                            style: ElevatedButton.styleFrom(backgroundColor: widget.gold, foregroundColor: Colors.black),
                          ),
                        ),
                        const SizedBox(width: 8),
                        OutlinedButton(
                          onPressed: () {
                            setState(() {
                              savedItems.add({'title': item.title, 'price': item.priceText});
                            });
                            ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Saved to Saved Items tab')));
                          },
                          style: OutlinedButton.styleFrom(side: BorderSide(color: widget.gold)),
                          child: Text('Save', style: TextStyle(color: widget.gold, fontSize: 11, fontWeight: FontWeight.bold)),
                        ),
                      ],
                    )
                  ],
                ),
              );
            },
          )
        ],
      ),
    );
  }

  // TAB 1: SAVED HUB
  Widget _buildSavedHubTab(Map<String, String> t) {
    return DefaultTabController(
      length: 4,
      child: Scaffold(
        backgroundColor: widget.bg,
        appBar: AppBar(
          backgroundColor: widget.cardBg,
          elevation: 0,
          title: Text(t['savedHub']!, style: TextStyle(color: widget.textPrimary, fontSize: 16, fontWeight: FontWeight.bold)),
          bottom: TabBar(
            isScrollable: true,
            labelColor: widget.gold,
            unselectedLabelColor: widget.textSecondary,
            indicatorColor: widget.gold,
            tabs: const [
              Tab(text: 'Carts'),
              Tab(text: 'Saved Items'),
              Tab(text: 'Price Alerts'),
              Tab(text: 'Ask Quotation'),
            ],
          ),
        ),
        body: TabBarView(
          children: [
            ListView(
              padding: const EdgeInsets.all(16),
              children: [
                const Text('Active Bundled Carts', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 14)),
                const SizedBox(height: 8),
                Container(
                  padding: const EdgeInsets.all(14),
                  decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(12), border: Border.all(color: widget.borderColor)),
                  child: const Text('Cart 1: Rapido Cab to Airport + Goa Beachfront Resort (Ready for Checkout)', style: TextStyle(fontSize: 12)),
                ),
              ],
            ),
            ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: savedItems.length,
              itemBuilder: (ctx, i) => Container(
                margin: const EdgeInsets.only(bottom: 8),
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(12), border: Border.all(color: widget.borderColor)),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(savedItems[i]['title']!, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                    Text(savedItems[i]['price']!, style: const TextStyle(color: Color(0xFF2E7D32), fontWeight: FontWeight.bold, fontSize: 13)),
                  ],
                ),
              ),
            ),
            ListView(
              padding: const EdgeInsets.all(16),
              children: [
                Container(
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(12), border: Border.all(color: Colors.green.withValues(alpha: 0.3))),
                  child: const Text('🔔 Price Alert: Rapido Cab fare dropped to ₹580 for Airport route', style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Colors.green)),
                ),
              ],
            ),
            ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: askedQuotations.length,
              itemBuilder: (ctx, i) => Container(
                margin: const EdgeInsets.only(bottom: 8),
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(12), border: Border.all(color: widget.gold.withValues(alpha: 0.4))),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(askedQuotations[i]['title']!, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 13)),
                        Text(askedQuotations[i]['dealer']!, style: TextStyle(color: widget.textSecondary, fontSize: 11)),
                      ],
                    ),
                    Text(askedQuotations[i]['price']!, style: const TextStyle(color: Color(0xFF2E7D32), fontWeight: FontWeight.bold, fontSize: 13)),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }

  // TAB 2: ENQUIRIES & REPORTS
  Widget _buildEnquiriesAndReportsTab(Map<String, String> t) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(t['reports']!, style: TextStyle(color: widget.textPrimary, fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 12),
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(16), border: Border.all(color: widget.gold.withValues(alpha: 0.4))),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Icon(Icons.assessment, color: widget.gold),
                    const SizedBox(width: 8),
                    Text('Export Side-by-Side Travel & Stay Price Report', style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 14)),
                  ],
                ),
                const SizedBox(height: 8),
                Text(
                  'Download side-by-side cab breakdowns (Ola vs Uber vs Rapido), hotel price matrix (Booking.com vs Agoda vs Direct), and airline ticket comparisons.',
                  style: TextStyle(color: widget.textSecondary, fontSize: 12),
                ),
                const SizedBox(height: 12),
                ElevatedButton.icon(
                  onPressed: () {
                    ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Travel & Stay Price Report generated & downloaded.')));
                  },
                  icon: const Icon(Icons.download, size: 16),
                  label: const Text('Export Travel Price Report', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12)),
                  style: ElevatedButton.styleFrom(backgroundColor: widget.gold, foregroundColor: Colors.black),
                )
              ],
            ),
          )
        ],
      ),
    );
  }

  // TAB 3: PROFILE
  Widget _buildProfileTab(Map<String, String> t) {
    final TextEditingController deleteController = TextEditingController();
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(t['profile']!, style: TextStyle(color: widget.textPrimary, fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 16),
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(16), border: Border.all(color: widget.borderColor)),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text('User: Member Resident', style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 14)),
                const SizedBox(height: 4),
                Text('Status: Active Free Membership', style: TextStyle(color: widget.gold, fontSize: 12, fontWeight: FontWeight.bold)),
                Text('Backend Deletion Logs Saved: ${backendDeletionQueue.length} request(s)', style: TextStyle(color: widget.textSecondary, fontSize: 11)),
              ],
            ),
          ),
          const SizedBox(height: 20),

          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(16), border: Border.all(color: Colors.red.withValues(alpha: 0.4))),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Row(
                  children: [
                    Icon(Icons.delete_forever, color: Colors.red),
                    SizedBox(width: 8),
                    Text('Delete Personal Info (Backend Sync)', style: TextStyle(color: Colors.red, fontWeight: FontWeight.bold, fontSize: 14)),
                  ],
                ),
                const SizedBox(height: 8),
                Text(
                  'Request complete deletion of personal profile data. The deletion log is saved in the backend database queue for compliance.',
                  style: TextStyle(color: widget.textSecondary, fontSize: 12),
                ),
                const SizedBox(height: 12),
                TextField(
                  controller: deleteController,
                  style: TextStyle(color: widget.textPrimary, fontSize: 13),
                  decoration: InputDecoration(
                    hintText: 'Enter registered Phone / Email...',
                    hintStyle: TextStyle(color: widget.textSecondary, fontSize: 12),
                    filled: true,
                    fillColor: widget.bg,
                    contentPadding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
                    enabledBorder: OutlineInputBorder(borderRadius: BorderRadius.circular(10), borderSide: BorderSide(color: widget.borderColor)),
                  ),
                ),
                const SizedBox(height: 10),
                OutlinedButton(
                  onPressed: () {
                    if (deleteController.text.trim().isNotEmpty) {
                      requestBackendDeletion(deleteController.text.trim());
                      deleteController.clear();
                    }
                  },
                  style: OutlinedButton.styleFrom(side: const BorderSide(color: Colors.red)),
                  child: const Text('Delete & Save Request in Backend', style: TextStyle(color: Colors.red, fontWeight: FontWeight.bold, fontSize: 12)),
                )
              ],
            ),
          )
        ],
      ),
    );
  }

  Widget _buildCategoryTile(String title, String desc, IconData icon, String catKey) {
    final isSelected = activeCategory == catKey;
    return InkWell(
      onTap: () => setState(() {
        activeCategory = isSelected ? 'all' : catKey;
        activeSubFilter = 'all';
      }),
      borderRadius: BorderRadius.circular(14),
      child: Container(
        padding: const EdgeInsets.all(10),
        decoration: BoxDecoration(
          color: isSelected ? widget.gold.withValues(alpha: 0.2) : widget.cardBg,
          borderRadius: BorderRadius.circular(14),
          border: Border.all(color: isSelected ? widget.gold : widget.borderColor),
        ),
        child: Row(
          children: [
            Icon(icon, color: widget.gold, size: 22),
            const SizedBox(width: 8),
            Expanded(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title, style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 12), maxLines: 1, overflow: TextOverflow.ellipsis),
                  Text(desc, style: TextStyle(color: widget.textSecondary, fontSize: 9), maxLines: 1, overflow: TextOverflow.ellipsis),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }

  void _showQuoteModal(CatalogItem item) {
    showModalBottomSheet(
      context: context,
      backgroundColor: widget.cardBg,
      isScrollControlled: true,
      builder: (ctx) => Container(
        padding: const EdgeInsets.all(20),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Quotes & Prices: ${item.title}', style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 16)),
            const SizedBox(height: 8),

            // AI PICK & BEST VALUE BOX AT TOP OF MODAL
            if (item.aiSuggestion.isNotEmpty) ...[
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: Colors.amber.withValues(alpha: 0.15),
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: widget.gold, width: 1.5),
                ),
                child: Row(
                  children: [
                    const Icon(Icons.stars, color: Color(0xFFEAB308), size: 18),
                    const SizedBox(width: 8),
                    Expanded(
                      child: Text(
                        item.aiSuggestion,
                        style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 12),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 14),
            ],

            ...item.quotes.map((q) {
              final isBest = q['isBest'] == 'true';
              return Container(
                margin: const EdgeInsets.only(bottom: 10),
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: isBest ? widget.gold.withValues(alpha: 0.12) : widget.bg,
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: isBest ? widget.gold : widget.borderColor, width: isBest ? 1.8 : 1.0),
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Row(
                            children: [
                              Text(q['dealer']!, style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13)),
                              if (isBest) ...[
                                const SizedBox(width: 6),
                                Container(
                                  padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
                                  decoration: BoxDecoration(
                                    color: Colors.green,
                                    borderRadius: BorderRadius.circular(4),
                                  ),
                                  child: const Text('★ BEST VALUE TO BUY', style: TextStyle(color: Colors.black, fontSize: 9, fontWeight: FontWeight.w900)),
                                ),
                              ],
                            ],
                          ),
                          const SizedBox(height: 2),
                          Text(q['note']!, style: TextStyle(color: widget.textSecondary, fontSize: 11)),
                          Text('ETA: ${q['eta']!}', style: const TextStyle(color: Color(0xFF2E7D32), fontSize: 10, fontWeight: FontWeight.bold)),
                        ],
                      ),
                    ),
                    const SizedBox(width: 8),
                    Column(
                      children: [
                        Text(q['price']!, style: const TextStyle(color: Color(0xFF2E7D32), fontWeight: FontWeight.w900, fontSize: 14)),
                        const SizedBox(height: 4),
                        ElevatedButton(
                          onPressed: () => lockQuote(item.title, q['dealer']!, q['price']!),
                          style: ElevatedButton.styleFrom(backgroundColor: widget.gold, foregroundColor: Colors.black),
                          child: const Text('Lock Quote', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11)),
                        )
                      ],
                    )
                  ],
                ),
              );
            }),
          ],
        ),
      ),
    );
  }
}
