import 'dart:math';

import 'package:flutter/material.dart';

void main() {
  runApp(const MainApp());
}

class MainApp extends StatelessWidget {
  const MainApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(home: const PlatformViewPage());
  }
}

class PlatformViewPage extends StatefulWidget {
  const PlatformViewPage({super.key});

  @override
  State<PlatformViewPage> createState() => _PlatformViewPageState();
}

class _PlatformViewPageState extends State<PlatformViewPage> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      if (mounted) {
        Navigator.pushReplacement(
          context,
          MaterialPageRoute(builder: (_) => ReturnPage()),
        );
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('TextureView Crash Repro')),
      body: Center(
        child: SizedBox(
          width: Random().nextInt(200) + 100.0,
          height: 300,
          child: AndroidView(
            viewType: 'com.example.texture_view_crash_reproduce/example_view',
          ),
        ),
      ),
    );
  }
}

class ReturnPage extends StatefulWidget {
  const ReturnPage({super.key});

  @override
  State<ReturnPage> createState() => _ReturnPageState();
}

class _ReturnPageState extends State<ReturnPage> {
  static int _attempts = 0;

  @override
  void initState() {
    super.initState();
    _attempts++;
    Future.delayed(const Duration(milliseconds: 200), () {
      if (mounted) {
        Navigator.pushReplacement(
          context,
          MaterialPageRoute(builder: (_) => PlatformViewPage()),
        );
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(child: Text('Attempt #$_attempts - waiting...')),
    );
  }
}
