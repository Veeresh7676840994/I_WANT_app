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
  final String subType;
  final String title;
  final String priceText;
  final String source;
  final String badge;
  final String analysis;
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
  List<Map<String, String>> savedQuotes = [];

  final List<CatalogItem> catalog = [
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
    CatalogItem(
      id: 'prop_1',
      categoryKey: 'travels',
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
      categoryKey: 'travels',
      subType: 'rental',
      title: '3BHK Villa / Gated Farmhouse • Yelahanka Outskirts / Devanahalli',
      priceText: '₹24,000/mo',
      source: 'Outskirts / Village • Near Main Highway • Bus Stop 200m',
      badge: 'Outskirts Villa • Green Zone',
      analysis: 'Quiet green residential zone • Solar power backup • Near Airport link road',
      isAiPick: false,
      isCity: false,
      nearMetro: false,
      nearMainRoad: true,
      nearBusStop: true,
      quotes: [
        {'dealer': 'Outskirts Green Estates', 'price': '₹24,000/mo', 'eta': '1 Week', 'note': 'Organic garden access + borewell'},
      ],
    ),
    CatalogItem(
      id: 'ts_1',
      categoryKey: 'travels',
      subType: 'train_bus',
      title: 'Bengaluru → Gokarna / Udupi / Mangaluru Express',
      priceText: 'From ₹540',
      source: 'KSRTC Sleeper / Budget Train / AC Train / Flight Fares',
      badge: 'Direct Fare • No Buy/Rent',
      analysis: 'E app use maddidre kadime brutte: Direct fare guarantee comparing Train, Bus, Car & Flight',
      isAiPick: true,
      quotes: [
        {'dealer': 'KSRTC Sleeper Direct', 'price': '₹850', 'eta': 'Overnight', 'note': 'Direct platform booking'},
        {'dealer': 'Budget Train Express', 'price': '₹540', 'eta': '9 Hours', 'note': 'No platform surge fee'},
        {'dealer': 'AC Sleeper Bus Combo', 'price': '₹920', 'eta': 'Overnight', 'note': 'Drop at Beach Junction'},
      ],
    ),
    CatalogItem(
      id: 'ts_2',
      categoryKey: 'travels',
      subType: 'stay',
      title: 'Gokarna Beachfront Sea-View Homestay / Cottage',
      priceText: '₹1,850/night',
      source: 'Kudle / Om Beach Near • 150m Walk to Shore',
      badge: 'Beach Near Stay',
      analysis: '200m walking distance to Om Beach • 24x7 power backup • Bike rental available',
      isAiPick: true,
      quotes: [
        {'dealer': 'Coastal Sunset Homestay', 'price': '₹1,850/night', 'eta': 'Instant Confirmation', 'note': 'Free breakfast + Beach access'},
      ],
    ),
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
    CatalogItem(
      id: 'wt_2',
      categoryKey: 'water',
      subType: 'tanker',
      title: '6,000L / 12,000L Potable Water Tanker Delivery',
      priceText: '₹1,200 / load',
      source: 'Cauvery & Tested Borewell Springs • Bengaluru City Delivery',
      badge: '6,000L & 12,000L Tanker',
      analysis: 'GPS tracked tanker • Lab-tested potable water • Emergency 2-hour dispatch',
      isAiPick: true,
      quotes: [
        {'dealer': 'Bengaluru Express Water Tankers', 'price': '₹1,200 (6kL)', 'eta': '2 Hours', 'note': 'Fresh spring water slip'},
        {'dealer': 'City Bulk Water Heavy Tipper', 'price': '₹2,100 (12kL)', 'eta': '3 Hours', 'note': 'High-flow pump pipe included'},
      ],
    ),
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
        {'dealer': 'Yelahanka Builders Yard', 'price': '₹18,500', 'eta': '4 Hours', 'note': 'Weighbridge certificate slip'},
      ],
    ),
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
    CatalogItem(
      id: 'el_1',
      categoryKey: 'electronics',
      subType: 'phone',
      title: 'Samsung Galaxy S24 Ultra (256GB)',
      priceText: '₹1,19,999',
      source: 'Brand Store vs. Online Marketplaces • Koramangala',
      badge: 'Offline vs Online',
      analysis: 'Authorized service hub < 2.5 km • 1-yr brand warranty • Direct Store Pickup',
      isAiPick: true,
      quotes: [
        {'dealer': 'Indiranagar Brand Store', 'price': '₹1,19,999', 'eta': 'Instant Pickup', 'note': 'Includes ₹8,000 bank cashback'},
        {'dealer': 'Online Marketplace Partner', 'price': '₹1,21,500', 'eta': '2 Days', 'note': 'Standard warranty'},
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
          item.badge.toLowerCase().contains(q);

      bool matchesSub = true;
      if (activeCategory == 'travels') {
        if (activeSubFilter == '2bhk') {
          matchesSub = item.subType == 'rental' && item.title.contains('2BHK');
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
        } else if (activeSubFilter == 'train') {
          matchesSub = item.subType == 'train_bus' || item.source.contains('Train');
        } else if (activeSubFilter == 'stays') {
          matchesSub = item.subType == 'stay';
        }
      } else if (activeCategory == 'water') {
        if (activeSubFilter == '20l_can') {
          matchesSub = item.subType == '20l_can';
        } else if (activeSubFilter == 'tanker') {
          matchesSub = item.subType == 'tanker';
        }
      }

      return matchesCat && matchesSearch && matchesSub;
    }).toList();
  }

  void lockQuote(String title, String dealer, String price) {
    setState(() {
      savedQuotes.add({'title': title, 'dealer': dealer, 'price': price});
    });
    Navigator.of(context).pop();
    showSavedDrawer();
  }

  void showSavedDrawer() {
    showModalBottomSheet(
      context: context,
      backgroundColor: widget.cardBg,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (ctx) => Container(
        padding: const EdgeInsets.all(20),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  widget.isKannada ? 'ಉಳಿಸಲಾದ ಆಫರ್‌ಗಳು' : 'Saved Items & Locked Quotes',
                  style: const TextStyle(
                    fontSize: 16,
                    fontWeight: FontWeight.bold,
                    color: Color(0xFF2E7D32),
                  ),
                ),
                IconButton(
                  icon: const Icon(Icons.close),
                  onPressed: () => Navigator.of(ctx).pop(),
                ),
              ],
            ),
            const SizedBox(height: 12),
            if (savedQuotes.isEmpty)
              Padding(
                padding: const EdgeInsets.symmetric(vertical: 20),
                child: Text(
                  widget.isKannada ? 'ಇನ್ನೂ ಯಾವುದೇ ಆಫರ್ ಉಳಿಸಲಾಗಿಲ್ಲ.' : 'No saved quotes yet. Click "Lock Quote" to store offers.',
                  style: TextStyle(color: widget.textSecondary, fontSize: 13),
                ),
              )
            else
              ...savedQuotes.map(
                (s) => Container(
                  margin: const EdgeInsets.only(bottom: 8),
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: widget.isDarkMode ? Colors.black26 : Colors.grey.shade100,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: const Color(0xFF2E7D32).withOpacity(0.3)),
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(s['title']!, style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 13)),
                          Text(s['dealer']!, style: TextStyle(color: widget.textSecondary, fontSize: 11)),
                        ],
                      ),
                      Text(s['price']!, style: const TextStyle(color: Color(0xFF2E7D32), fontWeight: FontWeight.bold, fontSize: 13)),
                    ],
                  ),
                ),
              ),
          ],
        ),
      ),
    );
  }

  void showQuoteModal(CatalogItem item) {
    showModalBottomSheet(
      context: context,
      backgroundColor: widget.cardBg,
      isScrollControlled: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (ctx) => Container(
        padding: const EdgeInsets.all(20),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Expanded(
                  child: Text(
                    'Quote Comparison: ${item.title}',
                    style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 16),
                  ),
                ),
                IconButton(
                  icon: const Icon(Icons.close),
                  onPressed: () => Navigator.of(ctx).pop(),
                ),
              ],
            ),
            const SizedBox(height: 12),
            ...item.quotes.map(
              (q) => Container(
                margin: const EdgeInsets.only(bottom: 10),
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: widget.isDarkMode ? Colors.grey.shade900 : Colors.grey.shade100,
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: widget.borderColor),
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(q['dealer']!, style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13)),
                          Text(q['note']!, style: TextStyle(color: widget.textSecondary, fontSize: 11)),
                          Text('ETA: ${q['eta']}', style: const TextStyle(color: Color(0xFF2E7D32), fontSize: 10, fontWeight: FontWeight.bold)),
                        ],
                      ),
                    ),
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.end,
                      children: [
                        Text(q['price']!, style: const TextStyle(color: Color(0xFF2E7D32), fontWeight: FontWeight.w900, fontSize: 14)),
                        const SizedBox(height: 6),
                        ElevatedButton(
                          onPressed: () => lockQuote(item.title, q['dealer']!, q['price']!),
                          style: ElevatedButton.styleFrom(
                            backgroundColor: widget.gold,
                            foregroundColor: Colors.black,
                            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
                          ),
                          child: const Text('Lock Quote', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11)),
                        ),
                      ],
                    )
                  ],
                ),
              ),
            )
          ],
        ),
      ),
    );
  }

  void showServiceModal(CatalogItem item) {
    showModalBottomSheet(
      context: context,
      backgroundColor: widget.cardBg,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (ctx) => Container(
        padding: const EdgeInsets.all(20),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Expanded(
                  child: Text(
                    'Service Analysis: ${item.title}',
                    style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 16),
                  ),
                ),
                IconButton(
                  icon: const Icon(Icons.close),
                  onPressed: () => Navigator.of(ctx).pop(),
                ),
              ],
            ),
            const SizedBox(height: 12),
            Container(
              padding: const EdgeInsets.all(12),
              decoration: BoxDecoration(
                color: Colors.blue.withOpacity(0.1),
                borderRadius: BorderRadius.circular(12),
                border: Border.all(color: Colors.blue.withOpacity(0.3)),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Text('Maintenance & Warranty Audit', style: TextStyle(color: Colors.blue, fontWeight: FontWeight.bold, fontSize: 13)),
                  const SizedBox(height: 4),
                  Text(item.analysis, style: TextStyle(color: widget.textPrimary, fontSize: 12)),
                ],
              ),
            ),
          ],
        ),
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
    final tTagline = widget.isKannada
        ? 'ಒಂದು ಸರ್ಚ್. ಹಲವು ಆಯ್ಕೆಗಳು. ಅತ್ಯುತ್ತಮ ಆಯ್ಕೆ ಮಾಡಿ.'
        : 'ONE SEARCH. MANY OPTIONS. CHOOSE THE BEST.';
    final tPlaceholder = widget.isKannada
        ? 'ನಿಮಗೆ ಬೇಕಾದ್ದನ್ನು AI ಯನ್ನು ಕೇಳಿ (ಉದಾ: ಹೊಂಡಾ SP 125, 2BHK ಬಾಡಿಗೆ, ಸಿಮೆಂಟ್, ನೀರು)...'
        : 'Ask AI what you want (e.g. Honda SP 125, 2BHK Rent, Cement, Water)...';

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
                    color: widget.gold.withOpacity(0.15),
                    borderRadius: BorderRadius.circular(6),
                    border: Border.all(color: widget.gold.withOpacity(0.4)),
                  ),
                  child: Text(
                    'WEB',
                    style: TextStyle(color: widget.gold, fontSize: 10, fontWeight: FontWeight.bold),
                  ),
                ),
              ],
            ),
            Text(
              tTagline,
              style: TextStyle(color: widget.textSecondary, fontSize: 10, fontWeight: FontWeight.w500),
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: Icon(widget.isDarkMode ? Icons.wb_sunny : Icons.nightlight_round, color: widget.gold),
            onPressed: widget.onToggleTheme,
            tooltip: widget.isDarkMode ? 'Light Theme' : 'Dark Theme',
          ),
          TextButton.icon(
            onPressed: widget.onToggleLanguage,
            icon: Icon(Icons.language, color: widget.gold, size: 18),
            label: Text(
              widget.isKannada ? 'EN' : 'ಕನ್ನಡ',
              style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 12),
            ),
          ),
          IconButton(
            icon: Badge(
              label: Text('${savedQuotes.length}'),
              child: const Icon(Icons.bookmark_border, color: Color(0xFF2E7D32)),
            ),
            onPressed: showSavedDrawer,
            tooltip: 'Saved Quotes',
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Search Box
            TextField(
              onChanged: (val) {
                setState(() {
                  searchQuery = val;
                });
              },
              style: TextStyle(color: widget.textPrimary, fontSize: 14),
              decoration: InputDecoration(
                hintText: tPlaceholder,
                hintStyle: TextStyle(color: widget.textSecondary, fontSize: 13),
                prefixIcon: Icon(Icons.auto_awesome, color: widget.gold),
                filled: true,
                fillColor: widget.cardBg,
                contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
                enabledBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(16),
                  borderSide: BorderSide(color: widget.gold.withOpacity(0.5), width: 1.5),
                ),
                focusedBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(16),
                  borderSide: BorderSide(color: widget.gold, width: 2),
                ),
              ),
            ),
            const SizedBox(height: 20),

            // Symmetrical 2x3 Explore Categories Grid
            Text(
              widget.isKannada ? 'ವಿಭಾಗಗಳನ್ನು ಅನ್ವೇಷಿಸಿ (ಮಿನಿ-ಆಪ್ ನಂತೆ)' : 'Explore Categories (Category Portals)',
              style: TextStyle(color: widget.textPrimary, fontSize: 18, fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),
            GridView.count(
              crossAxisCount: MediaQuery.of(context).size.width > 700 ? 3 : 2,
              shrinkWrap: true,
              physics: const NeverScrollableScrollPhysics(),
              crossAxisSpacing: 10,
              mainAxisSpacing: 10,
              childAspectRatio: 2.2,
              children: [
                _buildCategoryCard(
                  title: widget.isKannada ? 'ನಿರ್ಮಾಣ ಸಾಮಗ್ರಿಗಳು' : 'Construction Materials',
                  desc: 'Cement, TMT Steel, Sand, Bricks & Tiles',
                  icon: Icons.construction,
                  catKey: 'construction',
                ),
                _buildCategoryCard(
                  title: widget.isKannada ? 'ಟ್ರಾವೆಲ್ಸ್ ಮತ್ತು ಸ್ಟೇಗಳು / ಮನೆಗಳು' : 'Travels, Stays & Rentals',
                  desc: 'Stays, Rentals, 2BHK, Metro, Train & Flights',
                  icon: Icons.flight_takeoff,
                  catKey: 'travels',
                ),
                _buildCategoryCard(
                  title: widget.isKannada ? 'ನೀರು (ವಾಟರ್ ಆಪ್)' : 'Water Delivery App',
                  desc: '20L RO Cans & 6k/12k Water Tankers',
                  icon: Icons.water_drop,
                  catKey: 'water',
                ),
                _buildCategoryCard(
                  title: widget.isKannada ? 'ಹೋಮ್ ಸರ್ವಿಸ್' : 'Home Services',
                  desc: 'Electrician, Plumber, AC Repair & Cleaning',
                  icon: Icons.home_repair_service,
                  catKey: 'home_services',
                ),
                _buildCategoryCard(
                  title: widget.isKannada ? 'ಬೈಕ್, ಕಾರ್ & ವಾಹನಗಳು' : 'Bikes, Cars & Vehicles',
                  desc: 'Bikes, Scooters, Cars, Insurance & EMI',
                  icon: Icons.directions_car,
                  catKey: 'vehicles',
                ),
                _buildCategoryCard(
                  title: widget.isKannada ? 'ಸ್ಮಾರ್ಟ್‌ಫೋನ್ & ಎಲೆಕ್ಟ್ರಾನಿಕ್ಸ್' : 'Smartphones & Electronics',
                  desc: 'Phones, Laptops, Earbuds & TV',
                  icon: Icons.devices,
                  catKey: 'electronics',
                ),
              ],
            ),
            const SizedBox(height: 16),

            // DYNAMIC CATEGORY SUB-FILTER BAR (For Travels/Stays/Rentals, Water, Vehicles, etc.)
            if (activeCategory == 'travels') ...[
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: widget.cardBg,
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(color: widget.gold.withOpacity(0.4)),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      widget.isKannada ? 'ಪ್ರಯಾಣ, ಸ್ಟೇ & ಮನೆ ಬಾಡಿಗೆ ಫಿಲ್ಟರ್‌ಗಳು' : 'Travel, Stay & Rental House Filters',
                      style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13),
                    ),
                    const SizedBox(height: 8),
                    SingleChildScrollView(
                      scrollDirection: Axis.horizontal,
                      child: Row(
                        children: [
                          _buildSubFilterChip('All', 'all'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('2BHK Rate', '2bhk'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('City / Inside', 'city'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('Outskirts / Village', 'outskirts'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('AI Pick', 'ai_pick'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('Near Metro', 'metro'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('Near Bus Stop', 'bus_stop'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('Train Fares', 'train'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('Beach Stays', 'stays'),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
            ] else if (activeCategory == 'water') ...[
              Container(
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: widget.cardBg,
                  borderRadius: BorderRadius.circular(14),
                  border: Border.all(color: widget.gold.withOpacity(0.4)),
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      widget.isKannada ? 'ನೀರು ಪೂರೈಕೆ ಫಿಲ್ಟರ್‌ಗಳು (ವಾಟರ್ ಆಪ್)' : 'Water Delivery Portal Filters',
                      style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 13),
                    ),
                    const SizedBox(height: 8),
                    SingleChildScrollView(
                      scrollDirection: Axis.horizontal,
                      child: Row(
                        children: [
                          _buildSubFilterChip('All Water', 'all'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('20L RO Cans', '20l_can'),
                          const SizedBox(width: 6),
                          _buildSubFilterChip('Water Tanker (6k/12k L)', 'tanker'),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 16),
            ],

            // Active Listings Header
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  widget.isKannada ? 'ಆಫರ್‌ಗಳು & ದರಗಳು' : 'Verified Offers & Portal Rates',
                  style: TextStyle(color: widget.gold, fontSize: 16, fontWeight: FontWeight.bold),
                ),
                Text(
                  'Showing ${filteredCatalog.length} item(s)',
                  style: TextStyle(color: widget.textSecondary, fontSize: 12),
                ),
              ],
            ),
            const SizedBox(height: 12),

            // Listing Feed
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
                              color: widget.gold.withOpacity(0.15),
                              borderRadius: BorderRadius.circular(6),
                              border: Border.all(color: widget.gold.withOpacity(0.4)),
                            ),
                            child: Text(item.badge, style: TextStyle(color: widget.gold, fontSize: 10, fontWeight: FontWeight.bold)),
                          ),
                          Text(item.priceText, style: const TextStyle(color: Color(0xFF2E7D32), fontWeight: FontWeight.w900, fontSize: 15)),
                        ],
                      ),
                      const SizedBox(height: 6),
                      Text(item.title, style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 14)),
                      Text(item.source, style: TextStyle(color: widget.textSecondary, fontSize: 11)),
                      const SizedBox(height: 8),
                      Container(
                        padding: const EdgeInsets.all(8),
                        decoration: BoxDecoration(
                          color: Colors.blue.withOpacity(0.1),
                          borderRadius: BorderRadius.circular(8),
                        ),
                        child: Text(item.analysis, style: const TextStyle(color: Colors.blue, fontSize: 11)),
                      ),
                      const SizedBox(height: 10),
                      Row(
                        children: [
                          Expanded(
                            child: ElevatedButton.icon(
                              onPressed: () => showQuoteModal(item),
                              icon: const Icon(Icons.scale, size: 14),
                              label: const Text('Compare Quotes', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 11)),
                              style: ElevatedButton.styleFrom(
                                backgroundColor: widget.gold,
                                foregroundColor: Colors.black,
                                padding: const EdgeInsets.symmetric(vertical: 8),
                              ),
                            ),
                          ),
                          const SizedBox(width: 8),
                          Expanded(
                            child: OutlinedButton.icon(
                              onPressed: () => showServiceModal(item),
                              icon: Icon(Icons.build, size: 14, color: widget.gold),
                              label: Text('Service Analysis', style: TextStyle(color: widget.gold, fontWeight: FontWeight.bold, fontSize: 11)),
                              style: OutlinedButton.styleFrom(
                                side: BorderSide(color: widget.gold),
                                padding: const EdgeInsets.symmetric(vertical: 8),
                              ),
                            ),
                          ),
                        ],
                      )
                    ],
                  ),
                );
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildCategoryCard({
    required String title,
    required String desc,
    required IconData icon,
    required String catKey,
  }) {
    final isSelected = activeCategory == catKey;
    return InkWell(
      onTap: () {
        setState(() {
          activeCategory = isSelected ? 'all' : catKey;
          activeSubFilter = 'all';
        });
      },
      borderRadius: BorderRadius.circular(14),
      child: Container(
        padding: const EdgeInsets.all(10),
        decoration: BoxDecoration(
          color: isSelected ? widget.gold.withOpacity(0.2) : widget.cardBg,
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
                  Text(
                    title,
                    style: TextStyle(color: widget.textPrimary, fontWeight: FontWeight.bold, fontSize: 12),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                  Text(
                    desc,
                    style: TextStyle(color: widget.textSecondary, fontSize: 9),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
