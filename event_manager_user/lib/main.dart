import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'package:shared_preferences/shared_preferences.dart';
import 'dart:convert';

void main() {
  runApp(const EventUserApp());
}

class EventUserApp extends StatelessWidget {
  const EventUserApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Event Manager User App',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
        useMaterial3: true,
      ),
      home: const EventHomeScreen(),
    );
  }
}

class EventHomeScreen extends StatefulWidget {
  const EventHomeScreen({super.key});

  @override
  State<EventHomeScreen> createState() => _EventHomeScreenState();
}

class _EventHomeScreenState extends State<EventHomeScreen> {
  final String apiUrl = "https://6ad2236166cd28aed82dad70.mockapi.io/events";

  List<dynamic> _allEvents = [];
  List<dynamic> _filteredEvents = [];
  List<String> _favoriteIds = [];
  bool _isLoading = true;
  bool _showOnlyFavorites = false;
  final TextEditingController _searchController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _loadFavorites();
    _fetchEventsFromCloud();
  }

  // Feature h: Load favorites list from device
  Future<void> _loadFavorites() async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      _favoriteIds = prefs.getStringList('fav_events') ?? [];
    });
  }

  // Feature h: Toggle favorite status
  Future<void> _toggleFavorite(String eventId) async {
    final prefs = await SharedPreferences.getInstance();
    setState(() {
      if (_favoriteIds.contains(eventId)) {
        _favoriteIds.remove(eventId);
      } else {
        _favoriteIds.add(eventId);
      }
    });
    await prefs.setStringList('fav_events', _favoriteIds);
    _filterEvents(_searchController.text);
  }

  // Feature g: Fetch Event list from Cloud MockAPI
  Future<void> _fetchEventsFromCloud() async {
    try {
      final response = await http.get(Uri.parse(apiUrl));
      if (response.statusCode == 200) {
        final List<dynamic> rawData = json.decode(response.body);
        List<dynamic> parsedEvents = [];

        for (var item in rawData) {
          if (item is List) {
            parsedEvents.addAll(item);
          } else if (item is Map) {
            parsedEvents.add(item);
          }
        }

        setState(() {
          _allEvents = parsedEvents;
          _isLoading = false;
        });
        _filterEvents('');
      } else {
        _showErrorSnackBar('Cloud Server Error: ${response.statusCode}');
      }
    } catch (e) {
      setState(() {
        _isLoading = false;
      });
      _showErrorSnackBar('Failed to connect to Cloud Server!');
    }
  }

  // Feature g & h: Search events & Filter favorites
  void _filterEvents(String keyword) {
    setState(() {
      _filteredEvents = _allEvents.where((event) {
        final name = (event['name'] ?? '').toString().toLowerCase();
        final location = (event['location'] ?? '').toString().toLowerCase();
        final query = keyword.toLowerCase();

        bool matchesSearch = name.contains(query) || location.contains(query);
        bool matchesFav = !_showOnlyFavorites || _favoriteIds.contains(event['id'].toString());

        return matchesSearch && matchesFav;
      }).toList();
    });
  }

  void _showErrorSnackBar(String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message), backgroundColor: Colors.red),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Events For You', style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold)),
        backgroundColor: Colors.deepPurple,
        actions: [
          IconButton(
            icon: Icon(
              _showOnlyFavorites ? Icons.favorite : Icons.favorite_border,
              color: Colors.redAccent,
            ),
            tooltip: _showOnlyFavorites ? 'Show All' : 'Show Favorites',
            onPressed: () {
              setState(() {
                _showOnlyFavorites = !_showOnlyFavorites;
              });
              _filterEvents(_searchController.text);
            },
          )
        ],
      ),
      body: Column(
        children: [
          // Search Bar (Feature g)
          Padding(
            padding: const EdgeInsets.all(12.0),
            child: TextField(
              controller: _searchController,
              decoration: InputDecoration(
                hintText: '🔍 Search by name or location...',
                prefixIcon: const Icon(Icons.search),
                border: OutlineInputBorder(borderRadius: BorderRadius.circular(10)),
                contentPadding: const EdgeInsets.symmetric(vertical: 10, horizontal: 15),
              ),
              onChanged: _filterEvents,
            ),
          ),

          // Filter Tabs
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 12),
            child: Row(
              children: [
                Expanded(
                  child: FilterChip(
                    label: Text('All (${_allEvents.length})'),
                    selected: !_showOnlyFavorites,
                    onSelected: (selected) {
                      setState(() => _showOnlyFavorites = false);
                      _filterEvents(_searchController.text);
                    },
                  ),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: FilterChip(
                    label: Text('❤️ Favorites (${_favoriteIds.length})'),
                    selected: _showOnlyFavorites,
                    onSelected: (selected) {
                      setState(() => _showOnlyFavorites = true);
                      _filterEvents(_searchController.text);
                    },
                  ),
                ),
              ],
            ),
          ),
          const Divider(),

          // Event List loaded from Cloud (Feature g)
          Expanded(
            child: _isLoading
                ? const Center(child: CircularProgressIndicator())
                : _filteredEvents.isEmpty
                ? const Center(child: Text('No events found.'))
                : RefreshIndicator(
              onRefresh: _fetchEventsFromCloud,
              child: ListView.builder(
                itemCount: _filteredEvents.length,
                itemBuilder: (context, index) {
                  final event = _filteredEvents[index];
                  final String eventId = (event['id'] ?? '').toString();
                  final bool isFav = _favoriteIds.contains(eventId);
                  final List sessions = event['sessions'] ?? [];

                  return Card(
                    margin: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
                    elevation: 2,
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(10)),
                    child: ExpansionTile(
                      leading: IconButton(
                        icon: Icon(
                          isFav ? Icons.favorite : Icons.favorite_border,
                          color: isFav ? Colors.red : Colors.grey,
                        ),
                        onPressed: () => _toggleFavorite(eventId),
                      ),
                      title: Text(
                        event['name'] ?? 'Untitled Event',
                        style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16),
                      ),
                      subtitle: Text('📅 ${event['date'] ?? 'N/A'} | 📍 ${event['location'] ?? 'N/A'}'),
                      children: [
                        Padding(
                          padding: const EdgeInsets.all(12.0),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text('📝 Description: ${event['description'] ?? 'None'}',
                                  style: const TextStyle(color: Colors.black87)),
                              const SizedBox(height: 8),
                              Text('📌 Sessions (${sessions.length}):',
                                  style: const TextStyle(fontWeight: FontWeight.bold)),
                              const SizedBox(height: 4),
                              ...sessions.map((s) => Container(
                                margin: const EdgeInsets.only(top: 4),
                                padding: const EdgeInsets.all(8),
                                decoration: BoxDecoration(
                                  color: Colors.grey.shade100,
                                  borderRadius: BorderRadius.circular(6),
                                ),
                                child: Row(
                                  children: [
                                    const Icon(Icons.event_note, size: 16, color: Colors.deepPurple),
                                    const SizedBox(width: 6),
                                    Expanded(
                                      child: Text(
                                        '${s['name']} (${s['time']}) - Room: ${s['room'] ?? 'N/A'}',
                                        style: const TextStyle(fontSize: 13),
                                      ),
                                    ),
                                  ],
                                ),
                              )),
                            ],
                          ),
                        )
                      ],
                    ),
                  );
                },
              ),
            ),
          ),
        ],
      ),
    );
  }
}