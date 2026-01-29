import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: const ExamScreen(),
    );
  }
}

class ExamScreen extends StatefulWidget {
  const ExamScreen({super.key});

  @override
  State<ExamScreen> createState() => _ExamScreenState();
}

class _ExamScreenState extends State<ExamScreen> {
  static const MethodChannel examChannel = MethodChannel("exam");
  bool isExamRunning = false;

  @override
  void initState() {
    super.initState();
    examChannel.setMethodCallHandler(_handleMethodCall);
    _syncExamState();
  }

  Future<void> _syncExamState() async {
    try {
      final bool? isRunning = await examChannel.invokeMethod('getExamState');
      if (isRunning != null && mounted) {
        setState(() {
          isExamRunning = isRunning;
        });
      }
    } catch (e) {
      // Ignore errors
    }
  }

  Future<void> _handleMethodCall(MethodCall call) async {
    switch (call.method) {
      case 'syncState':
        await _syncExamState();
        break;
    }
  }

  Future<void> _startExam() async {
    await examChannel.invokeMethod("startExam");
    await _syncExamState();
  }

  Future<void> _stopExam() async {
    await examChannel.invokeMethod("stopExam");
    await _syncExamState();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 12),
              decoration: BoxDecoration(
                color: isExamRunning ? Colors.green : Colors.grey,
                borderRadius: BorderRadius.circular(8),
              ),
              child: Text(
                isExamRunning ? "Exam Running" : "Exam Not Running",
                style: const TextStyle(
                  color: Colors.white,
                  fontSize: 18,
                  fontWeight: FontWeight.bold,
                ),
              ),
            ),
            const SizedBox(height: 32),
            ElevatedButton(
              onPressed: isExamRunning ? null : _startExam,
              child: const Text("Start Exam"),
            ),
            const SizedBox(height: 16),
            ElevatedButton(
              onPressed: isExamRunning ? _stopExam : null,
              style: ElevatedButton.styleFrom(
                backgroundColor: Colors.red,
                foregroundColor: Colors.white,
              ),
              child: const Text("Stop Exam"),
            ),
          ],
        ),
      ),
    );
  }
}
