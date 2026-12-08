import 'package:flutter/material.dart';

void main() {
  runApp(const IWantApp());
}

class IWantApp extends StatefulWidget {
  const IWantApp({super.key});

  @override
  State<IWantApp> createState() => _IWantAppState();
}

class _IWantAppState extends State<IWantApp> {
  bool isDarkMode = true;
  bool isKannada = false;

  void toggleTheme() {
    setState(() {
      isDarkMode = !isDarkMode;
    });
  }

  void toggleLanguage() {
    setState(() {
      isKannada = !isKannada;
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
        isKannada: isKannada,
        gold: gold,
        bg: bg,
        cardBg: cardBg,
        textPrimary: textPrimary,
        textSecondary: textSecondary,
        borderColor: borderColor,
        onToggleTheme: toggleTheme,
        onToggleLanguage: toggleLanguage,
      ),
    );
  }
}

class CatalogItem {
  final String id;
  final String categoryKey;
  final String subType; // "phone", "laptop", "headphone", "speaker", "tv", "rental", "bike", "car", "tanker"
  final String title;
  final String priceText;
  final String source;
  final String badge;
  final String analysis;
  final String bestValuePlatform;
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
  final bool isKannada;
  final Color gold;
  final Color bg;
  final Color cardBg;
  final Color textPrimary;
  final Color textSecondary;
  final Color borderColor;
  final VoidCallback onToggleTheme;
  final VoidCallback onToggleLanguage;

