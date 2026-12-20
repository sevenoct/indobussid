package com.example.bussidlang;

import android.app.Activity;
import android.app.LocaleManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.LocaleList;
import android.view.Gravity;
import org.lsposed.hiddenapibypass.HiddenApiBypass;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final String TARGET = "com.maleo.bussimulatorid";
    private static final String GRANT_CMD =
            "adb shell pm grant com.example.bussidlang android.permission.CHANGE_CONFIGURATION";

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Bahasa khusus BUSSID");
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, pad / 2, 0, pad);
        status.setText("Pilih bahasa, lalu BUSSID akan terbuka otomatis.\n"
                + "Bahasa HP kamu tidak berubah.");
        root.addView(status);

        root.addView(makeButton("Indonesia + buka BUSSID", "id", true));
        root.addView(makeButton("English (en) + buka BUSSID", "en", true));
        root.addView(makeButton("English US (en-US) + buka BUSSID", "en-US", true));
        root.addView(makeButton("English UK (en-GB) + buka BUSSID", "en-GB", true));
        root.addView(makeButton("English Australia (en-AU) + buka BUSSID", "en-AU", true));
        root.addView(makeButton("English India (en-IN) + buka BUSSID", "en-IN", true));
        root.addView(makeButton("Kembalikan ke bahasa HP", "", false));

        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.setFillViewport(true);
        sv.addView(root);
        setContentView(sv);
    }

    private Button makeButton(String label, final String tag, final boolean launch) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> apply(tag, launch));
        return b;
    }

    private void apply(String tag, boolean launch) {
        if (Build.VERSION.SDK_INT < 33) {
            status.setText("HP kamu Android " + Build.VERSION.RELEASE
                    + ". Fitur ini butuh Android 13 ke atas.");
            return;
        }
        try {
            HiddenApiBypass.addHiddenApiExemptions("");
            LocaleManager lm = getSystemService(LocaleManager.class);
            LocaleList list = tag.isEmpty()
                    ? LocaleList.getEmptyLocaleList()
                    : LocaleList.forLanguageTags(tag);
            Method m = LocaleManager.class.getMethod(
                    "setApplicationLocales", String.class, LocaleList.class);
            m.invoke(lm, TARGET, list);
            status.setText(tag.isEmpty() ? "Bahasa BUSSID dikembalikan."
                    : "Bahasa BUSSID diset: " + tag);
        } catch (InvocationTargetException e) {
            Throwable c = e.getCause();
            if (c instanceof SecurityException) {
                status.setText("Izin belum diberikan. Jalankan sekali lewat ADB:\n\n" + GRANT_CMD);
            } else {
                status.setText("Gagal: " + c);
            }
            return;
        } catch (Exception e) {
            status.setText("Gagal: " + e);
            return;
        }

        if (launch) {
            new Handler(getMainLooper()).postDelayed(() -> {
                Intent i = getPackageManager().getLaunchIntentForPackage(TARGET);
                if (i == null) {
                    status.setText("BUSSID tidak ditemukan di HP ini.");
                } else {
                    startActivity(i);
                }
            }, 600);
        }
    }
}
