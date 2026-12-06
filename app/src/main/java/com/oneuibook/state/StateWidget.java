package com.oneuibook.state;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.List;

/** Style-aware home-screen widgets (4x2 Full, 4x1 Mini, 2x2 Compact) for State. */
public class StateWidget extends AppWidgetProvider {
    static final String ACTION_WIDGET_REFRESH = "com.oneuibook.state.ACTION_WIDGET_REFRESH";

    public static final class Mini extends StateWidget {
        @Override int mode() { return 1; }
    }

    public static final class Compact extends StateWidget {
        @Override int mode() { return 2; }
    }

    int mode() { return 0; }

    @Override public void onUpdate(Context c, AppWidgetManager mgr, int[] appWidgetIds) {
        AppCatalog.init(c);
        for (int id : appWidgetIds) {
            mgr.updateAppWidget(id, build(c, mode()));
        }
    }

    @Override public void onReceive(Context c, Intent intent) {
        super.onReceive(c, intent);
        if (intent != null && ACTION_WIDGET_REFRESH.equals(intent.getAction())) {
            AppCatalog.init(c);
            AppCatalog.checkAllUpdates(c);
            updateAll(c);
        }
    }

    static void updateAll(Context c) {
        if (c == null) return;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(c);
            if (mgr == null) return;
            updateProvider(c, mgr, StateWidget.class, 0);
            updateProvider(c, mgr, Mini.class, 1);
            updateProvider(c, mgr, Compact.class, 2);
        } catch (Throwable ignored) {}
    }

    private static void updateProvider(Context c, AppWidgetManager mgr, Class<?> cls, int mode) {
        int[] ids = mgr.getAppWidgetIds(new ComponentName(c, cls));
        if (ids == null || ids.length == 0) return;
        RemoteViews rv = build(c, mode);
        for (int id : ids) mgr.updateAppWidget(id, rv);
    }

    static RemoteViews build(Context c) { return build(c, 0); }

    static RemoteViews build(Context c, int mode) {
        AppCatalog.init(c);
        int layout = mode == 1 ? R.layout.widget_state_mini
                : (mode == 2 ? R.layout.widget_state_compact : R.layout.widget_state);
        RemoteViews rv = new RemoteViews(c.getPackageName(), layout);
        applyStyle(c, rv, mode);

        int installed = AppCatalog.installedCount();
        int total = AppCatalog.APPS.size();
        List<AppCatalog.ModuleApp> updates = AppCatalog.pendingUpdates();
        String summary = mode == 0
                ? c.getString(R.string.widget_installed_short, installed, total)
                : ("스테이트 · " + c.getString(R.string.widget_installed_short, installed, total));
        rv.setTextViewText(R.id.sw_summary, summary);
        rv.setTextViewText(R.id.sw_status, updates.isEmpty()
                ? c.getString(R.string.widget_all_latest)
                : c.getString(R.string.status_updates_avail, updates.size()));

        if (mode == 2) {
            if (!updates.isEmpty()) {
                rv.setTextViewText(R.id.sw_r1_name, updates.get(0).name + " → v" + updates.get(0).latestVersion);
            } else {
                rv.setTextViewText(R.id.sw_r1_name, "등록된 모듈 " + total + "개");
            }
        } else if (mode == 0) {
            List<AppCatalog.ModuleApp> rows = new ArrayList<>(updates);
            if (rows.size() < 2) {
                for (AppCatalog.ModuleApp a : AppCatalog.APPS) {
                    if (a.installed && !rows.contains(a)) {
                        rows.add(a);
                        if (rows.size() >= 2) break;
                    }
                }
            }
            if (rows.isEmpty() && !AppCatalog.APPS.isEmpty()) rows.add(AppCatalog.APPS.get(0));

            if (rows.isEmpty()) {
                rv.setViewVisibility(R.id.sw_row1, View.VISIBLE);
                rv.setTextViewText(R.id.sw_r1_name, c.getString(R.string.widget_empty));
                rv.setViewVisibility(R.id.sw_r1_ver, View.GONE);
                rv.setViewVisibility(R.id.sw_row2, View.GONE);
            } else {
                bindRow(rv, R.id.sw_row1, R.id.sw_r1_name, R.id.sw_r1_ver, rows.get(0));
                if (rows.size() >= 2) {
                    bindRow(rv, R.id.sw_row2, R.id.sw_r2_name, R.id.sw_r2_ver, rows.get(1));
                } else {
                    rv.setViewVisibility(R.id.sw_row2, View.GONE);
                }
            }
        }

        Intent openIntent = new Intent(c, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, 101 + mode, openIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        rv.setOnClickPendingIntent(R.id.sw_root, openPi);

        Intent refIntent = new Intent(c, StateWidget.class).setAction(ACTION_WIDGET_REFRESH);
        PendingIntent refPi = PendingIntent.getBroadcast(c, 120 + mode, refIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        rv.setOnClickPendingIntent(R.id.sw_refresh, refPi);

        return rv;
    }

    private static void applyStyle(Context c, RemoteViews rv, int mode) {
        SharedPreferences p = AppCatalog.prefs(c);
        String style = p.getString("ui_style", "a");
        boolean isE = "google".equals(style);
        boolean isG = "g".equals(style);
        String theme = p.getString("theme", "system");
        boolean dark;
        if ("dark".equals(theme)) dark = true;
        else if ("light".equals(theme)) dark = false;
        else if (isE) dark = true;
        else dark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        int bgRes = isE ? (dark ? R.drawable.widget_bg_android_dark : R.drawable.widget_bg_android_light)
                : (isG ? (dark ? R.drawable.widget_bg_oneui_dark : R.drawable.widget_bg_oneui_light)
                : R.drawable.widget_glass_bg);
        rv.setInt(R.id.sw_root, "setBackgroundResource", bgRes);

        if (isE || isG) {
            int fg = dark ? 0xFFE3E7EE : 0xFF1A1C1E;
            int fg2 = dark ? 0xFFA2ABB8 : 0xFF5F6368;
            int acc = isE ? (dark ? 0xFFA8C7FA : 0xFF1A73E8) : Ui.resolveAccent(c, Ui.accentKey(p));
            rv.setTextColor(R.id.sw_status, fg);
            rv.setTextColor(R.id.sw_summary, mode == 0 ? fg2 : acc);
            rv.setTextColor(R.id.sw_refresh, acc);
            if (mode == 2) rv.setTextColor(R.id.sw_r1_name, fg2);
            if (mode == 0) {
                rv.setTextColor(R.id.sw_r1_name, fg);
                rv.setTextColor(R.id.sw_r2_name, fg);
                rv.setTextColor(R.id.sw_r1_ver, acc);
                rv.setTextColor(R.id.sw_r2_ver, acc);
            }
        }
    }

    private static void bindRow(RemoteViews rv, int rowId, int nameId, int verId, AppCatalog.ModuleApp a) {
        rv.setViewVisibility(rowId, View.VISIBLE);
        rv.setViewVisibility(verId, View.VISIBLE);
        rv.setTextViewText(nameId, a.name);
        String ver;
        if (a.hasUpdate()) {
            ver = a.installedVersion + " → " + a.latestVersion;
        } else if (!a.installedVersion.isEmpty()) {
            ver = a.installedVersion;
        } else if (!a.latestVersion.isEmpty()) {
            ver = a.latestVersion;
        } else {
            ver = "—";
        }
        rv.setTextViewText(verId, ver);
    }
}