  const IWantHomeScreen({
    super.key,
    required this.isDarkMode,
    required this.isKannada,
    required this.gold,
    required this.bg,
    required this.cardBg,
    required this.textPrimary,
    required this.textSecondary,
    required this.borderColor,
    required this.onToggleTheme,
    required this.onToggleLanguage,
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

  final List<CatalogItem> catalog = [
    // 1. Vehicles
    CatalogItem(
      id: 'veh_1',
      categoryKey: 'vehicles',
      subType: 'bike',
      title: 'Honda SP 125 • Disc Spec',
      priceText: '₹1,04,500',
      source: 'Verified Showroom • Indiranagar, Bengaluru',
      badge: 'Multi-Dealer Matrix',
      analysis: 'Avg service ₹950/interval • 65 kmpl • 5-yr engine warranty • KA-01 to KA-61 RTO',
      isAiPick: true,
      quotes: [
        {'dealer': 'Surakshaa Motors (HSR Layout)', 'price': '₹1,04,500', 'eta': '2 Days', 'note': 'Free helmet + seat cover'},
        {'dealer': 'Ananda Honda (Indiranagar)', 'price': '₹1,03,800', 'eta': 'Immediate', 'note': 'First year roadside assist included'},
        {'dealer': 'Silicon Honda (Whitefield)', 'price': '₹1,04,200', 'eta': '3 Days', 'note': 'Free Teflon coating'},
      ],
    ),
    CatalogItem(
      id: 'veh_2',
      categoryKey: 'vehicles',
      subType: 'car',
      title: 'Maruti Suzuki Swift ZXi',
      priceText: '₹8,95,000',
      source: 'Kalyani Nexa / Arena • Indiranagar, Bengaluru',
      badge: 'Zero-Dep Insurance',
      analysis: '1st 3 free services • ₹4,200/yr maintenance reserve • KA RTO tax + EMI',
      isAiPick: true,
      quotes: [
        {'dealer': 'Kalyani Nexa (Indiranagar)', 'price': '₹8,95,000', 'eta': '3 Days', 'note': 'Zero-dep + RTI insurance included'},
        {'dealer': 'Pratham Motors (Whitefield)', 'price': '₹8,98,000', 'eta': '5 Days', 'note': 'Includes rain visor & mud flaps'},
      ],
    ),

    // 2. Rent, House, Properties & Land
    CatalogItem(
      id: 'prop_1',
      categoryKey: 'properties',
      subType: 'rental',
      title: '2BHK Independent Floor • HSR Layout / Electronic City',
      priceText: '₹18,500/mo',
      source: 'City Inside • Near Main Road • Near Namma Metro & BMTC Bus Stop',
      badge: '2BHK Rate • City Zone',
      analysis: '2BHK Rate ₹28/sq.ft • Cauvery Water + Borewell • No Brokerage',
      isAiPick: true,
      isCity: true,
      nearMetro: true,
      nearMainRoad: true,
      nearBusStop: true,
      quotes: [
        {'dealer': 'Direct Owner Listing', 'price': '₹18,500/mo', 'eta': 'Immediate Move-In', 'note': 'Deposit 3 months • 24x7 Water'},
        {'dealer': 'Verified Managed Property', 'price': '₹19,000/mo', 'eta': 'Same Day', 'note': 'Includes covered car parking'},
      ],
    ),
    CatalogItem(
      id: 'prop_2',
      categoryKey: 'properties',
      subType: 'land',
      title: '30x40 Residential Plot / Land • Yelahanka Outskirts / Devanahalli',
      priceText: '₹38,50,000',
      source: 'Outskirts / Village • Near Main Highway • Bus Stop 200m',
      badge: 'BDA Approved • Green Zone',
      analysis: 'Clear title A-Katha • Near Airport link road • High appreciation zone',
      isAiPick: false,
      isCity: false,
      nearMetro: false,
      nearMainRoad: true,
      nearBusStop: true,
      quotes: [
        {'dealer': 'Outskirts Green Estates', 'price': '₹38,50,000', 'eta': 'Ready Registration', 'note': 'Gated boundary wall + water point'},
      ],
    ),

    // 3. Electronics & Gadgets (Separated: Phone, Laptop, Headphone, Speaker, TV)
    CatalogItem(
      id: 'el_phone_1',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Samsung Galaxy S24 Ultra 5G (256GB)',
      priceText: '₹1,19,999',
      source: 'Flipkart vs. Amazon vs. Nearby Brand Store • Koramangala',
      badge: 'Best Value: Nearby Store',
      bestValuePlatform: 'Nearby Brand Store (Instant ₹8,000 Bank Cashback + Free Case)',
      analysis: 'Authorized service hub < 2.5 km • 1-yr brand warranty • Direct Store Pickup',
      isAiPick: true,
      quotes: [
        {'dealer': 'Indiranagar Brand Store', 'price': '₹1,19,999', 'eta': 'Instant Pickup', 'note': 'BEST VALUE: Free case + ₹8k cashback'},
        {'dealer': 'Flipkart Deals', 'price': '₹1,21,500', 'eta': '2 Days', 'note': 'Standard exchange offer'},
        {'dealer': 'Amazon India', 'price': '₹1,20,999', 'eta': 'Tomorrow', 'note': 'No-cost EMI 12 months'},
      ],
    ),
    CatalogItem(
      id: 'el_phone_2',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Apple iPhone 15 Pro Max (256GB - Natural Titanium)',
      priceText: '₹1,34,900',
      source: 'Flipkart vs. Amazon vs. Imagine Apple Store • Indiranagar',
      badge: 'Best Value: Flipkart',
      bestValuePlatform: 'Flipkart Deals (Flat ₹9,000 HDFC Card Instant Discount)',
      analysis: 'Apple Care+ eligible • Authorized Apple Service 1.2 km away',
      isAiPick: true,
      quotes: [
        {'dealer': 'Flipkart Super Deals', 'price': '₹1,34,900', 'eta': 'Tomorrow', 'note': 'BEST VALUE: ₹9k HDFC discount'},
        {'dealer': 'Imagine Apple Store (Indiranagar)', 'price': '₹1,39,900', 'eta': 'Instant Pickup', 'note': 'Includes original 20W charger'},
        {'dealer': 'Amazon India', 'price': '₹1,36,500', 'eta': '2 Days', 'note': 'Exchange bonus up to ₹15,000'},
      ],
    ),
    CatalogItem(
      id: 'el_laptop_1',
      categoryKey: 'electronics',
      subType: 'laptop',
      title: 'Apple MacBook Air M3 (16GB RAM / 512GB SSD)',
      priceText: '₹1,24,900',
      source: 'Flipkart vs. Amazon vs. SP Road Laptop Hub',
      badge: 'Best Value: SP Road Partner',
      bestValuePlatform: 'SP Road Authorized Store (Free Sleeve + USB-C Hub)',
      analysis: 'Battery service reserve ₹2,100/yr • 18-hr real battery run • GST invoice',
      isAiPick: true,
      quotes: [
        {'dealer': 'SP Road Authorized Laptop Store', 'price': '₹1,24,900', 'eta': 'Same Day', 'note': 'BEST VALUE: Free multi-port hub'},
        {'dealer': 'Amazon Electronics', 'price': '₹1,26,900', 'eta': 'Tomorrow', 'note': 'Standard brand warranty'},
        {'dealer': 'Flipkart Deals', 'price': '₹1,25,500', 'eta': '2 Days', 'note': 'No-cost EMI 18 months'},
      ],
    ),
    CatalogItem(
      id: 'el_headphone_1',
      categoryKey: 'electronics',
      subType: 'headphone',
      title: 'Sony WH-1000XM5 Wireless Noise-Cancelling Headphones',
      priceText: '₹26,990',
      source: 'Amazon vs. Flipkart vs. Croma / Reliance Digital',
      badge: 'Best Value: Amazon',
      bestValuePlatform: 'Amazon India (Flat ₹3,000 Coupon + ICICI Cashback)',
      analysis: '30-hr battery life • Replacement ear-cushion SLA 24 hrs • 1-yr Sony warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Amazon India Deals', 'price': '₹26,990', 'eta': 'Tomorrow', 'note': 'BEST VALUE: Flat ₹3,000 coupon'},
        {'dealer': 'Croma Digital (Koramangala)', 'price': '₹28,990', 'eta': 'Instant Pickup', 'note': 'Includes demo + setup'},
        {'dealer': 'Flipkart Deals', 'price': '₹27,500', 'eta': '2 Days', 'note': 'Standard bank offer'},
      ],
    ),
    CatalogItem(
      id: 'el_speaker_1',
      categoryKey: 'electronics',
      subType: 'speaker',
      title: 'JBL Charge 5 Portable Waterproof Bluetooth Speaker (40W)',
      priceText: '₹13,499',
      source: 'Amazon vs. Flipkart vs. Nearby Brand Store',
      badge: 'Best Value: Nearby Store',
      bestValuePlatform: 'Nearby JBL Brand Store (Free Carrying Case & Instant Pickup)',
      analysis: 'IP67 dust & water resistant • Built-in powerbank • Authorized JBL hub',
      isAiPick: false,
      quotes: [
        {'dealer': 'JBL Brand Store (Indiranagar)', 'price': '₹13,499', 'eta': 'Instant Pickup', 'note': 'BEST VALUE: Free hard case'},
        {'dealer': 'Amazon Electronics', 'price': '₹13,999', 'eta': 'Tomorrow', 'note': 'Standard delivery'},
      ],
    ),
    CatalogItem(
      id: 'el_tv_1',
      categoryKey: 'electronics',
      subType: 'tv',
      title: 'LG 55-inch 4K Smart OLED TV (OLED55C3)',
      priceText: '₹1,14,990',
      source: 'Reliance Digital vs. Croma vs. Flipkart',
      badge: 'Best Value: Reliance Digital',
      bestValuePlatform: 'Reliance Digital (Free Installation + 3-Year Panel Warranty)',
      analysis: 'Panel replacement SLA < 48 hrs • Free wall-mount installation',
      isAiPick: true,
      quotes: [
        {'dealer': 'Reliance Digital (HSR)', 'price': '₹1,14,990', 'eta': 'Same Day Wallmount', 'note': 'BEST VALUE: 3-yr panel warranty'},
        {'dealer': 'Croma Megastore', 'price': '₹1,16,500', 'eta': 'Tomorrow', 'note': 'Free soundbar combo offer'},
      ],
    ),

    // 4. Food Delivery App Portal
    CatalogItem(
      id: 'fd_1',
      categoryKey: 'food',
      subType: 'biryani',
      title: 'Meghana Foods Special Chicken Biryani (Family Pack)',
      priceText: '₹340',
      source: 'Swiggy vs. Zomato vs. Ownly vs. Direct Restaurant',
      badge: 'Best Value: Direct / Ownly',
      bestValuePlatform: 'Direct Delivery / Ownly (Save ₹65 vs. Swiggy/Zomato Surge)',
      analysis: 'No platform surge fee • Fresh hot packing • Doorstep delivery in 35 mins',
      isAiPick: true,
      quotes: [
        {'dealer': 'Direct Restaurant Takeaway/Delivery', 'price': '₹340', 'eta': '30 Mins', 'note': 'BEST VALUE: Free extra salan'},
        {'dealer': 'Ownly App Deal', 'price': '₹355', 'eta': '35 Mins', 'note': 'Flat ₹40 coupon applied'},
        {'dealer': 'Swiggy Delivery', 'price': '₹405', 'eta': '35 Mins', 'note': 'Includes ₹45 delivery + surge'},
        {'dealer': 'Zomato Gold', 'price': '₹395', 'eta': '32 Mins', 'note': 'Includes packing charge'},
      ],
    ),

    // 5. Water
    CatalogItem(
      id: 'wt_1',
      categoryKey: 'water',
      subType: '20l_can',
      title: '20L RO Mineral Water Can Subscription (30 Cans)',
      priceText: '₹1,050 / mo',
      source: 'ISI Certified RO Plant • HSR Layout / BTM / Indiranagar',
      badge: 'Morning 7 AM Slot',
      analysis: 'TDS 65 ppm tested • Free dispenser sanitization • Daily 7 AM doorstep delivery',
      isAiPick: true,
      quotes: [
        {'dealer': 'HSR Aqua Pure Agency', 'price': '₹1,050', 'eta': 'Daily 7:00 AM', 'note': 'Includes dispenser sanitization'},
        {'dealer': 'Koramangala Water Hub', 'price': '₹1,020', 'eta': 'Morning Slot', 'note': 'Refill exchange guarantee'},
      ],
    ),

    // 6. Home Services
    CatalogItem(
      id: 'hs_1',
      categoryKey: 'home_services',
      subType: 'ac_repair',
      title: 'Split AC Foam-Jet Service & Gas Pressure Check',
      priceText: '₹499',
      source: 'Background Verified Technician • Bengaluru Doorstep',
      badge: '30-Day Guarantee',
      analysis: 'Fixed rate card • 30-day service rework guarantee • Original spares',
      isAiPick: true,
      quotes: [
        {'dealer': 'Bengaluru Pro Techs', 'price': '₹499', 'eta': '60 Mins', 'note': '30-day service warranty'},
      ],
    ),

    // 7. Construction Materials
    CatalogItem(
      id: 'cm_1',
      categoryKey: 'construction',
      subType: 'cement',
      title: 'UltraTech OPC 53 Grade Cement (50 Bags)',
      priceText: '₹18,250',
      source: 'Wholesale Yard Depot • Peenya Industrial Area',
      badge: 'Bulk Yard Direct',
      analysis: 'Fresh batch < 10 days • Same-day unloading tipper support • GST weighbridge slip',
      isAiPick: true,
      quotes: [
        {'dealer': 'Peenya Wholesale Depot', 'price': '₹18,250', 'eta': 'Same Day', 'note': 'Free unloading within 15 km'},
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
      if (activeCategory == 'properties') {
        if (activeSubFilter == '2bhk') {
          matchesSub = item.title.contains('2BHK');
        } else if (activeSubFilter == 'city') {
          matchesSub = item.isCity;
        } else if (activeSubFilter == 'outskirts') {
          matchesSub = !item.isCity;
        } else if (activeSubFilter == 'ai_pick') {
          matchesSub = item.isAiPick;
        } else if (activeSubFilter == 'metro') {
          matchesSub = item.nearMetro;
        } else if (activeSubFilter == 'bus_stop') {
          matchesSub = item.nearBusStop;
        }
      } else if (activeCategory == 'electronics') {
        if (activeSubFilter == 'phone') {
          matchesSub = item.subType == 'phone';
        } else if (activeSubFilter == 'laptop') {
          matchesSub = item.subType == 'laptop';
        } else if (activeSubFilter == 'headphone') {
          matchesSub = item.subType == 'headphone';
        } else if (activeSubFilter == 'speaker') {
          matchesSub = item.subType == 'speaker';
        } else if (activeSubFilter == 'tv') {
          matchesSub = item.subType == 'tv';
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
          widget.isKannada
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
              widget.isKannada ? 'ಒಂದು ಸರ್ಚ್. ಹಲವು ಆಯ್ಕೆಗಳು. ಅತ್ಯುತ್ತಮ ಆಯ್ಕೆ ಮಾಡಿ.' : 'ONE SEARCH. MANY OPTIONS. CHOOSE THE BEST.',
              style: TextStyle(color: widget.textSecondary, fontSize: 10, fontWeight: FontWeight.w500),
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: Icon(widget.isDarkMode ? Icons.wb_sunny : Icons.nightlight_round, color: widget.gold),
            onPressed: widget.onToggleTheme,
          ),
          TextButton.icon(
            onPressed: widget.onToggleLanguage,
            icon: Icon(Icons.language, color: widget.gold, size: 18),
            label: Text(
              widget.isKannada ? 'EN' : 'ಕನ್ನಡ',
              style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 12),
            ),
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
          BottomNavigationBarItem(icon: const Icon(Icons.home), label: widget.isKannada ? 'ಹೋಮ್' : 'Home'),
          BottomNavigationBarItem(
            icon: Badge(
              label: Text('${savedCarts.length + savedItems.length + priceAlerts.length + askedQuotations.length}'),
              child: const Icon(Icons.bookmark),
            ),
            label: widget.isKannada ? 'ಉಳಿಸಲಾಗಿದೆ' : 'Saved Hub',
          ),
          BottomNavigationBarItem(icon: const Icon(Icons.assessment), label: widget.isKannada ? 'ವರದಿಗಳು' : 'Enquiries & Reports'),
          BottomNavigationBarItem(icon: const Icon(Icons.person), label: widget.isKannada ? 'ಪ್ರೊಫೈಲ್' : 'Profile'),
        ],
      ),
      body: IndexedStack(
        index: activeTab,
        children: [
          _buildHomeFeedTab(),
          _buildSavedHubTab(),
          _buildEnquiriesAndReportsTab(),
          _buildProfileTab(),
        ],
      ),
    );
  }

