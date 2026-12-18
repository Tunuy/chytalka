package com.tunuy.chytalka;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/** Home-screen streak widget. Data comes from the web app via @capacitor/preferences (key "widget"). */
public class ChytalkaWidget extends AppWidgetProvider {

    private static final String[] DONE = {
        "%s поспіль із книгою, так тримати!",
        "%s без перерви. Вогник горить!",
        "Сторінка за сторінкою, %s поспіль",
        "%s читання. Книжки тобі вдячні",
        "%s поспіль. Ти в ритмі!"
    };
    private static final String[] WAIT = {
        "Вогник чекає на тебе",
        "Кілька сторінок, і стрік живе",
        "Книжка скучила за тобою",
        "Не дай вогнику згаснути"
    };

    static String days(int n) {
        int a = Math.abs(n) % 100, b = a % 10;
        String w = (a > 10 && a < 20) ? "днів" : b == 1 ? "день" : (b >= 2 && b <= 4) ? "дні" : "днів";
        return w;
    }

    static String dayKey(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    public static void refreshAll(Context ctx) {
        AppWidgetManager m = AppWidgetManager.getInstance(ctx);
        int[] ids = m.getAppWidgetIds(new ComponentName(ctx, ChytalkaWidget.class));
        for (int id : ids) m.updateAppWidget(id, build(ctx));
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(ctx));
    }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_streak);
        int streak = 0, todayMin = 0, goalMin = 20, pct = -1;
        boolean readToday = false;
        String book = "";
        String today = dayKey(Calendar.getInstance());
        try {
            SharedPreferences p = ctx.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
            JSONObject o = new JSONObject(p.getString("widget", "{}"));
            String day = o.optString("day", "");
            streak = o.optInt("streak", 0);
            goalMin = Math.max(1, o.optInt("goalMin", 20));
            book = o.optString("book", "");
            pct = o.optInt("pct", -1);
            if (today.equals(day)) {
                readToday = o.optBoolean("readToday", false);
                todayMin = o.optInt("todayMin", 0);
            } else {
                Calendar y = Calendar.getInstance();
                y.add(Calendar.DATE, -1);
                boolean fresh = dayKey(y).equals(day);
                if (!fresh && !o.optBoolean("readToday", false) && o.optInt("freezesLeft", 0) <= 0) streak = 0;
            }
        } catch (Exception ignored) { }

        int seed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        v.setTextViewText(R.id.wNum, String.valueOf(streak));
        v.setTextViewText(R.id.wDays, days(streak));
        String phrase;
        if (readToday) {
            v.setInt(R.id.wRoot, "setBackgroundResource", R.drawable.widget_bg_on);
            v.setTextViewText(R.id.wFlame, "🔥");
            phrase = String.format(DONE[seed % DONE.length], streak + " " + days(streak));
        } else {
            v.setInt(R.id.wRoot, "setBackgroundResource", R.drawable.widget_bg_off);
            v.setTextViewText(R.id.wFlame, streak > 0 ? "🕯️" : "📖");
            if (streak == 0) phrase = "Почни новий стрік сьогодні";
            else if (hour >= 20) phrase = "Вечір, саме час для книги 🌙";
            else phrase = WAIT[seed % WAIT.length];
        }
        v.setTextViewText(R.id.wPhrase, phrase);
        v.setTextViewText(R.id.wToday, "Сьогодні " + todayMin + " з " + goalMin + " хв");
        v.setProgressBar(R.id.wGoal, 100, Math.min(100, todayMin * 100 / goalMin), false);
        if (book.isEmpty()) {
            v.setViewVisibility(R.id.wBook, View.GONE);
        } else {
            v.setViewVisibility(R.id.wBook, View.VISIBLE);
            v.setTextViewText(R.id.wBook, "📚 " + book + (pct >= 0 ? " · " + pct + "%" : ""));
        }
        Intent i = new Intent(ctx, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.wRoot, pi);
        return v;
    }
}
