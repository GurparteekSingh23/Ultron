package com.gurparteek.ultron;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends android.app.Activity {
    private static final int VOICE_REQUEST = 44;
    private EditText prompt;
    private TextView conversation;
    private Spinner language;
    private final String[] languageNames = {"English", "Hindi (हिन्दी)", "Punjabi (ਪੰਜਾਬੀ)", "French", "Spanish", "German"};
    private final Locale[] locales = {Locale.US, new Locale("hi", "IN"), new Locale("pa", "IN"), Locale.FRENCH, new Locale("es", "ES"), Locale.GERMAN};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (android.os.Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }
        setContentView(createScreen());
    }

    private View createScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(26), dp(20), dp(16));
        root.setBackgroundColor(Color.rgb(9, 11, 18));

        TextView title = label("ULTRON", 30, Color.rgb(117, 167, 255));
        root.addView(title);
        TextView subtitle = label("Your multilingual Android assistant • actions always need your approval", 14, Color.LTGRAY);
        root.addView(subtitle);

        language = new Spinner(this);
        language.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languageNames));
        root.addView(language, new LinearLayout.LayoutParams(-1, dp(48)));

        LinearLayout controls = new LinearLayout(this);
        prompt = new EditText(this);
        prompt.setTextColor(Color.WHITE);
        prompt.setHintTextColor(Color.GRAY);
        prompt.setHint("Ask Ultron: “open YouTube”, “search…”, “build a website…”");
        prompt.setSingleLine(false);
        controls.addView(prompt, new LinearLayout.LayoutParams(0, -2, 1));
        Button mic = button("🎙");
        mic.setContentDescription("Speak");
        mic.setOnClickListener(v -> startVoice());
        controls.addView(mic);
        root.addView(controls);

        Button send = button("Ask Ultron");
        send.setOnClickListener(v -> handle(prompt.getText().toString()));
        root.addView(send, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout shortcuts = new LinearLayout(this);
        for (String name : Arrays.asList("Home", "Back", "Recents", "Enable controls")) {
            Button b = button(name);
            b.setTextSize(11);
            b.setOnClickListener(v -> shortcut(((Button) v).getText().toString()));
            shortcuts.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(shortcuts);

        ScrollView scroll = new ScrollView(this);
        conversation = label("Ultron is ready. I can open installed apps, search the web, and create a website starter from your idea.", 16, Color.WHITE);
        conversation.setPadding(0, dp(16), 0, 0);
        scroll.addView(conversation);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        return root;
    }

    private void startVoice() {
        Intent voice = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE, locales[language.getSelectedItemPosition()].toLanguageTag());
        voice.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        voice.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Ultron");
        try { startActivityForResult(voice, VOICE_REQUEST); }
        catch (Exception e) { say("Voice recognition is unavailable. Install or enable Google speech services, then try again."); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQUEST && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) { prompt.setText(results.get(0)); handle(results.get(0)); }
        }
    }

    private void handle(String raw) {
        String request = raw == null ? "" : raw.trim();
        if (request.isEmpty()) return;
        String lower = request.toLowerCase(Locale.ROOT);
        if (lower.startsWith("open ") || lower.startsWith("launch ")) {
            String app = request.substring(request.indexOf(' ') + 1).trim();
            confirm("Open " + app + "?", () -> openApp(app));
        } else if (lower.startsWith("search ") || lower.startsWith("find ")) {
            String query = request.substring(request.indexOf(' ') + 1).trim();
            confirm("Search the web for “" + query + "”?", () -> search(query));
        } else if (lower.contains("build") && (lower.contains("website") || lower.contains("web site") || lower.contains("app"))) {
            String type = lower.contains("website") || lower.contains("web site") ? "website" : "app";
            say(StarterTemplates.create(type, request));
        } else if (lower.equals("home") || lower.equals("back") || lower.equals("recents") || lower.equals("notifications")) {
            confirm("Perform " + lower + "?", () -> performDeviceAction(lower));
        } else {
            say("I understood: “" + request + "”. Try “open WhatsApp”, “search Punjabi news”, or “build a website for a restaurant”."
                    + "\n\nTo add real AI chat and code generation, connect Ultron to your own secure backend. Never embed an API key in the APK.");
        }
    }

    private void openApp(String name) {
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(query, 0);
        String requested = name.toLowerCase(Locale.ROOT).replace(" ", "");
        for (ResolveInfo item : apps) {
            String title = item.loadLabel(pm).toString().toLowerCase(Locale.ROOT).replace(" ", "");
            if (title.equals(requested) || title.contains(requested)) {
                Intent launch = pm.getLaunchIntentForPackage(item.activityInfo.packageName);
                if (launch != null) { startActivity(launch); say("Opening " + item.loadLabel(pm) + "."); return; }
            }
        }
        say("I could not find “" + name + "”. Check that it is installed, or try its full app name.");
    }

    private void search(String query) {
        Intent browser = new Intent(Intent.ACTION_WEB_SEARCH);
        browser.putExtra(android.app.SearchManager.QUERY, query);
        try { startActivity(browser); } catch (Exception e) { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(query)))); }
    }

    private void shortcut(String item) {
        if (item.equals("Enable controls")) { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); return; }
        handle(item.toLowerCase(Locale.ROOT));
    }

    private void performDeviceAction(String action) {
        if (UltronAccessibilityService.performConfirmed(action)) say("Performed " + action + ".");
        else say("Controls are not enabled. In Android Settings, enable Ultron under Accessibility, then return here.");
    }

    private void confirm(String message, Runnable approved) {
        new AlertDialog.Builder(this).setMessage(message).setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (d, w) -> approved.run()).show();
    }

    private void say(String text) { conversation.setText(text); }
    private Button button(String text) { Button b = new Button(this); b.setText(text); b.setAllCaps(false); return b; }
    private TextView label(String text, int size, int color) { TextView t = new TextView(this); t.setText(text); t.setTextSize(size); t.setTextColor(color); return t; }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density); }
}
