package com.gurparteek.ultron

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

class UltronPlugin : FlutterPlugin, MethodChannel.MethodCallHandler {

    private lateinit var channel: MethodChannel
    private var accessibilityService: UltronAccessibilityService? = null

    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.Binding) {
        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "com.gurparteek.ultron/control")
        channel.setMethodCallHandler(this)
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "launchApp" -> {
                val name = call.argument<String>("name") ?: ""
                result.success(launchApp(name))
            }
            "searchWeb" -> {
                val query = call.argument<String>("query") ?: ""
                searchWeb(query)
                result.success(true)
            }
            "deviceAction" -> {
                val action = call.argument<String>("action") ?: ""
                result.success(performDeviceAction(action))
            }
            else -> result.notImplemented()
        }
    }

    private fun launchApp(name: String): Boolean {
        val pm = activity.packageManager
        val requested = name.lowercase().replace(" ", "")
        val query = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(query, 0)
        for (item in apps) {
            val title = item.loadLabel(pm).toString().lowercase().replace(" ", "")
            if (title == requested || title.contains(requested)) {
                val launch = pm.getLaunchIntentForPackage(item.activityInfo.packageName)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(launch)
                    return true
                }
            }
        }
        return false
    }

    private fun searchWeb(query: String) {
        val browser = Intent(Intent.ACTION_WEB_SEARCH).putExtra(android.app.SearchManager.QUERY, query)
        try {
            activity.startActivity(browser)
        } catch (_: Exception) {
            activity.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com/search?q=" + java.net.URLEncoder.encode(query, "UTF-8"))))
        }
    }

    private fun performDeviceAction(action: String): Boolean {
        return UltronAccessibilityService.performConfirmed(action)
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.Binding) {
        channel.setMethodCallHandler(null)
    }

    companion object {
        @JvmStatic
        fun registerWith(registrar: io.flutter.plugin.common.PluginRegistry.Registrar) {
            val channel = MethodChannel(registrar.messenger(), "com.gurparteek.ultron/control")
            channel.setMethodCallHandler(UltronPluginInstance())
        }
    }
}

private class UltronPluginInstance : io.flutter.plugin.common.MethodChannel.MethodCallHandler {
    override fun onMethodCall(call: io.flutter.plugin.common.MethodCall, result: io.flutter.plugin.common.MethodChannel.Result) {
        when (call.method) {
            "launchApp" -> {
                // Fallback for v1 embedding; not used in v2.
                result.notImplemented()
            }
            else -> result.notImplemented()
        }
    }
}

/**
 * Narrow Accessibility Service: only global navigation actions after user enables it.
 */
class UltronAccessibilityService : AccessibilityService() {
    companion object {
        @JvmStatic
        fun performConfirmed(action: String): Boolean {
            val instance = sInstance ?: return false
            val globalAction = when (action) {
                "home" -> AccessibilityService.GLOBAL_ACTION_HOME
                "back" -> AccessibilityService.GLOBAL_ACTION_BACK
                "recents" -> AccessibilityService.GLOBAL_ACTION_RECENTS
                "notifications" -> AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS
                else -> return false
            }
            return instance.performGlobalAction(globalAction)
        }
    }

    private var sInstance: UltronAccessibilityService? = null

    override fun onServiceConnected() {
        sInstance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        // No screen content is collected.
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        sInstance = null
        super.onDestroy()
    }
}
