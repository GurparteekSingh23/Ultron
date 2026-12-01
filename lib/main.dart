import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:speech_to_text/speech_to_text.dart' as stt;
import 'package:flutter_tts/flutter_tts.dart';

void main() {
  runApp(const UltronApp());
}

class UltronApp extends StatelessWidget {
  const UltronApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Ultron',
      theme: ThemeData.dark().copyWith(
        scaffoldBackgroundColor: const Color(0xFF090B12),
        colorScheme: const ColorScheme.dark(
          primary: Color(0xFF75A7FF),
          surface: Color(0xFF121420),
        ),
        appBarTheme: const AppBarTheme(
          backgroundColor: Color(0xFF090B12),
          elevation: 0,
          centerTitle: true,
        ),
      ),
      home: const UltronHome(),
    );
  }
}

class UltronHome extends StatefulWidget {
  const UltronHome({super.key});

  @override
  State<UltronHome> createState() => _UltronHomeState();
}

class _UltronHomeState extends State<UltronHome> {
  static const platform = MethodChannel('com.gurparteek.ultron/control');

  final TextEditingController _controller = TextEditingController();
  final List<String> _conversation = [];
  bool _listening = false;
  late stt.SpeechToText _speech;
  late FlutterTts _tts;
  String _selectedLanguage = 'English';
  final Map<String, String> _languageCodes = {
    'English': 'en_US',
    'Hindi (हिन्दी)': 'hi_IN',
    'Punjabi (ਪੰਜਾਬੀ)': 'pa_IN',
    'French': 'fr_FR',
    'Spanish': 'es_ES',
    'German': 'de_DE',
  };

  @override
  void initState() {
    super.initState();
    _speech = stt.SpeechToText();
    _tts = FlutterTts();
    _tts.setLanguage(_languageCodes[_selectedLanguage] ?? 'en_US');
  }

  Future<void> _speak(String text) async {
    await _tts.speak(text);
  }

  Future<void> _toggleListening() async {
    if (!_listening) {
      bool available = await _speech.initialize(
        onStatus: (status) {
          if (status == 'done' || status == 'notDone') {
            setState(() => _listening = false);
          }
        },
        onError: (error) {
          setState(() => _listening = false);
          _add('Ultron', 'Voice recognition error: ${error.errorMsg}');
        },
      );
      if (!available) {
        _add('Ultron', 'Speech recognition is not available on this device.');
        return;
      }
      setState(() => _listening = true);
      await _speech.listen(
        localeId: _languageCodes[_selectedLanguage] ?? 'en_US',
        onResult: (result) {
          setState(() {
            _controller.text = result.recognizedWords;
          });
        },
      );
    } else {
      await _speech.stop();
      setState(() => _listening = false);
      _handleInput(_controller.text);
    }
  }

  void _handleInput(String raw) {
    String request = raw.trim();
    if (request.isEmpty) return;
    _add('You', request);
    String lower = request.toLowerCase();

    if (lower.startsWith('open ') || lower.startsWith('launch ')) {
      String appName = request.substring(request.indexOf(' ') + 1).trim();
      _confirm('Open $appName?', () => _launchApp(appName));
    } else if (lower.startsWith('search ') || lower.startsWith('find ')) {
      String query = request.substring(request.indexOf(' ') + 1).trim();
      _confirm('Search the web for “$query”?', () => _searchWeb(query));
    } else if (lower.contains('build') &&
        (lower.contains('website') || lower.contains('web site') || lower.contains('app'))) {
      String type = lower.contains('website') || lower.contains('web site') ? 'website' : 'app';
      _add('Ultron', _starterPlan(type, request));
    } else if (['home', 'back', 'recents', 'notifications'].contains(lower)) {
      _confirm('Perform $lower?', () => _deviceAction(lower));
    } else {
      _add('Ultron', _fallbackResponse(request));
    }
  }

