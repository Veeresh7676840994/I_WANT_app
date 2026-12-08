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
  final String subType; // "phone", "laptop", "headphone", "speaker", "tv", "accessory", "rental", "bike", "car", "tanker"
  final String title;
  final String priceText;
  final String source;
  final String badge;
  final String analysis;
  final String bestValuePlatform;
  final String aiSuggestion; // AI Recommendation reasoning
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
    // 1. Electronics - Smartphones
    CatalogItem(
      id: 'el_phone_1',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Moto g57 5G (8GB RAM / 128GB - Snapdragon Processor)',
      priceText: '₹20,899',
      source: 'Flipkart vs. Amazon India vs. Nearby Store • Koramangala',
      badge: 'Best Value: Flipkart',
      bestValuePlatform: 'Flipkart Deals (Flat ₹1,100 Bank Offer + Free Delivery)',
      aiSuggestion: 'AI Suggestion: Flipkart offers lowest net price (₹20,899). Nearby Brand Store offers instant pickup at ₹21,499.',
      analysis: '7000mAh battery • 50MP Sony OIS camera • 1-yr Motorola brand warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Flipkart Super Deals', 'price': '₹20,899', 'eta': 'Tomorrow', 'note': 'BEST VALUE: Flat ₹1,100 bank discount'},
        {'dealer': 'Amazon India', 'price': '₹21,999', 'eta': '2 Days', 'note': 'Exchange bonus up to ₹3,000'},
        {'dealer': 'Nearby Brand Store (Koramangala)', 'price': '₹21,499', 'eta': 'Instant Pickup', 'note': 'Includes tempered glass + back cover'},
      ],
    ),
    CatalogItem(
      id: 'el_phone_2',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Samsung Galaxy S24 Ultra 5G (256GB)',
      priceText: '₹1,19,999',
      source: 'Amazon India vs. Flipkart vs. Nearby Brand Store • Indiranagar',
      badge: 'Best Value: Nearby Store',
      bestValuePlatform: 'Nearby Brand Store (Instant ₹8,000 Cashback + Free Case)',
      aiSuggestion: 'AI Suggestion: Nearby Brand Store is best for instant pickup & cashback. Amazon is best for No-Cost EMI.',
      analysis: 'Authorized service hub < 2.5 km • 1-yr brand warranty • Direct Store Pickup',
      isAiPick: true,
      quotes: [
        {'dealer': 'Indiranagar Brand Store', 'price': '₹1,19,999', 'eta': 'Instant Pickup', 'note': 'BEST VALUE: Free case + ₹8k cashback'},
        {'dealer': 'Amazon India Deals', 'price': '₹1,20,999', 'eta': 'Tomorrow', 'note': 'No-cost EMI 12 months'},
        {'dealer': 'Flipkart Deals', 'price': '₹1,21,500', 'eta': '2 Days', 'note': 'Standard exchange offer'},
      ],
    ),
    CatalogItem(
      id: 'el_phone_3',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Apple iPhone 15 Pro Max (256GB - Natural Titanium)',
      priceText: '₹1,34,900',
      source: 'Flipkart vs. Amazon India vs. Imagine Apple Store',
      badge: 'Best Value: Flipkart',
      bestValuePlatform: 'Flipkart Deals (Flat ₹9,000 HDFC Card Instant Discount)',
      aiSuggestion: 'AI Suggestion: Flipkart has highest bank discount. Imagine Store recommended for immediate AppleCare+ setup.',
      analysis: 'Apple Care+ eligible • Authorized Apple Service 1.2 km away',
      isAiPick: true,
      quotes: [
        {'dealer': 'Flipkart Super Deals', 'price': '₹1,34,900', 'eta': 'Tomorrow', 'note': 'BEST VALUE: ₹9k HDFC discount'},
        {'dealer': 'Amazon India', 'price': '₹1,36,500', 'eta': '2 Days', 'note': 'Exchange bonus up to ₹15,000'},
        {'dealer': 'Imagine Apple Store (Indiranagar)', 'price': '₹1,39,900', 'eta': 'Instant Pickup', 'note': 'Includes original 20W charger'},
      ],
    ),

    // 2. Electronics - Earbuds & Headphones
    CatalogItem(
      id: 'el_headphone_1',
      categoryKey: 'electronics',
      subType: 'headphone',
      title: 'Mivi One 5G TWS Earbuds / Noise Cancelling Earbuds',
      priceText: '₹1,399',
      source: 'Flipkart vs. Amazon India vs. Nearby Electronics Hub',
      badge: 'Best Value: Flipkart',
      bestValuePlatform: 'Flipkart Deals (Special Launch Price ₹1,399)',
      aiSuggestion: 'AI Suggestion: Flipkart offers lowest launch rate ₹1,399 vs Amazon ₹1,599.',
      analysis: '50-hour playback • Low latency gaming mode • 1-year Mivi warranty',
      isAiPick: true,
      quotes: [
        {'dealer': 'Flipkart Special Deal', 'price': '₹1,399', 'eta': 'Tomorrow', 'note': 'BEST VALUE: Flat 55% Off deal'},
        {'dealer': 'Amazon India', 'price': '₹1,599', 'eta': '2 Days', 'note': 'Standard delivery'},
      ],
    ),

    // 3. Electronics - Laptops
    CatalogItem(
      id: 'el_laptop_1',
      categoryKey: 'electronics',
      subType: 'laptop',
      title: 'Apple MacBook Air M3 (16GB RAM / 512GB SSD)',
      priceText: '₹1,24,900',
      source: 'Amazon India vs. Flipkart vs. SP Road Laptop Hub',
      badge: 'Best Value: SP Road Partner',
      bestValuePlatform: 'SP Road Authorized Store (Free Sleeve + USB-C Hub)',
      aiSuggestion: 'AI Suggestion: SP Road partner offers same price plus ₹3,500 worth free accessories.',
      analysis: 'Battery service reserve ₹2,100/yr • 18-hr real battery run • GST invoice',
      isAiPick: true,
      quotes: [
        {'dealer': 'SP Road Authorized Laptop Store', 'price': '₹1,24,900', 'eta': 'Same Day', 'note': 'BEST VALUE: Free multi-port hub'},
        {'dealer': 'Amazon Electronics', 'price': '₹1,26,900', 'eta': 'Tomorrow', 'note': 'Standard brand warranty'},
        {'dealer': 'Flipkart Deals', 'price': '₹1,25,500', 'eta': '2 Days', 'note': 'No-cost EMI 18 months'},
      ],
    ),

    // 4. Electronics - Auto & Mobile Accessories
    CatalogItem(
      id: 'el_acc_1',
      categoryKey: 'electronics',
      subType: 'accessory',
      title: 'Automunk LED Fog Lights for Universal Motorcycles/Cars',
      priceText: '₹277',
      source: 'Flipkart vs. Amazon India vs. JC Road Accessories Market',
      badge: 'Best Value: Flipkart',
      bestValuePlatform: 'Flipkart Saver Deal (68% Off + Bank Offer)',
      aiSuggestion: 'AI Suggestion: Flipkart is ₹110 cheaper than JC Road retail markets.',
      analysis: '5 Beam modes • Waterproof IP68 casing • Universal mounting bracket',
      isAiPick: false,
      quotes: [
        {'dealer': 'Flipkart Saver Deal', 'price': '₹277', 'eta': '2 Days', 'note': 'BEST VALUE: 68% Off'},
        {'dealer': 'JC Road Auto Market', 'price': '₹380', 'eta': 'Instant Pickup', 'note': 'Fitting labor ₹100 extra'},
      ],
    ),

    // 5. Vehicles
    CatalogItem(
      id: 'veh_1',
      categoryKey: 'vehicles',
      subType: 'bike',
      title: 'Honda SP 125 • Disc Spec',
      priceText: '₹1,04,500',
      source: 'Verified Showroom • Indiranagar, Bengaluru',
      badge: 'Multi-Dealer Matrix',
      aiSuggestion: 'AI Suggestion: Ananda Honda has immediate delivery; Surakshaa Motors includes free helmet.',
      analysis: 'Avg service ₹950/interval • 65 kmpl • 5-yr engine warranty • KA-01 to KA-61 RTO',
      isAiPick: true,
      quotes: [
        {'dealer': 'Surakshaa Motors (HSR Layout)', 'price': '₹1,04,500', 'eta': '2 Days', 'note': 'Free helmet + seat cover'},
        {'dealer': 'Ananda Honda (Indiranagar)', 'price': '₹1,03,800', 'eta': 'Immediate', 'note': 'First year roadside assist included'},
      ],
    ),

    // 6. Properties
    CatalogItem(
      id: 'prop_1',
      categoryKey: 'properties',
      subType: 'rental',
      title: '2BHK Independent Floor • HSR Layout / Electronic City',
      priceText: '₹18,500/mo',
      source: 'City Inside • Near Main Road • Near Namma Metro & BMTC Bus Stop',
      badge: '2BHK Rate • City Zone',
      aiSuggestion: 'AI Suggestion: Direct owner listing saves ₹18,500 brokerage fee.',
      analysis: '2BHK Rate ₹28/sq.ft • Cauvery Water + Borewell • No Brokerage',
      isAiPick: true,
      isCity: true,
      nearMetro: true,
      nearMainRoad: true,
      nearBusStop: true,
      quotes: [
        {'dealer': 'Direct Owner Listing', 'price': '₹18,500/mo', 'eta': 'Immediate Move-In', 'note': 'Deposit 3 months • 24x7 Water'},
      ],
    ),

    // 7. Food Delivery
    CatalogItem(
      id: 'fd_1',
      categoryKey: 'food',
      subType: 'biryani',
      title: 'Meghana Foods Special Chicken Biryani (Family Pack)',
      priceText: '₹340',
      source: 'Swiggy vs. Zomato vs. Ownly vs. Direct Restaurant',
      badge: 'Best Value: Direct / Ownly',
      bestValuePlatform: 'Direct Delivery / Ownly (Save ₹65 vs. Swiggy/Zomato Surge)',
      aiSuggestion: 'AI Suggestion: Ordering direct or via Ownly saves ₹65 in platform surge and delivery fees.',
      analysis: 'No platform surge fee • Fresh hot packing • Doorstep delivery in 35 mins',
      isAiPick: true,
      quotes: [
        {'dealer': 'Direct Restaurant Takeaway/Delivery', 'price': '₹340', 'eta': '30 Mins', 'note': 'BEST VALUE: Free extra salan'},
        {'dealer': 'Swiggy Delivery', 'price': '₹405', 'eta': '35 Mins', 'note': 'Includes ₹45 delivery + surge'},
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
        } else if (activeSubFilter == 'accessory') {
          matchesSub = item.subType == 'accessory';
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
              _buildCategoryTile('Smartphones & Electronics', 'Flipkart vs Amazon vs Nearby Stores', Icons.devices, 'electronics'),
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
                        _buildSubFilterChip('Earbuds & Headphones', 'headphone'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Bluetooth Speakers', 'speaker'),
                        const SizedBox(width: 6),
                        _buildSubFilterChip('Auto & Mobile Acc', 'accessory'),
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
                                style: TextStyle(color: widget.textPrimary, fontSize: 11, fontWeight: FontWeight.w500),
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
                            label: const Text('Compare Platform Quotes', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11)),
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
                  child: const Text('🔔 Price Alert: Moto g57 5G dropped by ₹1,100 on Flipkart', style: TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Colors.green)),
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
                  widget.isKannada ? 'ಎಲ್ಲಾ ಶೋರೂಮ್‌ಗಳ ಆನ್-ರೋಡ್ ದರ, ಇನ್ಶೂರೆನ್ಸ್ ವಿವರ ಮತ್ತು ಡೆಲಿವರಿ ಸಮಯದ ವರದಿ ರಫ್ತು ಮಾಡಿ.' : 'Download side-by-side platform quotes (Flipkart vs Amazon vs Nearby Stores), food app delivery fee breakdowns, and 2BHK rental rate reports.',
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
