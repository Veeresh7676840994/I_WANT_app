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
  final String subType; // "bus", "flight", "train", "rental", "biryani", "burger", "phone", "bike", "car"
  final String title;
  final String priceText;
  final String source;
  final String badge;
  final String analysis;
  final String bestValuePlatform;
  final String aiSuggestion;
  final bool isAiPick;
  final bool isCity;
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
      'searchHint': 'Ask AI what you want (e.g. Bangalore to Hyderabad Bus, Dubai Flight, Meghana Biryani)...',
      'categoriesTitle': 'Explore Category Portals',
      'savedHub': 'Saved Hub',
      'reports': 'Enquiries & Reports',
      'profile': 'Profile',
      'home': 'Home',
    },
    AppLanguage.kn: {
      'tagline': 'ಒಂದು ಸರ್ಚ್. ಹಲವು ಆಯ್ಕೆಗಳು. ಅತ್ಯುತ್ತಮ ಆಯ್ಕೆ ಮಾಡಿ.',
      'searchHint': 'AI ಯನ್ನು ಕೇಳಿ (ಉದಾ: ಬೆಂಗಳೂರು ಟು ಹೈದರಾಬಾದ್ ಬಸ್, ದುಬೈ ಫ್ಲೈಟ್, ಬಿರಿಯಾನಿ)...',
      'categoriesTitle': 'ವಿಭಾಗಗಳು & ಪೋರ್ಟಲ್‌ಗಳು',
      'savedHub': 'ಉಳಿಸಲಾದ ಹಬ್',
      'reports': 'ವರದಿಗಳು',
      'profile': 'ಪ್ರೊಫೈಲ್',
      'home': 'ಹೋಮ್',
    },
    AppLanguage.hi: {
      'tagline': 'एक खोज। अनेक विकल्प। सर्वश्रेष्ठ चुनें।',
      'searchHint': 'AI से पूछें कि आपको क्या चाहिए (उदा: Bangalore to Hyderabad Bus, Dubai Flight)...',
      'categoriesTitle': 'श्रेणियाँ और पोर्टल',
      'savedHub': 'सेव किया गया',
      'reports': 'रिपोर्ट्स',
      'profile': 'प्रोफ़ाइल',
      'home': 'होम',
    },
    AppLanguage.te: {
      'tagline': 'ఒక శోధన. అనేక ఎంపికలు. ఉత్తమమైనదాన్ని ఎంచుకోండి.',
      'searchHint': 'మీకు కావలసినది AI ని అడగండి (ఉదా: Bangalore to Hyderabad Bus, Dubai Flight)...',
      'categoriesTitle': 'వర్గాలు & పోర్టల్‌లు',
      'savedHub': 'సేవ్ చేసినవి',
      'reports': 'నివేదికలు',
      'profile': 'ప్రొఫైల్',
      'home': 'హోమ్',
    },
    AppLanguage.ta: {
      'tagline': 'ஒரு தேடல். பல አማர்வுகள். சிறந்ததைத் தேர்ந்தெடுக்கவும்.',
      'searchHint': 'AI இடம் கேட்கவும் (எ.கா. Bangalore to Hyderabad Bus, Dubai Flight)...',
      'categoriesTitle': 'பிரிவுகள் மற்றும் போர்ட்டல்கள்',
      'savedHub': 'சேமிக்கப்பட்டவை',
      'reports': 'அறிக்கைகள்',
      'profile': 'சுயவிவரம்',
      'home': 'முகப்பு',
    },
    AppLanguage.ml: {
      'tagline': 'ഒരു തിരച്ചിൽ. നിരവധിയായ ഓപ്ഷനുകൾ. മികച്ചത് തിരഞ്ഞെടുക്കുക.',
      'searchHint': 'AI-യോട് ചോദിക്കുക (ഉദാ: Bangalore to Hyderabad Bus, Dubai Flight)...',
      'categoriesTitle': 'വിഭാഗങ്ങളും പോർട്ടലുകളും',
      'savedHub': 'സേവ് ചെയ്തവ',
      'reports': 'റിപ്പോർട്ടുകൾ',
      'profile': 'പ്രൊഫൈൽ',
      'home': 'ഹോം',
    },
  };

  final List<CatalogItem> catalog = [
    // 1. Travels & Flights - AC Sleeper Bus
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
        {'dealer': 'MakeMyTrip Bus', 'price': '₹1,340', 'eta': 'Departs 10:00 PM', 'note': 'Includes ₹65 service fee', 'isBest': 'false'},
      ],
    ),

    // 2. Travels & Flights - International Airplane Flights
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
        {'dealer': 'Skyscanner Direct Link', 'price': '₹13,200', 'eta': '3h 40m Non-stop', 'note': 'Third-party OTA aggregator link', 'isBest': 'false'},
      ],
    ),

    // 3. Travels & Flights - Train Booking Apps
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
        {'dealer': 'MakeMyTrip Train', 'price': '₹1,295', 'eta': 'Departs 06:00 AM', 'note': 'Includes ₹115 MMT agent service charge', 'isBest': 'false'},
      ],
    ),

    // 4. Food Delivery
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

    // 5. Electronics & Gadgets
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

    // 6. Vehicles
    CatalogItem(
      id: 'veh_1',
      categoryKey: 'vehicles',
      subType: 'bike',
      title: 'Honda SP 125 • Disc Spec',
      priceText: '₹1,04,500',
      source: 'Verified Showroom • Indiranagar, Bengaluru',
      badge: '★ AI PICK: Ananda Honda',
      aiSuggestion: 'AI PICK SUGGESTION: Ananda Honda is the Best Value to Buy (₹1,03,800 + Immediate Delivery + First Year Roadside Assist).',
      analysis: 'Avg service ₹950/interval • 65 kmpl • 5-yr engine warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Ananda Honda (Indiranagar)', 'price': '₹1,03,800', 'eta': 'Immediate', 'note': '★ AI PICK & BEST VALUE: First year roadside assist included', 'isBest': 'true'},
        {'dealer': 'Surakshaa Motors (HSR Layout)', 'price': '₹1,04,500', 'eta': '2 Days', 'note': 'Free helmet + seat cover', 'isBest': 'false'},
      ],
    ),

    // 7. Properties
    CatalogItem(
      id: 'prop_1',
      categoryKey: 'properties',
      subType: 'rental',
      title: '2BHK Independent Floor • HSR Layout / Electronic City',
      priceText: '₹18,500/mo',
      source: 'City Inside • Near Main Road • Near Namma Metro & BMTC Bus Stop',
      badge: '★ AI PICK: Direct Owner',
      aiSuggestion: 'AI PICK SUGGESTION: Direct Owner Listing is the Best Value to Buy/Rent (Zero Brokerage saves ₹18,500 upfront).',
      analysis: '2BHK Rate ₹28/sq.ft • Cauvery Water + Borewell • No Brokerage',
      isAiPick: true,
      isCity: true,
      nearMetro: true,
      nearMainRoad: true,
      nearBusStop: true,
      quotes: [
        {'dealer': 'Direct Owner Listing', 'price': '₹18,500/mo', 'eta': 'Immediate Move-In', 'note': '★ AI PICK & BEST VALUE: Deposit 3 months • Zero Brokerage', 'isBest': 'true'},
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
        if (activeSubFilter == 'bus') {
          matchesSub = item.subType == 'bus';
        } else if (activeSubFilter == 'flight') {
          matchesSub = item.subType == 'flight';
        } else if (activeSubFilter == 'train') {
          matchesSub = item.subType == 'train';
        } else if (activeSubFilter == 'rental') {
          matchesSub = item.subType == 'rental';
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
        } else if (activeSubFilter == 'city') {
          matchesSub = item.isCity;
        } else if (activeSubFilter == 'outskirts') {
          matchesSub = !item.isCity;
        }
      } else if (activeCategory == 'electronics') {
        if (activeSubFilter == 'phone') {
          matchesSub = item.subType == 'phone';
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
              _buildCategoryTile('Travels, Flights & Stays', 'Buses • Flights • Trains • Rental Houses', Icons.directions_bus, 'travels'),
              _buildCategoryTile('Food Delivery App Portal', 'Zomato vs Swiggy vs Ownly vs Direct', Icons.fastfood, 'food'),
              _buildCategoryTile('Smartphones & Electronics', 'Flipkart vs Amazon vs Nearby Stores', Icons.devices, 'electronics'),
              _buildCategoryTile('Bikes, Cars & Vehicles', 'Showroom Quotes • Insurance & EMI', Icons.directions_car, 'vehicles'),
              _buildCategoryTile('Water Delivery App', '20L RO Cans & 6k/12k Tankers', Icons.water_drop, 'water'),
              _buildCategoryTile('Construction Materials', 'Cement, Steel TMT, Sand & Bricks', Icons.construction, 'construction'),
            ],
          ),
          const SizedBox(height: 16),

          // DYNAMIC TRAVELS SUB-FILTER BAR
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
                    'Travels, Flights & Stays Comparison Filters',
                    style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13),
                  ),
                  const SizedBox(height: 8),
                  SingleChildScrollView(
                    scrollDirection: Axis.horizontal,
                    child: Row(
                      children: [
                        _buildSubFilterChip('All Travels & Stays', 'all'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('AC Sleeper Buses', 'bus'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Airplane Flights', 'flight'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Train Tickets', 'train'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Rental Houses', 'rental'),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 16),
          ],

          // DYNAMIC FOOD SUB-FILTER BAR
          if (activeCategory == 'food') ...[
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
                    'Food Delivery App Comparison Filters',
                    style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13),
                  ),
                  const SizedBox(height: 8),
                  SingleChildScrollView(
                    scrollDirection: Axis.horizontal,
                    child: Row(
                      children: [
                        _buildSubFilterChip('All Restaurants & Dishes', 'all'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Biryani & Rice', 'biryani'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Burgers & Fast Food', 'burger'),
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
                  child: const Text('Cart 1: AbhiBus AC Sleeper Ticket + Meghana Biryani (Ready for Checkout)', style: TextStyle(fontSize: 12)),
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
                  child: const Text('🔔 Price Alert: AbhiBus Sleeper Ticket dropped to ₹1,150', style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Colors.green)),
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
                    Text('Export Side-by-Side Travel & Flight Price Report', style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 14)),
                  ],
                ),
                const SizedBox(height: 8),
                Text(
                  'Download side-by-side travel breakdowns (redBus vs AbhiBus vs KSRTC), airline ticket price matrix (IndiGo vs Emirates vs Skyscanner), and train app fee comparisons.',
                  style: TextStyle(color: widget.textSecondary, fontSize: 12),
                ),
                const SizedBox(height: 12),
                ElevatedButton.icon(
                  onPressed: () {
                    ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Travel & Flight Comparison Report generated & downloaded.')));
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