  void _confirm(String message, VoidCallback approved) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Confirm action'),
        content: Text(message),
        actions: [
          TextButton(onPressed: () => Navigator.pop(ctx), child: const Text('Cancel')),
          TextButton(onPressed: () { Navigator.pop(ctx); approved(); }, child: const Text('Continue')),
        ],
      ),
    );
  }

  Future<void> _launchApp(String name) async {
    try {
      bool opened = await platform.invokeMethod('launchApp', {'name': name});
      _add('Ultron', opened ? 'Opening $name.' : 'I could not find “$name”. Is it installed?');
    } on PlatformException catch (e) {
      _add('Ultron', 'Could not open app: ${e.message}');
    }
  }

  Future<void> _searchWeb(String query) async {
    try {
      await platform.invokeMethod('searchWeb', {'query': query});
      _add('Ultron', 'Searching the web for $query.');
    } on PlatformException catch (e) {
      _add('Ultron', 'Search failed: ${e.message}');
    }
  }

  Future<void> _deviceAction(String action) async {
    try {
      bool performed = await platform.invokeMethod('deviceAction', {'action': action});
      _add('Ultron', performed ? 'Performed $action.' : 'Accessibility controls are not enabled. Turn on Ultron in Android Settings → Accessibility.');
    } on PlatformException catch (e) {
      _add('Ultron', 'Device action failed: ${e.message}');
    }
  }

  void _add(String who, String text) {
    setState(() {
      _conversation.add('$who: $text');
    });
    _speak(text);
  }

  String _starterPlan(String type, String idea) {
    if (type == 'app') {
      return 'App starter plan\n\nIdea: $idea\n\n1. Define the main user journey.\n2. Create screens: Home, Create, Preview, Settings.\n3. Add sign-in and a secure server endpoint for AI requests.\n4. Build and test an installable Android release.\n\nUltron generated a product outline. A backend is required to safely use AI APIs.';
    }
    return 'Website starter\n\nIdea: $idea\n\nSuggested sections:\n• Hero with a clear call to action\n• Services or features\n• Social proof\n• Contact / booking form\n\nStarter HTML:\n<!doctype html>\n<html><head><title>Your site</title></head><body>\n  <main><h1>Your business</h1><p>Welcome.</p><button>Contact us</button></main>\n</body></html>\n\nConnect a secure AI backend to turn this outline into tailored, multi-file code.';
  }

  String _fallbackResponse(String request) {
    return 'I understood: “$request”. Try “open WhatsApp”, “search Punjabi news”, or “build a website for a restaurant”.\n\nFor real AI chat and code generation, connect Ultron to your own secure backend. Never embed an API key in the APK.';
  }

  @override
  Widget dispose() {
    _controller.dispose();
    _speech.cancel();
    _tts.stop();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('ULTRON'),
        actions: [
          IconButton(
            icon: Icon(_listening ? Icons.mic : Icons.mic_off),
            onPressed: _toggleListening,
            tooltip: 'Speak to Ultron',
          ),
        ],
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: DropdownButtonFormField<String>(
              value: _selectedLanguage,
              items: _languageCodes.keys.map((name) => DropdownMenuItem(value: name, child: Text(name))).toList(),
              onChanged: (value) async {
                if (value != null) {
                  setState(() => _selectedLanguage = value);
                  await _tts.setLanguage(_languageCodes[value] ?? 'en_US');
                }
              },
              decoration: const InputDecoration(labelText: 'Language', border: OutlineInputBorder()),
            ),
          ),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _controller,
                    maxLines: null,
                    minLines: 1,
                    style: const TextStyle(color: Colors.white),
                    decoration: InputDecoration(
                      hintText: 'Ask Ultron: “open YouTube”, “search…”, “build a website…”',
                      hintStyle: const TextStyle(color: Colors.grey),
                      filled: true,
                      fillColor: const Color(0xFF121420),
                      border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                    ),
                    onSubmitted: _handleInput,
                  ),
                ),
                const SizedBox(width: 8),
                ElevatedButton.icon(
                  onPressed: _handleInput,
                  icon: const Icon(Icons.send),
                  label: const Text('Ask'),
                  style: ElevatedButton.styleFrom(
                    backgroundColor: const Color(0xFF75A7FF),
                    foregroundColor: Colors.black,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 8),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Row(
              children: [
                _shortcut('Home'),
                const SizedBox(width: 8),
                _shortcut('Back'),
                const SizedBox(width: 8),
                _shortcut('Recents'),
                const SizedBox(width: 8),
                _shortcut('Enable controls'),
              ],
            ),
          ),
          const SizedBox(height: 8),
          Expanded(
            child: ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: _conversation.length,
              itemBuilder: (ctx, i) {
                final line = _conversation[i];
                final isUltron = line.startsWith('Ultron:');
                return Align(
                  alignment: isUltron ? Alignment.centerLeft : Alignment.centerRight,
                  child: Container(
                    margin: const EdgeInsets.only(bottom: 8),
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: isUltron ? const Color(0xFF121420) : const Color(0xFF75A7FF),
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Text(
                      line,
                      style: TextStyle(color: isUltron ? Colors.white : Colors.black),
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }

  Widget _shortcut(String label) {
    final isAction = ['Home', 'Back', 'Recents', 'Enable controls'].contains(label);
    return Expanded(
      child: OutlinedButton(
        onPressed: () {
          if (label == 'Enable controls') {
            _launchApp('Settings'); // best-effort; user enables Accessibility manually
          } else {
            _confirm('Perform ${label.toLowerCase()}?', () => _deviceAction(label.toLowerCase()));
          }
        },
        style: OutlinedButton.styleFrom(
          side: const BorderSide(color: Color(0xFF75A7FF)),
          foregroundColor: Colors.white,
        ),
        child: Text(label, style: const TextStyle(fontSize: 11)),
      ),
    );
  }
}
