package com.felicien.connect;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.TrafficStats;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView state, down, up;
    private long lastRx = TrafficStats.getTotalRxBytes();
    private long lastTx = TrafficStats.getTotalTxBytes();
    private long lastAt = System.currentTimeMillis();

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            refresh();
            handler.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(Color.rgb(7, 16, 34));
        getWindow().setNavigationBarColor(Color.rgb(7, 16, 34));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(26), dp(42), dp(26), dp(24));
        root.setBackgroundColor(Color.rgb(7, 16, 34));

        TextView title = label("FELICIEN CONNECT", 27, Color.WHITE, true);
        root.addView(title);
        TextView sub = label("CONTRÔLE RÉSEAU", 13, Color.rgb(70, 196, 255), true);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = dp(8);
        subLp.bottomMargin = dp(32);
        root.addView(sub, subLp);

        state = label("Vérification du réseau…", 18, Color.WHITE, true);
        root.addView(state);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(22), dp(24), dp(22), dp(24));
        card.setBackgroundColor(Color.rgb(20, 36, 62));
        TextView heading = label("VITESSE EN TEMPS RÉEL", 14, Color.rgb(165, 194, 222), true);
        card.addView(heading);
        down = label("↓  Réception : --", 21, Color.WHITE, true);
        up = label("↑  Envoi : --", 21, Color.WHITE, true);
        LinearLayout.LayoutParams metricLp = new LinearLayout.LayoutParams(-1, -2);
        metricLp.topMargin = dp(22);
        card.addView(down, metricLp);
        LinearLayout.LayoutParams upLp = new LinearLayout.LayoutParams(-1, -2);
        upLp.topMargin = dp(14);
        card.addView(up, upLp);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.topMargin = dp(30);
        cardLp.bottomMargin = dp(26);
        root.addView(card, cardLp);

        Button settings = new Button(this);
        settings.setText("ACTIVER / DÉSACTIVER");
        settings.setTextSize(16);
        settings.setOnClickListener(v -> {
            try { startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS)); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        });
        root.addView(settings, new LinearLayout.LayoutParams(-1, dp(58)));

        TextView note = label(
            "Android demande de passer par les réglages système pour activer ou couper les données mobiles. Le bouton ouvre ces réglages.",
            13, Color.rgb(180, 197, 219), false);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-1, -2);
        noteLp.topMargin = dp(22);
        root.addView(note, noteLp);
        setContentView(root);
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private void refresh() {
        ConnectivityManager cm = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
        Network n = cm.getActiveNetwork();
        NetworkCapabilities c = n == null ? null : cm.getNetworkCapabilities(n);
        boolean connected = c != null && c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        String type = "Réseau";
        if (c != null && c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) type = "Wi-Fi";
        else if (c != null && c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) type = "Réseau mobile";
        state.setText(connected ? "● CONNECTÉ — " + type : "● NON CONNECTÉ");

        long now = System.currentTimeMillis();
        long rx = TrafficStats.getTotalRxBytes();
        long tx = TrafficStats.getTotalTxBytes();
        double secs = Math.max(0.001, (now - lastAt) / 1000.0);
        if (rx >= 0 && tx >= 0 && lastRx >= 0 && lastTx >= 0) {
            down.setText("↓  Réception : " + rate(Math.max(0, rx-lastRx) / secs));
            up.setText("↑  Envoi : " + rate(Math.max(0, tx-lastTx) / secs));
        } else {
            down.setText("↓  Réception : indisponible");
            up.setText("↑  Envoi : indisponible");
        }
        lastRx = rx; lastTx = tx; lastAt = now;
    }

    private String rate(double bps) {
        if (bps >= 1024 * 1024) return String.format(Locale.getDefault(), "%.2f Mo/s", bps/(1024*1024));
        return String.format(Locale.getDefault(), "%.0f Ko/s", bps/1024);
    }

    @Override protected void onResume() {
        super.onResume();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }
    @Override protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }
}
