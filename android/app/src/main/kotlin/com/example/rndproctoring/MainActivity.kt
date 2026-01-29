package com.example.rndproctoring

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import io.flutter.embedding.android.FlutterActivity
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {

    private var examStarted = false
    private var methodChannel: MethodChannel? = null

    override fun configureFlutterEngine(flutterEngine: io.flutter.embedding.engine.FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        methodChannel = MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "exam")
        methodChannel?.setMethodCallHandler { call, result ->
            when(call.method) {
                "startExam" -> {
                    ensureOverlayPermission()
                    examStarted = true
                    result.success(null)
                }
                "stopExam" -> {
                    examStarted = false
                    // Stop overlay service if running
                    val intent = Intent(this, OverlayService::class.java)
                    stopService(intent)
                    result.success(null)
                }
                "getExamState" -> {
                    result.success(examStarted)
                }
                else -> {
                    result.notImplemented()
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()

        if (examStarted) {
            val intent = Intent(this, OverlayService::class.java)
            startService(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Exam will continue running even after returning from overlay
        // Only stops when user clicks Stop Exam button
    }

    override fun onResume() {
        super.onResume()
        // Notify Flutter to sync exam state when app resumes
        handler.postDelayed({
            methodChannel?.invokeMethod("syncState", null)
        }, 100)
    }

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    private fun ensureOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }
    }
}
