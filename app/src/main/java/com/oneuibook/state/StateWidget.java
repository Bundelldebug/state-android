package com.oneuibook.state;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.List;

/** Liquid Glass home-screen widget displaying installed suite status and pending updates. */
public final class StateWidget extends AppWidgetProvider {
    static final String ACTION_WIDGET_REFRESH = "com.oneuibook.state.ACTION_WIDGET_REFRESH";

    @Override public void onUpdate(Context c, AppWidgetManager mgr, int[] appWidgetIds) {
        AppCatalog.init(c);
        for (int id : appWidgetIds) {
            mgr.updateAppWidget(id, build(c));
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
            int[] ids = mgr.getAppWidgetIds(new ComponentName(c, StateWidget.class));
            if (ids == null || ids.length == 0) return;
            RemoteViews rv = build(c);
            for (int id : ids) mgr.updateAppWidget(id, rv);
        } catch (Throwable ignored) {}
    }

    static RemoteViews build(Context c) {
        AppCatalog.init(c);
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_state);

        int installed = AppCatalog.installedCount();
        int total = AppCatalog.APPS.size();
        List<AppCatalog.ModuleApp> updates = AppCatalog.pendingUpdates();
        rv.setTextViewText(R.id.sw_summary, c.getString(R.string.widget_installed_short, installed, total));
        rv.setTextViewText(R.id.sw_status, updates.isEmpty()
                ? c.getString(R.string.widget_all_latest)
                : c.getString(R.string.status_updates_avail, updates.size()));

        List<AppCatalog.ModuleApp> rows = new ArrayList<>(updates);
        if (rows.size() < 2) {
            for (AppCatalog.ModuleApp a : AppCatalog.APPS) {
                if (a.installed && !rows.contains(a)) {
                    rows.add(a);
                    if (rows.size() >= 2) break;
                }
            }
        }
        if (rows.isEmpty() && !AppCatalog.APPS.isEmpty()) {
            rows.add(AppCatalog.APPS.get(0));
        }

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

        Intent openIntent = new Intent(c, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent openPi = PendingIntent.getActivity(c, 101, openIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        rv.setOnClickPendingIntent(R.id.sw_root, openPi);

        Intent refIntent = new Intent(c, StateWidget.class).setAction(ACTION_WIDGET_REFRESH);
        PendingIntent refPi = PendingIntent.getBroadcast(c, 102, refIntent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        rv.setOnClickPendingIntent(R.id.sw_refresh, refPi);

        return rv;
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
