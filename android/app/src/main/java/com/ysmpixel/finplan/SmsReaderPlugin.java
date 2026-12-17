package com.ysmpixel.finplan;

import android.Manifest;
import android.database.Cursor;
import android.net.Uri;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.PermissionState;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

// Reads the device's SMS inbox so the web app (running in the WebView) can
// surface bank transaction alerts for review. There is no official
// Capacitor plugin for this — SMS access is device-level, not something a
// cloud API can provide the way Gmail's API did. Deliberately read-only: no
// WRITE_SMS, no attempt to delete messages. On modern Android, deleting SMS
// is restricted to whichever app is set as the device's default SMS
// handler, which this app deliberately does not become — "approved"
// transactions are just remembered server-side so they stop showing up in
// review, the real message stays in the user's actual inbox untouched.
@CapacitorPlugin(
    name = "SmsReader",
    permissions = {
        @Permission(strings = { Manifest.permission.READ_SMS }, alias = "sms")
    }
)
public class SmsReaderPlugin extends Plugin {

    @PluginMethod
    public void checkPermission(PluginCall call) {
        JSObject ret = new JSObject();
        ret.put("granted", getPermissionState("sms") == PermissionState.GRANTED);
        call.resolve(ret);
    }

    @PluginMethod
    public void requestSmsPermission(PluginCall call) {
        if (getPermissionState("sms") == PermissionState.GRANTED) {
            JSObject ret = new JSObject();
            ret.put("granted", true);
            call.resolve(ret);
            return;
        }
        requestPermissionForAlias("sms", call, "permissionCallback");
    }

    @PermissionCallback
    private void permissionCallback(PluginCall call) {
        JSObject ret = new JSObject();
        ret.put("granted", getPermissionState("sms") == PermissionState.GRANTED);
        call.resolve(ret);
    }

    @PluginMethod
    public void getMessages(PluginCall call) {
        if (getPermissionState("sms") != PermissionState.GRANTED) {
            call.reject("SMS permission not granted");
            return;
        }

        int limit = call.getInt("limit", 300);
        long sinceMillis = call.getLong("sinceMillis", 0L);

        JSArray results = new JSArray();
        Uri uri = Uri.parse("content://sms/inbox");
        String[] projection = { "_id", "address", "body", "date" };
        String selection = sinceMillis > 0 ? "date >= ?" : null;
        String[] selectionArgs = sinceMillis > 0 ? new String[] { String.valueOf(sinceMillis) } : null;

        Cursor cursor = getContext().getContentResolver().query(
            uri, projection, selection, selectionArgs, "date DESC LIMIT " + limit
        );

        if (cursor != null) {
            try {
                int idIdx = cursor.getColumnIndex("_id");
                int addrIdx = cursor.getColumnIndex("address");
                int bodyIdx = cursor.getColumnIndex("body");
                int dateIdx = cursor.getColumnIndex("date");
                while (cursor.moveToNext()) {
                    JSObject msg = new JSObject();
                    msg.put("id", cursor.getString(idIdx));
                    msg.put("address", cursor.getString(addrIdx));
                    msg.put("body", cursor.getString(bodyIdx));
                    msg.put("date", cursor.getLong(dateIdx));
                    results.put(msg);
                }
            } finally {
                cursor.close();
            }
        }

        JSObject ret = new JSObject();
        ret.put("messages", results);
        call.resolve(ret);
    }
}
