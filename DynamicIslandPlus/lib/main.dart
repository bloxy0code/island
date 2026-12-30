import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const DynamicIslandApp());
}

class NativeIsland {
  static const _channel = MethodChannel('com.dynamicisland.plus/island');

  static Future<bool> overlayPermission() async =>
      await _channel.invokeMethod<bool>('hasOverlayPermission') ?? false;

  static Future<void> requestOverlayPermission() =>
      _channel.invokeMethod<void>('requestOverlayPermission');

  static Future<bool> notificationPermission() async =>
      await _channel.invokeMethod<bool>('hasNotificationAccess') ?? false;

  static Future<void> requestNotificationPermission() =>
      _channel.invokeMethod<void>('requestNotificationAccess');

  static Future<void> start() => _channel.invokeMethod<void>('startOverlay');
  static Future<void> stop() => _channel.invokeMethod<void>('stopOverlay');
}

class DynamicIslandApp extends StatelessWidget {
  const DynamicIslandApp({super.key});

  @override
  Widget build(BuildContext context) => MaterialApp(
        debugShowCheckedModeBanner: false,
        title: 'Dynamic Island+',
        theme: ThemeData(
          brightness: Brightness.dark,
          scaffoldBackgroundColor: const Color(0xFF08090D),
          colorScheme: const ColorScheme.dark(
            primary: Color(0xFF9B8CFF),
            secondary: Color(0xFF65DDF5),
            surface: Color(0xFF14151C),
          ),
          useMaterial3: true,
        ),
        home: const HomePage(),
      );
}

class HomePage extends StatefulWidget {
  const HomePage({super.key});
  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  bool overlay = false;
  bool overlayGranted = false;
  bool notificationsGranted = false;
  String status = 'Setup required';

  @override
  void initState() {
    super.initState();
    _refresh();
  }

  Future<void> _refresh() async {
    final o = await NativeIsland.overlayPermission();
    final n = await NativeIsland.notificationPermission();
    if (!mounted) return;
    setState(() {
      overlayGranted = o;
      notificationsGranted = n;
      status = o && n ? 'Ready to use' : 'Grant permissions to enable features';
      if (!o) overlay = false;
    });
  }

  Future<void> _toggleOverlay() async {
    await _refresh();
    if (!overlayGranted) {
      await NativeIsland.requestOverlayPermission();
      return;
    }
    if (!notificationsGranted) {
      await NativeIsland.requestNotificationPermission();
      return;
    }
    if (overlay) {
      await NativeIsland.stop();
    } else {
      await NativeIsland.start();
    }
    if (!mounted) return;
    setState(() => overlay = !overlay);
  }

  Widget _permissionTile(String title, String subtitle, bool granted, VoidCallback onTap) {
    return Card(
      color: const Color(0xFF14151C),
      child: ListTile(
        leading: Icon(granted ? Icons.check_circle : Icons.lock_outline,
            color: granted ? const Color(0xFF55E6A5) : const Color(0xFF9B8CFF)),
        title: Text(title, style: const TextStyle(fontWeight: FontWeight.w600)),
        subtitle: Text(subtitle),
        trailing: TextButton(onPressed: onTap, child: Text(granted ? 'Granted' : 'Allow')),
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.fromLTRB(20, 24, 20, 28),
          children: [
            const Text('DYNAMIC ISLAND+', style: TextStyle(fontSize: 21, fontWeight: FontWeight.w800, letterSpacing: 1.4)),
            const SizedBox(height: 5),
            Text(status, style: TextStyle(color: Colors.white.withValues(alpha: .55))),
            const SizedBox(height: 30),
            Center(
              child: Container(
                width: 190,
                height: 58,
                decoration: BoxDecoration(
                  color: Colors.black,
                  borderRadius: BorderRadius.circular(40),
                  border: Border.all(color: const Color(0xFF9B8CFF).withValues(alpha: .35)),
                  boxShadow: [BoxShadow(color: const Color(0xFF9B8CFF).withValues(alpha: .13), blurRadius: 28)],
                ),
                child: const Row(
                  mainAxisAlignment: MainAxisAlignment.spaceAround,
                  children: [
                    Icon(Icons.graphic_eq, color: Color(0xFF9B8CFF)),
                    Icon(Icons.music_note, color: Colors.white),
                    Icon(Icons.circle, color: Color(0xFF55E6A5), size: 7),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 28),
            FilledButton.icon(
              onPressed: _toggleOverlay,
              icon: Icon(overlay ? Icons.stop_circle_outlined : Icons.play_circle_outline),
              label: Text(overlay ? 'Stop Dynamic Island' : 'Enable Dynamic Island'),
              style: FilledButton.styleFrom(minimumSize: const Size.fromHeight(54)),
            ),
            const SizedBox(height: 25),
            const Text('REQUIRED PERMISSIONS', style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold, letterSpacing: 1.5, color: Color(0xFF9B8CFF))),
            const SizedBox(height: 8),
            _permissionTile('Display over other apps', 'Allows the pill to appear above other apps.', overlayGranted, () async {
              await NativeIsland.requestOverlayPermission();
            }),
            _permissionTile('Notification access', 'Reads notification and media-session metadata to show relevant activity.', notificationsGranted, () async {
              await NativeIsland.requestNotificationPermission();
            }),
            const SizedBox(height: 20),
            const Text('FEATURES', style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold, letterSpacing: 1.5, color: Color(0xFF9B8CFF))),
            const SizedBox(height: 10),
            const _Feature(icon: Icons.music_note, title: 'Media activity', detail: 'Shows the active media session and playback controls when supported.'),
            const _Feature(icon: Icons.notifications_active_outlined, title: 'Notification preview', detail: 'Displays a short preview for newly posted notifications.'),
            const _Feature(icon: Icons.battery_charging_full, title: 'Battery status', detail: 'Shows current battery percentage and charging state.'),
            const SizedBox(height: 16),
            Text('Note: Android and phone-maker background restrictions can affect overlay availability. Notification text is processed locally by this app.', style: TextStyle(color: Colors.white.withValues(alpha: .42), fontSize: 12)),
          ],
        ),
      ),
    );
  }
}

class _Feature extends StatelessWidget {
  final IconData icon;
  final String title;
  final String detail;
  const _Feature({required this.icon, required this.title, required this.detail});
  @override
  Widget build(BuildContext context) => ListTile(
        contentPadding: EdgeInsets.zero,
        leading: Icon(icon, color: const Color(0xFF65DDF5)),
        title: Text(title),
        subtitle: Text(detail),
      );
}
