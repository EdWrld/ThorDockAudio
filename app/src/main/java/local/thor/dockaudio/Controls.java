package local.thor.dockaudio;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public class Controls extends Activity {
    private static final int MINT = 0xff7df6c9;
    private static final int TEXT = 0xfff4f7fc;
    private static final int SUB = 0xffaebacb;
    private static final int INK = 0xff10141b;
    private TextView title, detail, state;
    private Button toggle;
    private ImageView mark;

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable shape(int fill, int border) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        bg.setColor(fill);
        bg.setStroke(dp(2), border);
        return bg;
    }

    private TextView text(LinearLayout parent, String value, int sp, int color, int gap) {
        TextView label = new TextView(this);
        label.setText(value);
        label.setTextSize(sp);
        label.setTextColor(color);
        label.setPadding(0, dp(gap), 0, 0);
        parent.addView(label);
        return label;
    }

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        int side = Math.max(dp(20), (getResources().getDisplayMetrics().widthPixels - dp(500)) / 2);
        panel.setPadding(side, dp(16), side, dp(16));
        scroll.addView(panel, -1, -2);

        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        panel.addView(heading);
        mark = new ImageView(this);
        mark.setImageResource(R.drawable.mark);
        heading.addView(mark, dp(30), dp(30));
        TextView name = text(heading, getString(R.string.app_name), 19, TEXT, 0);
        name.setPadding(dp(12), 0, 0, 0);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        state = text(heading, "", 11, MINT, 0);
        state.setGravity(Gravity.END);
        state.setLetterSpacing(0.09f);
        state.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(18), dp(20), dp(18));
        card.setBackground(shape(0xff1b222e, 0xff283342));
        LinearLayout.LayoutParams cardSize = new LinearLayout.LayoutParams(-1, -2);
        cardSize.setMargins(0, dp(20), 0, dp(16));
        panel.addView(card, cardSize);
        title = text(card, "", 26, TEXT, 0);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        detail = text(card, "", 16, SUB, 8);
        detail.setLineSpacing(dp(2), 1);
        toggle = new Button(this);
        toggle.setAllCaps(false);
        toggle.setDefaultFocusHighlightEnabled(false);
        toggle.setTextSize(16);
        toggle.setMinHeight(dp(54));
        toggle.setOnFocusChangeListener((v, focused) -> styleButton());
        toggle.setOnClickListener(v -> {
            boolean enable = !Monitor.enabled(this);
            Monitor.setEnabled(this, enable);
            if (enable) startForegroundService(new Intent(this, Monitor.class));
            else stopService(new Intent(this, Monitor.class));
            refresh();
        });
        panel.addView(toggle, -1, -2);
        TextView note = text(panel, "When enabled, monitoring resumes after reboot. The silent stream stops when you undock.", 14, SUB, 14);
        note.setGravity(Gravity.CENTER);
        setContentView(scroll);
        toggle.requestFocus();
        if (Monitor.enabled(this)) startForegroundService(new Intent(this, Monitor.class));
        if (Build.VERSION.SDK_INT >= 33 && saved == null &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
                !getPreferences(0).getBoolean("asked", false)) {
            getPreferences(0).edit().putBoolean("asked", true).apply();
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private void styleButton() {
        toggle.setBackground(shape(toggle.isPressed() ? TEXT : MINT, toggle.hasFocus() ? TEXT : MINT));
        toggle.setTextColor(INK);
    }

    private void refresh() {
        boolean enabled = Monitor.enabled(this);
        Status status = enabled ? Monitor.status : Status.OFF;
        title.setText(status.title);
        detail.setText(status.detail);
        state.setText(enabled ? "ON" : "OFF");
        state.setTextColor(enabled ? MINT : SUB);
        mark.setColorFilter(enabled ? MINT : SUB);
        toggle.setText(enabled ? "Disable monitoring" : "Enable monitoring");
        styleButton();
    }

    @Override protected void onResume() {
        super.onResume();
        Monitor.observer = this::refresh;
        refresh();
    }

    @Override protected void onPause() {
        Monitor.observer = null;
        super.onPause();
    }
}
