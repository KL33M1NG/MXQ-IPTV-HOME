package ar.mxq.iptvhome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.FileReader;

public final class HomeActivity extends Activity {
    private static final String OTT = "studio.scillarium.ottnavigator";
    private static boolean attemptedThisProcess = false;
    private SharedPreferences prefs;
    private TextView status;
    private Button auto;
    private boolean pending;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("home", MODE_PRIVATE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(20), dp(16), dp(20), dp(16));
        root.setBackgroundColor(Color.rgb(8,10,13));
        TextView brand = text("MXQ IPTV", 38, 0xfff5f5f5);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        brand.setLetterSpacing(.12f);
        root.addView(brand);
        TextView edition = text("DECODIFICADOR EDITION", 13, 0xffa5adb9);
        edition.setLetterSpacing(.18f);
        root.addView(edition);
        status = text("Televisión en vivo", 16, 0xffc4cbd5);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1,-2);
        statusLp.setMargins(0,dp(12),0,dp(16));
        root.addView(status,statusLp);
        Button tv = button("Ver televisión", () -> openOtt());
        add(root,tv);
        Button settings = button("Configuración de Android", () -> openSettings(Settings.ACTION_SETTINGS));
        add(root,settings);
        auto = button(autoLabel(), () -> {
            prefs.edit().putBoolean("auto", !prefs.getBoolean("auto",true)).apply();
            auto.setText(autoLabel());
            status.setText("Preferencia guardada");
        });
        add(root,auto);
        Button home = button("Cambiar pantalla de inicio", () -> openSettings(Settings.ACTION_HOME_SETTINGS));
        add(root,home);
        TextView footer = text("MXQ IPTV HOME  ·  V1.0", 11, 0xff777f8c);
        LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(-1,-2);
        footerLp.setMargins(0,dp(12),0,0);
        root.addView(footer,footerLp);
        setContentView(root);
        tv.requestFocus();
        // Explicit app launches from ADB or the stock launcher show the menu.
        // Only the HOME intent may trigger automatic playback.
        maybeAuto(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        maybeAuto(intent);
    }

    private void maybeAuto(Intent intent) {
        if (intent == null || !intent.hasCategory(Intent.CATEGORY_HOME) || pending
            || !prefs.getBoolean("auto",true) || attemptedThisProcess) return;
        final String boot = bootIdentity();
        if (boot != null && boot.equals(prefs.getString("last_boot", ""))) return;
        attemptedThisProcess = true;
        pending = true;
        status.setText("Iniciando televisión en vivo...");
        // No artificial delay, no service, no polling.
        status.post(() -> {
            pending = false;
            if (isFinishing() || isDestroyed()) return;
            if (openOtt() && boot != null) prefs.edit().putString("last_boot",boot).apply();
        });
    }

    private String bootIdentity() {
        // Android 7.1 includes boot_count, but vendor firmware may omit it.
        // Prefer the kernel boot UUID if this firmware allows reading it.
        try (BufferedReader r = new BufferedReader(new FileReader("/proc/sys/kernel/random/boot_id"))) {
            String id = r.readLine();
            if (id != null && !id.trim().isEmpty()) return "id:" + id.trim();
        } catch (Exception ignored) { }
        try {
            int count = Settings.Global.getInt(getContentResolver(), "boot_count", -1);
            if (count > 0) return "count:" + count;
        } catch (Exception ignored) { }
        // If neither source is exposed, auto-launch is limited to once per process.
        return null;
    }

    private boolean openOtt() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(OTT);
            if (launch == null) {
                launch = new Intent(Intent.ACTION_MAIN);
                launch.setClassName(OTT, OTT + ".MainActivity");
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            startActivity(launch);
            overridePendingTransition(0,0);
            status.setText("Televisión en vivo");
            return true;
        } catch (RuntimeException e) {
            status.setText("No se pudo abrir OTT Navigator. Revisá su instalación.");
            return false;
        }
    }

    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch (ActivityNotFoundException e) {
            if (!Settings.ACTION_SETTINGS.equals(action)) openSettings(Settings.ACTION_SETTINGS);
            else status.setText("Configuración no disponible en este firmware");
        } catch (SecurityException e) { status.setText("Configuración restringida por el firmware"); }
    }

    private String autoLabel() { return "Inicio automático: " + (prefs.getBoolean("auto",true) ? "SÍ" : "NO"); }
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private TextView text(String s, int sp, int color) {
        TextView v = new TextView(this); v.setText(s); v.setTextSize(sp); v.setTextColor(color); v.setGravity(Gravity.CENTER); return v;
    }
    private GradientDrawable shape(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(fill); d.setCornerRadius(dp(8)); d.setStroke(dp(2),stroke); return d;
    }
    private Button button(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false); b.setTextSize(16); b.setTextColor(Color.WHITE);
        b.setFocusable(true); b.setFocusableInTouchMode(true); b.setMinHeight(0); b.setMinimumHeight(0);
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed},shape(0xff254975,0xffffffff));
        bg.addState(new int[]{android.R.attr.state_focused},shape(0xff183858,0xff93c5fd));
        bg.addState(new int[]{},shape(0xff171c23,0xff303946));
        b.setBackground(bg); b.setOnClickListener(v -> action.run()); return b;
    }
    private void add(LinearLayout root, Button b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(300),dp(44));
        lp.setMargins(0,0,0,dp(7)); root.addView(b,lp);
    }
}
