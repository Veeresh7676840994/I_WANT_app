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
  final bool isCity;
  final bool nearBeach;
  final bool nearMetro;
  final bool nearMainRoad;
  final bool nearBusStop;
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
    this.isCity = true,
    this.nearBeach = false,
    this.nearMetro = false,
    this.nearMainRoad = false,
    this.nearBusStop = false,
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
  String searchQuery = '';
  String activeCategory = 'all';
  String activeSubFilter = 'all';
  int activeTab = 0;

  List<Map<String, String>> savedCarts = [];
  List<Map<String, String>> savedItems = [];
  List<Map<String, String>> priceAlerts = [];
  List<Map<String, String>> askedQuotations = [];
  List<Map<String, String>> backendDeletionQueue = [];

  final Map<AppLanguage, Map<String, String>> translations = {
    AppLanguage.en: {
      'tagline': 'ONE SEARCH. MANY OPTIONS. CHOOSE THE BEST.',
      'searchHint': 'Ask AI what you want (e.g. Ola vs Uber, Meghana Biryani, Empire, Moto g57, Honda SP 125)...',
      'categoriesTitle': 'Explore Category Portals',
      'savedHub': 'Saved Hub',
      'reports': 'Enquiries & Reports',
      'profile': 'Profile',
      'home': 'Home',
    },
    AppLanguage.kn: {
      'tagline': 'ಒಂದು ಸರ್ಚ್. ಹಲವು ಆಯ್ಕೆಗಳು. ಅತ್ಯುತ್ತಮ ಆಯ್ಕೆ ಮಾಡಿ.',
      'searchHint': 'AI ಯನ್ನು ಕೇಳಿ (ಉದಾ: ಓಲಾ vs ಉಬರ್, ಮೇಘನಾ ಬಿರಿಯಾನಿ, ಎಂಪೈರ್, ಮೋಟೋ g57)...',
      'categoriesTitle': 'ವಿಭಾಗಗಳು & ಪೋರ್ಟಲ್‌ಗಳು',
      'savedHub': 'ಉಳಿಸಲಾದ ಹಬ್',
      'reports': 'ವರದಿಗಳು',
      'profile': 'ಪ್ರೊಫೈಲ್',
      'home': 'ಹೋಮ್',
    },
    AppLanguage.hi: {
      'tagline': 'एक खोज। अनेक विकल्प। सर्वश्रेष्ठ चुनें।',
      'searchHint': 'AI से पूछें (उदा: Ola vs Uber, Meghana Biryani, Empire, Moto g57)...',
      'categoriesTitle': 'श्रेणियाँ और पोर्टल',
      'savedHub': 'सेव किया गया',
      'reports': 'रिपोर्ट्स',
      'profile': 'प्रोफ़ाइल',
      'home': 'होम',
    },
    AppLanguage.te: {
      'tagline': 'ఒక శోధన. అనేక ఎంపికలు. ఉత్తమమైనదాన్ని ఎంచుకోండి.',
      'searchHint': 'మీకు కావలసినది AI ని అడగండి (ఉదా: Ola vs Uber, Meghana Biryani)...',
      'categoriesTitle': 'వర్గాలు & పోర్టల్‌లు',
      'savedHub': 'సేవ్ చేసినవి',
      'reports': 'నివేదికలు',
      'profile': 'ప్రొఫైల్',
      'home': 'హోమ్',
    },
    AppLanguage.ta: {
      'tagline': 'ஒரு தேடல். பல አማர்வுகள். சிறந்ததைத் தேர்ந்தெடுக்கவும்.',
      'searchHint': 'AI இடம் கேட்கவும் (எ.கா. Ola vs Uber, Meghana Biryani)...',
      'categoriesTitle': 'பிரிவுகள் மற்றும் போர்ட்டல்கள்',
      'savedHub': 'சேமிக்கப்பட்டவை',
      'reports': 'அறிக்கைகள்',
      'profile': 'சுயவிவரம்',
      'home': 'முகப்பு',
    },
    AppLanguage.ml: {
      'tagline': 'ഒരു തിരച്ചിൽ. നിരവധിയായ ഓപ്ഷനുകൾ. മികച്ചത് തിരഞ്ഞെടുക്കുക.',
      'searchHint': 'AI-യോട് ചോദിക്കുക (ഉദാ: Ola vs Uber, Meghana Biryani)...',
      'categoriesTitle': 'വിഭാഗങ്ങളും പോർട്ടലുകളും',
      'savedHub': 'സേവ് ചെയ്തവ',
      'reports': 'റിപ്പോർട്ടുകൾ',
      'profile': 'പ്രൊഫൈൽ',
      'home': 'ഹോം',
    },
  };

  final List<CatalogItem> catalog = [
    // 1. Travels, Cabs, Flights & Stays
    CatalogItem(
      id: 'tr_cab_1',
      categoryKey: 'travels',
      subType: 'cab',
      title: 'City Ride • Koramangala to Kempegowda International Airport (42 km)',
      priceText: '₹580',
      source: 'Ola Cabs vs. Uber vs. Rapido Cab Direct Comparison',
      badge: '★ AI PICK: Rapido Cab (₹580)',
      bestValuePlatform: 'Rapido Cab (Zero Peak Surge Charge - Net ₹580)',
      aiSuggestion: 'AI PICK SUGGESTION: Rapido Cab is the Best Value to Buy at ₹580 (Zero surge fee). Uber Sedan is ₹690 and Ola Prime AC is ₹740 due to 1.3x airport peak surge.',
      analysis: 'Sedan AC Cab • Free toll advice • 4 mins driver ETA',
      isAiPick: true,
      quotes: [
        {'dealer': 'Rapido Cab Direct', 'price': '₹580', 'eta': '4 Mins Pickup', 'note': '★ AI PICK & BEST VALUE: Zero surge rate • Fixed fare', 'isBest': 'true'},
        {'dealer': 'Uber Go / Sedan', 'price': '₹690', 'eta': '3 Mins Pickup', 'note': 'Includes 1.2x surge multiplier', 'isBest': 'false'},
        {'dealer': 'Ola Cabs Prime AC', 'price': '₹740', 'eta': '5 Mins Pickup', 'note': 'Includes 1.3x peak airport surge', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'tr_hotel_1',
      categoryKey: 'travels',
      subType: 'hotel',
      title: 'Goa Coastal Beachfront Resort • Premium Sea View Suite with Breakfast',
      priceText: '₹4,850/night',
      source: 'Booking.com vs. Agoda vs. MakeMyTrip vs. Direct Resort Booking',
      badge: '★ AI PICK: Direct Resort (₹4,850)',
      bestValuePlatform: 'Direct Resort Booking (Save ₹950 + Free Buffet Breakfast)',
      aiSuggestion: 'AI PICK SUGGESTION: Direct Resort Website is the Best Value to Buy at ₹4,850 (Includes free airport shuttle & buffet breakfast). Agoda is ₹5,400 & Booking.com is ₹5,800.',
      analysis: 'Direct Beachfront (50m walk) • Infinity Pool • Free Breakfast & Wi-Fi',
      isAiPick: true,
      nearBeach: true,
      nearMainRoad: true,
      quotes: [
        {'dealer': 'Direct Resort Official Website', 'price': '₹4,850/night', 'eta': 'Instant Confirmation', 'note': '★ AI PICK & BEST VALUE: Free shuttle + buffet breakfast', 'isBest': 'true'},
        {'dealer': 'MakeMyTrip Hotels', 'price': '₹5,200/night', 'eta': 'Instant Confirmation', 'note': 'Includes ₹350 platform service charge', 'isBest': 'false'},
        {'dealer': 'Agoda Stays', 'price': '₹5,400/night', 'eta': 'Instant Confirmation', 'note': 'Room only (Breakfast ₹650 extra)', 'isBest': 'false'},
        {'dealer': 'Booking.com', 'price': '₹5,800/night', 'eta': 'Instant Confirmation', 'note': 'Standard OTA rate', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'tr_bus_1',
      categoryKey: 'travels',
      subType: 'bus',
      title: 'Bengaluru to Hyderabad • Volvo Multi-Axle AC Sleeper',
      priceText: '₹1,150',
      source: 'redBus vs. AbhiBus vs. MakeMyTrip vs. KSRTC / KAC Direct',
      badge: '★ AI PICK: AbhiBus (₹1,150)',
      bestValuePlatform: 'AbhiBus (Flat ₹180 Instant Code + Zero Convenience Fee)',
      aiSuggestion: 'AI PICK SUGGESTION: AbhiBus is the Best Value to Buy at ₹1,150 (Save ₹180 using code "ABHIBUS180" & zero service fee). redBus & MakeMyTrip charge ₹1,330 after convenience fees.',
      analysis: 'Live GPS Tracking • Pillow & Blanket • Overnight 9-hr Journey SLA',
      isAiPick: true,
      quotes: [
        {'dealer': 'AbhiBus Booking App', 'price': '₹1,150', 'eta': 'Departs 10:00 PM', 'note': '★ AI PICK & BEST VALUE: Flat ₹180 discount + zero fee', 'isBest': 'true'},
        {'dealer': 'KSRTC Direct Official', 'price': '₹1,210', 'eta': 'Departs 09:30 PM', 'note': 'Government KSRTC Swift Sleeper', 'isBest': 'false'},
        {'dealer': 'redBus App', 'price': '₹1,320', 'eta': 'Departs 10:15 PM', 'note': 'Includes ₹45 agent convenience charge', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'tr_flight_1',
      categoryKey: 'travels',
      subType: 'flight',
      title: 'Bengaluru (BLR) to Dubai (DXB) • Direct Flight (Non-Stop)',
      priceText: '₹12,490',
      source: 'IndiGo vs. Emirates vs. Skyscanner vs. MakeMyTrip Direct',
      badge: '★ AI PICK: IndiGo Direct',
      bestValuePlatform: 'IndiGo Direct App (Flat ₹1,800 HDFC Card Cashback)',
      aiSuggestion: 'AI PICK SUGGESTION: IndiGo Direct App is the Best Value to Buy at ₹12,490 (Save ₹1,800 via HDFC card & 30 kg baggage included). Emirates Direct is ₹18,900 with full meal service.',
      analysis: '3h 40m direct duration • 30 kg check-in baggage • Free seat selection',
      isAiPick: true,
      quotes: [
        {'dealer': 'IndiGo Direct Official', 'price': '₹12,490', 'eta': '3h 40m Non-stop', 'note': '★ AI PICK & BEST VALUE: Flat ₹1,800 HDFC card cashback', 'isBest': 'true'},
        {'dealer': 'MakeMyTrip Flight', 'price': '₹13,990', 'eta': '3h 40m Non-stop', 'note': 'Includes ₹500 MMT platform fee', 'isBest': 'false'},
        {'dealer': 'Emirates Direct Official', 'price': '₹18,900', 'eta': '3h 35m Non-stop', 'note': 'Full gourmet meal + 35 kg baggage', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'tr_train_1',
      categoryKey: 'travels',
      subType: 'train',
      title: 'Bengaluru to Chennai / Hyderabad • Express AC 2-Tier (2A) Train',
      priceText: '₹1,180',
      source: 'IRCTC Direct Rail vs. ConfirmTkt vs. MakeMyTrip Train vs. EaseMyTrip',
      badge: '★ AI PICK: IRCTC Direct',
      bestValuePlatform: 'IRCTC Official App (Zero Agent Fee - Direct Railway Ticket)',
      aiSuggestion: 'AI PICK SUGGESTION: IRCTC Official App is the Best Value to Buy at ₹1,180 (Zero agent markup). ConfirmTkt & MakeMyTrip charge ₹1,290 due to ₹110 agent fee & prediction insurance.',
      analysis: '2A AC Berths • 24x7 Railway PNR status • Instant 100% refund SLA',
      isAiPick: true,
      quotes: [
        {'dealer': 'IRCTC Rail Connect Official', 'price': '₹1,180', 'eta': 'Departs 06:00 AM', 'note': '★ AI PICK & BEST VALUE: Official Govt rate • Zero agent fee', 'isBest': 'true'},
        {'dealer': 'ConfirmTkt App', 'price': '₹1,280', 'eta': 'Departs 06:00 AM', 'note': 'Includes free cancellation + PNR prediction', 'isBest': 'false'},
      ],
    ),

    // 2. Food Delivery App Portal
    CatalogItem(
      id: 'fd_1',
      categoryKey: 'food',
      subType: 'biryani',
      title: 'Meghana Foods • Special Chicken Biryani (Family Pack)',
      priceText: '₹340',
      source: 'Zomato vs. Swiggy vs. Ownly App vs. Direct Restaurant Takeaway',
      badge: '★ AI PICK: Direct Restaurant',
      bestValuePlatform: 'Direct Takeaway / Ownly (Save ₹65 vs. Swiggy/Zomato)',
      aiSuggestion: 'AI PICK SUGGESTION: Direct Restaurant / Ownly App is the Best Value to Buy at ₹340 (Zero platform fee & zero surge charge). Swiggy & Zomato charge ₹405 total due to ₹45 delivery + packing fees.',
      analysis: 'Hot thermal packing • Fresh spices • 35 min delivery SLA',
      isAiPick: true,
      quotes: [
        {'dealer': 'Direct Restaurant Takeaway / Ownly App', 'price': '₹340', 'eta': '30 Mins', 'note': '★ AI PICK & BEST VALUE: Free extra salan + zero surge fee', 'isBest': 'true'},
        {'dealer': 'Zomato Delivery', 'price': '₹395', 'eta': '32 Mins', 'note': 'Includes ₹35 packaging + platform fee', 'isBest': 'false'},
        {'dealer': 'Swiggy Delivery', 'price': '₹405', 'eta': '35 Mins', 'note': 'Includes ₹45 delivery + rain surge fee', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'fd_2',
      categoryKey: 'food',
      subType: 'biryani',
      title: 'Empire Restaurant - Since 1966 • Special Chicken Grill & Biryani Combo',
      priceText: '₹350',
      source: 'Zomato vs. Swiggy vs. Empire Direct App',
      badge: '★ AI PICK: Empire Direct',
      bestValuePlatform: 'Empire Direct App (Flat ₹50 Off + Free Delivery)',
      aiSuggestion: 'AI PICK SUGGESTION: Empire Direct App is the Best Value to Buy at ₹350 with flat ₹50 direct coupon. Zomato & Swiggy charge ₹420+ after surge fees.',
      analysis: 'Signature Empire Grill • Includes Mint Chutney & Salan • Late Night 2 AM Delivery',
      isAiPick: true,
      quotes: [
        {'dealer': 'Empire Direct Delivery', 'price': '₹350', 'eta': '35 Mins', 'note': '★ AI PICK & BEST VALUE: Flat ₹50 direct discount', 'isBest': 'true'},
        {'dealer': 'Swiggy Delivery', 'price': '₹420', 'eta': '40 Mins', 'note': 'Includes delivery + distance fee', 'isBest': 'false'},
        {'dealer': 'Zomato Delivery', 'price': '₹415', 'eta': '38 Mins', 'note': 'Standard packaging fee applied', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'fd_3',
      categoryKey: 'food',
      subType: 'burger',
      title: 'Burger King • Veg Whopper Meal + Crispy Fries & Drink',
      priceText: '₹200',
      source: 'Zomato vs. Swiggy vs. BK Direct Delivery',
      badge: '★ AI PICK: Zomato Pro',
      bestValuePlatform: 'Zomato (50% Off Coupon - Net ₹200 for One)',
      aiSuggestion: 'AI PICK SUGGESTION: Zomato offers the Best Value to Buy at ₹200 using 50% Off code "WELCOME50". Swiggy is ₹240.',
      analysis: 'Flame grilled patty • Free Coke refill in-store • 30 min SLA',
      isAiPick: true,
      quotes: [
        {'dealer': 'Zomato Deals', 'price': '₹200', 'eta': '30 Mins', 'note': '★ AI PICK & BEST VALUE: 50% Off coupon applied', 'isBest': 'true'},
        {'dealer': 'BK Direct App', 'price': '₹220', 'eta': '25 Mins', 'note': 'Free Crown + Crown points', 'isBest': 'false'},
        {'dealer': 'Swiggy Super', 'price': '₹240', 'eta': '32 Mins', 'note': 'Includes ₹40 delivery fee', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'fd_4',
      categoryKey: 'food',
      subType: 'burger',
      title: 'KFC • Hot & Crispy 4-Piece Bucket + Dip',
      priceText: '₹399',
      source: 'Zomato vs. Swiggy vs. KFC Direct App',
      badge: '★ AI PICK: KFC Direct App',
      bestValuePlatform: 'KFC Direct App (Free 2-pc Hot Wings Addon)',
      aiSuggestion: 'AI PICK SUGGESTION: KFC App gives the Best Value to Buy (₹399 + Free 2-piece Hot Wings addon worth ₹110).',
      analysis: '100% Original Secret Recipe • Fresh hot thermal bag',
      isAiPick: true,
      quotes: [
        {'dealer': 'KFC Direct App', 'price': '₹399', 'eta': '30 Mins', 'note': '★ AI PICK & BEST VALUE: Free 2-pc wings addon', 'isBest': 'true'},
        {'dealer': 'Zomato Deals', 'price': '₹449', 'eta': '35 Mins', 'note': 'Includes packing charge', 'isBest': 'false'},
        {'dealer': 'Swiggy Delivery', 'price': '₹459', 'eta': '35 Mins', 'note': 'Standard delivery fee', 'isBest': 'false'},
      ],
    ),

    // 3. Smartphones & Electronics
    CatalogItem(
      id: 'el_phone_1',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Moto g57 5G (8GB RAM / 128GB - Snapdragon Processor)',
      priceText: '₹20,899',
      source: 'Flipkart vs. Amazon India vs. Nearby Store • Koramangala',
      badge: '★ AI PICK: Flipkart (₹20,899)',
      bestValuePlatform: 'Flipkart Deals (Flat ₹1,100 Bank Offer + Free Delivery)',
      aiSuggestion: 'AI PICK SUGGESTION: Flipkart offers the Best Value to Buy at ₹20,899 (Save ₹1,100 via bank discount). Nearby Brand Store recommended for instant pickup at ₹21,499 with free glass guard.',
      analysis: '7000mAh battery • 50MP Sony OIS camera • 1-yr Motorola brand warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Flipkart Super Deals', 'price': '₹20,899', 'eta': 'Tomorrow', 'note': '★ AI PICK & BEST VALUE: Flat ₹1,100 bank discount', 'isBest': 'true'},
        {'dealer': 'Amazon India', 'price': '₹21,999', 'eta': '2 Days', 'note': 'Exchange bonus up to ₹3,000', 'isBest': 'false'},
        {'dealer': 'Nearby Brand Store (Koramangala)', 'price': '₹21,499', 'eta': 'Instant Pickup', 'note': 'Includes free tempered glass + back cover', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'el_phone_2',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Samsung Galaxy S24 Ultra 5G (256GB)',
      priceText: '₹1,19,999',
      source: 'Amazon India vs. Flipkart vs. Nearby Brand Store • Indiranagar',
      badge: '★ AI PICK: Nearby Store',
      bestValuePlatform: 'Nearby Brand Store (Instant ₹8,000 Cashback + Free Case)',
      aiSuggestion: 'AI PICK SUGGESTION: Nearby Brand Store is the Best Value to Buy (Instant ₹8,000 Cashback + Free Armor Case + Instant Handover).',
      analysis: 'Authorized service hub < 2.5 km • 1-yr brand warranty • Direct Store Pickup',
      isAiPick: true,
      quotes: [
        {'dealer': 'Indiranagar Brand Store', 'price': '₹1,19,999', 'eta': 'Instant Pickup', 'note': '★ AI PICK & BEST VALUE: Free case + ₹8k cashback', 'isBest': 'true'},
        {'dealer': 'Amazon India Deals', 'price': '₹1,20,999', 'eta': 'Tomorrow', 'note': 'No-cost EMI 12 months', 'isBest': 'false'},
        {'dealer': 'Flipkart Deals', 'price': '₹1,21,500', 'eta': '2 Days', 'note': 'Standard exchange offer', 'isBest': 'false'},
      ],
    ),

    // 4. Bikes, Cars & Vehicles
    CatalogItem(
      id: 'veh_1',
      categoryKey: 'vehicles',
      subType: 'bike',
      title: 'Honda SP 125 • Disc Spec',
      priceText: '₹1,04,500',
      source: 'Verified Showroom • Indiranagar, Bengaluru',
      badge: '★ AI PICK: Ananda Honda',
      bestValuePlatform: 'Ananda Honda (First Year Roadside Assist Included)',
      aiSuggestion: 'AI PICK SUGGESTION: Ananda Honda is the Best Value to Buy (₹1,03,800 + Immediate Delivery + First Year Roadside Assist).',
      analysis: 'Avg service ₹950/interval • 65 kmpl • 5-yr engine warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Ananda Honda (Indiranagar)', 'price': '₹1,03,800', 'eta': 'Immediate', 'note': '★ AI PICK & BEST VALUE: First year roadside assist included', 'isBest': 'true'},
        {'dealer': 'Surakshaa Motors (HSR Layout)', 'price': '₹1,04,500', 'eta': '2 Days', 'note': 'Free helmet + seat cover', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'veh_2',
      categoryKey: 'vehicles',
      subType: 'car',
      title: 'Maruti Suzuki Swift ZXi',
      priceText: '₹8,95,000',
      source: 'Kalyani Nexa / Arena • Indiranagar, Bengaluru',
      badge: '★ AI PICK: Kalyani Nexa',
      bestValuePlatform: 'Kalyani Nexa (Zero-Dep + RTI Insurance Included)',
      aiSuggestion: 'AI PICK SUGGESTION: Kalyani Nexa is the Best Value to Buy (₹8,95,000 including Zero-Dep Insurance + Return to Invoice).',
      analysis: '1st 3 free services • ₹4,200/yr maintenance reserve • KA RTO tax + EMI',
      isAiPick: true,
      quotes: [
        {'dealer': 'Kalyani Nexa (Indiranagar)', 'price': '₹8,95,000', 'eta': '3 Days', 'note': '★ AI PICK & BEST VALUE: Zero-dep + RTI insurance included', 'isBest': 'true'},
        {'dealer': 'Pratham Motors (Whitefield)', 'price': '₹8,98,000', 'eta': '5 Days', 'note': 'Includes rain visor & mud flaps', 'isBest': 'false'},
      ],
    ),

    // 5. Water Delivery App
    CatalogItem(
      id: 'wt_1',
      categoryKey: 'water',
      subType: '20l_can',
      title: '20L RO Mineral Water Can Subscription (30 Cans)',
      priceText: '₹1,050 / mo',
      source: 'ISI Certified RO Plant • HSR Layout / BTM / Indiranagar',
      badge: '★ AI PICK: HSR Aqua Pure',
      bestValuePlatform: 'HSR Aqua Pure Agency (Free Dispenser Sanitization)',
      aiSuggestion: 'AI PICK SUGGESTION: HSR Aqua Pure is the Best Value to Buy (₹1,050/mo including daily 7 AM delivery + monthly sanitization).',
      analysis: 'TDS 65 ppm tested • Free dispenser sanitization • Daily 7 AM doorstep delivery',
      isAiPick: true,
      quotes: [
        {'dealer': 'HSR Aqua Pure Agency', 'price': '₹1,050', 'eta': 'Daily 7:00 AM', 'note': '★ AI PICK & BEST VALUE: Includes dispenser sanitization', 'isBest': 'true'},
        {'dealer': 'Koramangala Water Hub', 'price': '₹1,020', 'eta': 'Morning Slot', 'note': 'Refill exchange guarantee', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'wt_2',
      categoryKey: 'water',
      subType: 'tanker',
      title: '6,000 Litres RO Mineral Water Tanker',
      priceText: '₹1,200',
      source: 'Verified Commercial Tanker • Electronic City / Sarjapur',
      badge: '★ AI PICK: Cauvery Water Express',
      bestValuePlatform: 'Cauvery Water Express (60 Mins Delivery SLA)',
      aiSuggestion: 'AI PICK SUGGESTION: Cauvery Water Express offers the Best Value (₹1,200 with guaranteed 60-min delivery).',
      analysis: 'TDS tested < 120 ppm • Stainless steel food-grade tanker',
      isAiPick: true,
      quotes: [
        {'dealer': 'Cauvery Water Express', 'price': '₹1,200', 'eta': '60 Mins', 'note': '★ AI PICK & BEST VALUE: Guaranteed 60-min delivery', 'isBest': 'true'},
        {'dealer': 'Hydro Pure Tankers', 'price': '₹1,350', 'eta': '90 Mins', 'note': 'Standard delivery rate', 'isBest': 'false'},
      ],
    ),

    // 6. Construction Materials
    CatalogItem(
      id: 'cm_1',
      categoryKey: 'construction',
      subType: 'cement',
      title: 'UltraTech OPC 53 Grade Cement (50 Bags)',
      priceText: '₹18,250',
      source: 'Wholesale Yard Depot • Peenya Industrial Area',
      badge: '★ AI PICK: Peenya Depot',
      bestValuePlatform: 'Peenya Wholesale Depot (Free Unloading within 15 km)',
      aiSuggestion: 'AI PICK SUGGESTION: Peenya Wholesale Depot is the Best Value to Buy (₹18,250 with free unloading & weighbridge slip).',
      analysis: 'Fresh batch < 10 days • Same-day unloading tipper support • GST weighbridge slip',
      isAiPick: true,
      quotes: [
        {'dealer': 'Peenya Wholesale Depot', 'price': '₹18,250', 'eta': 'Same Day', 'note': '★ AI PICK & BEST VALUE: Free unloading within 15 km', 'isBest': 'true'},
        {'dealer': 'City Building Hub', 'price': '₹18,900', 'eta': 'Tomorrow', 'note': 'Unloading charges ₹350 extra', 'isBest': 'false'},
      ],
    ),
    CatalogItem(
      id: 'cm_2',
      categoryKey: 'construction',
      subType: 'steel',
      title: 'Indus TMT Steel Bars Fe-550D (12mm - 1 Ton)',
      priceText: '₹56,500',
      source: 'Peenya Steel Yard Direct • Bengaluru',
      badge: '★ AI PICK: Peenya Yard',
      bestValuePlatform: 'Peenya Steel Yard Direct (BIS Standard Certified)',
      aiSuggestion: 'AI PICK SUGGESTION: Peenya Steel Yard Direct is the Best Value to Buy (₹56,500/ton with free crane unloading).',
      analysis: 'Fe-550D High Ductility • BIS Certified • Direct Mill Batch',
      isAiPick: true,
      quotes: [
        {'dealer': 'Peenya Steel Yard Direct', 'price': '₹56,500', 'eta': 'Same Day', 'note': '★ AI PICK & BEST VALUE: Free crane unloading', 'isBest': 'true'},
        {'dealer': 'National TMT Depot', 'price': '₹58,200', 'eta': 'Tomorrow', 'note': 'Transportation extra ₹800', 'isBest': 'false'},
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
      if (activeCategory == 'travels') {
        if (activeSubFilter == 'cab') {
          matchesSub = item.subType == 'cab';
        } else if (activeSubFilter == 'hotel') {
          matchesSub = item.subType == 'hotel';
        } else if (activeSubFilter == 'bus') {
          matchesSub = item.subType == 'bus';
        } else if (activeSubFilter == 'flight') {
          matchesSub = item.subType == 'flight';
        } else if (activeSubFilter == 'train') {
          matchesSub = item.subType == 'train';
        } else if (activeSubFilter == 'beach') {
          matchesSub = item.nearBeach;
        }
      } else if (activeCategory == 'food') {
        if (activeSubFilter == 'biryani') {
          matchesSub = item.subType == 'biryani';
        } else if (activeSubFilter == 'burger') {
          matchesSub = item.subType == 'burger';
        }
      } else if (activeCategory == 'properties') {
        if (activeSubFilter == '2bhk') {
          matchesSub = item.title.contains('2BHK');
        }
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
          TextField(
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
          const SizedBox(height: 20),

          Text(
            t['categoriesTitle']!,
            style: TextStyle(color: widget.textPrimary, fontSize: 18, fontWeight: FontWeight.bold),
          ),
          const SizedBox(height: 12),
          GridView.count(
            crossAxisCount: MediaQuery.of(context).size.width > 700 ? 3 : 2,
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            crossAxisSpacing: 10,
            mainAxisSpacing: 10,
            childAspectRatio: 2.1,
            children: [
              _buildCategoryTile('Travels, Flights & Stays', 'Ola/Uber • Buses • Flights • Beach Hotels', Icons.directions_bus, 'travels'),
              _buildCategoryTile('Food Delivery App Portal', 'Zomato vs Swiggy vs Ownly vs Direct', Icons.fastfood, 'food'),
              _buildCategoryTile('Smartphones & Electronics', 'Flipkart vs Amazon vs Nearby Stores', Icons.devices, 'electronics'),
              _buildCategoryTile('Bikes, Cars & Vehicles', 'Showroom Quotes • Insurance & EMI', Icons.directions_car, 'vehicles'),
              _buildCategoryTile('Water Delivery App', '20L RO Cans & 6k/12k Tankers', Icons.water_drop, 'water'),
              _buildCategoryTile('Construction Materials', 'Cement, Steel TMT, Sand & Bricks', Icons.construction, 'construction'),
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
                        _buildSubFilterChip('Ola, Uber & Rapido Cabs', 'cab'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Hotels & Beach Stays', 'hotel'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('AC Sleeper Buses', 'bus'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Airplane Flights', 'flight'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Train Tickets', 'train'),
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
