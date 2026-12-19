package com.tayfun.haber;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TayfunWidget extends AppWidgetProvider {

    public static final String ACTION_REFRESH = "com.tayfun.haber.ACTION_WIDGET_REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, TayfunWidget.class));
            onUpdate(context, manager, ids);
        }
    }

    private static void updateWidget(final Context context, final AppWidgetManager manager, final int widgetId) {
        final RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.tayfun_widget);

        // Open main app on root click
        Intent openIntent = new Intent(context, MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPending = PendingIntent.getActivity(
                context, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_root, openPending);

        // Refresh widget on refresh icon click
        Intent refreshIntent = new Intent(context, TayfunWidget.class);
        refreshIntent.setAction(ACTION_REFRESH);
        PendingIntent refreshPending = PendingIntent.getBroadcast(
                context, 1, refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_refresh, refreshPending);

        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", new Locale("tr", "TR"));
        views.setTextViewText(R.id.widget_time, timeFmt.format(new Date()));
        manager.updateAppWidget(widgetId, views);

        // Background fetch for live FX (Frankfurter) & Weather (Open-Meteo Tarsus)
        new Thread(() -> {
            DecimalFormatSymbols sym = new DecimalFormatSymbols(new Locale("tr", "TR"));
            sym.setDecimalSeparator(',');
            sym.setGroupingSeparator('.');
            DecimalFormat df = new DecimalFormat("#,##0.00", sym);

            try {
                String fxJson = httpGet("https://api.frankfurter.app/latest?from=USD&to=TRY,EUR");
                if (fxJson != null) {
                    JSONObject obj = new JSONObject(fxJson);
                    JSONObject rates = obj.getJSONObject("rates");
                    double usdTry = rates.getDouble("TRY");
                    double eurRate = rates.getDouble("EUR");
                    double eurTry = usdTry / eurRate;
                    views.setTextViewText(R.id.widget_usd, df.format(usdTry) + " ₺");
                    views.setTextViewText(R.id.widget_eur, df.format(eurTry) + " ₺");
                }
            } catch (Exception ignored) {
            }

            try {
                String wxJson = httpGet("https://api.open-meteo.com/v1/forecast?latitude=36.917&longitude=34.892&current=temperature_2m,weather_code&timezone=Europe%2FIstanbul");
                if (wxJson != null) {
                    JSONObject obj = new JSONObject(wxJson);
                    JSONObject cur = obj.getJSONObject("current");
                    int temp = (int) Math.round(cur.getDouble("temperature_2m"));
                    int code = cur.getInt("weather_code");
                    views.setTextViewText(R.id.widget_weather, "Tarsus " + temp + "°C • " + wmoText(code));
                }
            } catch (Exception ignored) {
            }

            views.setTextViewText(R.id.widget_time, timeFmt.format(new Date()));
            manager.updateAppWidget(widgetId, views);
        }).start();
    }

    private static String httpGet(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(6000);
            int code = conn.getResponseCode();
            if (code != 200) return null;
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String wmoText(int code) {
        if (code == 0) return "Açık";
        if (code == 1 || code == 2) return "Az Bulutlu";
        if (code == 3) return "Bulutlu";
        if (code == 45 || code == 48) return "Sisli";
        if (code >= 51 && code <= 67) return "Yağışlı";
        if (code >= 71 && code <= 77) return "Karlı";
        if (code >= 80 && code <= 82) return "Sağanak";
        if (code >= 95) return "Fırtına";
        return "Parçalı Bulutlu";
    }
}