  // TAB 0: HOME / FEED
  Widget _buildHomeFeedTab() {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          TextField(
            onChanged: (val) => setState(() => searchQuery = val),
            style: TextStyle(color: widget.textPrimary, fontSize: 14),
            decoration: InputDecoration(
              hintText: widget.isKannada ? 'AI ಯನ್ನು ಕೇಳಿ (ಉದಾ: ಸ್ಯಾಮ್ಸಂಗ್, ಐಫೋನ್, ಲ್ಯಾಪ್‌ಟಾಪ್, ಸ್ಪೀಕರ್)...' : 'Ask AI what you want (e.g. Samsung, iPhone, Laptop, Speaker)...',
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
            widget.isKannada ? 'ವಿಭಾಗಗಳು & ಪೋರ್ಟಲ್‌ಗಳು' : 'Explore Categories (Portals)',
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
              _buildCategoryTile('Smartphones & Electronics', 'Phones • Laptops • Headphones • Speakers', Icons.devices, 'electronics'),
              _buildCategoryTile('Rent, House & Land', 'City/Outskirts • 2BHK • Metro/Bus', Icons.location_city, 'properties'),
              _buildCategoryTile('Food Delivery App', 'Swiggy vs Zomato vs Ownly vs Direct', Icons.fastfood, 'food'),
              _buildCategoryTile('Bikes, Cars & Vehicles', 'Showroom Quotes • Insurance & EMI', Icons.directions_car, 'vehicles'),
              _buildCategoryTile('Water Delivery App', '20L RO Cans & 6k/12k Tankers', Icons.water_drop, 'water'),
              _buildCategoryTile('Construction Materials', 'Cement, Steel TMT, Sand & Bricks', Icons.construction, 'construction'),
            ],
          ),
          const SizedBox(height: 16),

          // DYNAMIC ELECTRONICS SUB-FILTER BAR
          if (activeCategory == 'electronics') ...[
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
                    widget.isKannada ? 'ಎಲೆಕ್ಟ್ರಾನಿಕ್ಸ್ ವಿಭಾಗದ ಫಿಲ್ಟರ್‌ಗಳು' : 'Electronics & Gadgets Sub-Filters',
                    style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13),
                  ),
                  const SizedBox(height: 8),
                  SingleChildScrollView(
                    scrollDirection: Axis.horizontal,
                    child: Row(
                      children: [
                        _buildSubFilterChip('All Electronics', 'all'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Smartphones', 'phone'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Laptops & MacBooks', 'laptop'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Headphones & Earbuds', 'headphone'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Bluetooth Speakers', 'speaker'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('TVs & Appliances', 'tv'),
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
                    const SizedBox(height: 10),
                    Row(
                      children: [
                        Expanded(
                          child: ElevatedButton.icon(
                            onPressed: () => _showQuoteModal(item),
                            icon: const Icon(Icons.scale, size: 14),
                            label: const Text('Compare Quotes', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11)),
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
  Widget _buildSavedHubTab() {
    return DefaultTabController(
      length: 4,
      child: Scaffold(
        backgroundColor: widget.bg,
        appBar: AppBar(
          backgroundColor: widget.cardBg,
          elevation: 0,
          title: Text(widget.isKannada ? 'ಉಳಿಸಲಾದ ಆಫರ್‌ಗಳ ಹಬ್' : 'Saved Hub & Quotations', style: TextStyle(color: widget.textPrimary, fontSize: 16, fontWeight: FontWeight.bold)),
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
                  child: const Text('Cart 1: 50 Cement Bags + 20L RO Water Cans (Ready for Checkout)', style: TextStyle(fontSize: 12)),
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
                  child: const Text('🔔 Price Alert: Honda SP 125 price dropped by ₹1,200 at Ananda Honda', style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Colors.green)),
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
  Widget _buildEnquiriesAndReportsTab() {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(widget.isKannada ? 'ಎನ್‌ಕ್ವೈರಿ & ದರ ವರದಿಗಳು' : 'Enquiries & Comparison Reports', style: TextStyle(color: widget.textPrimary, fontSize: 18, fontWeight: FontWeight.bold)),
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
                    Text(widget.isKannada ? 'ದಾಖಲೆ ವರದಿ ರಫ್ತು' : 'Export Side-by-Side PDF / Excel Report', style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 14)),
                  ],
                ),
                const SizedBox(height: 8),
                Text(
                  widget.isKannada ? 'ಎಲ್ಲಾ ಶೋರೂಮ್‌ಗಳ ಆನ್-ರೋಡ್ ದರ, ಇನ್ಶೂರೆನ್ಸ್ ವಿವರ ಮತ್ತು ಡೆಲಿವರಿ ಸಮಯದ ವರದಿ ರಫ್ತು ಮಾಡಿ.' : 'Download side-by-side dealer quotes, food app delivery fee breakdowns, and 2BHK rental rate reports.',
                  style: TextStyle(color: widget.textSecondary, fontSize: 12),
                ),
                const SizedBox(height: 12),
                ElevatedButton.icon(
                  onPressed: () {
                    ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Report generated & downloaded to device.')));
                  },
                  icon: const Icon(Icons.download, size: 16),
                  label: const Text('Export Comparison Report', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 12)),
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
  Widget _buildProfileTab() {
    final TextEditingController deleteController = TextEditingController();
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(widget.isKannada ? 'ನನ್ನ ಪ್ರೊಫೈಲ್ & ವಿವರಗಳು' : 'Personal Info & Profile Details', style: TextStyle(color: widget.textPrimary, fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 16),
          Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(color: widget.cardBg, borderRadius: BorderRadius.circular(16), border: Border.all(color: widget.borderColor)),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text('User: Bengaluru Resident Member', style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 14)),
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
                  widget.isKannada
                      ? 'ನಿಮ್ಮ ವೈಯಕ್ತಿಕ ಮಾಹಿತಿಯನ್ನು ಅಳಿಸಲು ವಿನಂತಿಸಿ. ಈ ವಿನಂತಿಯನ್ನು ಬ್ಯಾಕೆಂಡ್ ಡಾಟಾಬೇಸ್‌ನಲ್ಲಿ ಸುರಕ್ಷಿತವಾಗಿ ಸಂಗ್ರಹಿಸಲಾಗುತ್ತದೆ.'
                      : 'Request complete deletion of personal profile data. The deletion log is saved in the backend database queue for compliance.',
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
            Text('Quotes: ${item.title}', style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 16)),
            const SizedBox(height: 12),
            ...item.quotes.map((q) => Container(
                  margin: const EdgeInsets.only(bottom: 8),
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(color: widget.bg, borderRadius: BorderRadius.circular(12), border: Border.all(color: widget.borderColor)),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(q['dealer']!, style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13)),
                          Text(q['note']!, style: TextStyle(color: widget.textSecondary, fontSize: 11)),
                        ],
                      ),
                      ElevatedButton(
                        onPressed: () => lockQuote(item.title, q['dealer']!, q['price']!),
                        style: ElevatedButton.styleFrom(backgroundColor: widget.gold, foregroundColor: Colors.black),
                        child: const Text('Lock Quote', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11)),
                      )
                    ],
                  ),
                )),
          ],
        ),
      ),
    );
  }
}
