package com.auliam.grannykeyboard;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Plain instructions. No accounts, no settings to break. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        float d = getResources().getDisplayMetrics().density;

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(24 * d);
        col.setPadding(pad, pad, pad, pad);

        col.addView(text("Granny Keyboard", 34, true));
        col.addView(text(
                "Big tall keys for old people and big hands, "
                + "so you hit the right letter the first time.", 22, false));

        col.addView(text("Turn it on", 28, true));
        col.addView(text(
                "1. Tap the button below.\n"
                + "2. Turn ON \"Granny Keyboard\" in the list.\n"
                + "3. Tap the second button and pick \"Granny Keyboard\".", 22, false));

        Button open = button("1. Open keyboard settings");
        open.setOnClickListener(v -> {
            // ACTION_INPUT_METHOD_SETTINGS arrived in Android 3 (API 11);
            // the literal action string works as a fallback before that.
            try {
                startActivity(new Intent(
                        "android.settings.INPUT_METHOD_SETTINGS"));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });
        col.addView(open);

        Button pick = button("2. Pick Granny Keyboard");
        pick.setOnClickListener(v -> {
            // showInputMethodPicker arrived in Android 3 (API 11).
            if (Build.VERSION.SDK_INT >= 11) {
                InputMethodManager imm = (InputMethodManager)
                        getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.showInputMethodPicker();
            } else {
                try {
                    startActivity(new Intent(
                            "android.settings.INPUT_METHOD_SETTINGS"));
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_SETTINGS));
                }
            }
        });
        col.addView(pick);

        col.addView(text("Switch back", 28, true));
        col.addView(text(
                "Your regular keyboard is not changed or deleted. "
                + "Tap button 2 above and pick your old keyboard again, "
                + "any time.", 22, false));

        col.addView(text("Delete it", 28, true));
        col.addView(text(
                "Press and hold the Granny Keyboard app icon, then tap "
                + "Uninstall. Everything goes back to normal, like it "
                + "was never there.", 22, false));

        col.addView(text("Safe and private", 28, true));
        col.addView(text(
                "This keyboard collects NOTHING. It has no internet "
                + "permission, no accounts, and no tracking. It cannot "
                + "send what you type anywhere. It only types the keys "
                + "you tap.", 22, false));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(col);
        setContentView(scroll);
    }

    private TextView text(String s, int sp, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(Color.BLACK);
        if (bold) t.setTypeface(t.getTypeface(), android.graphics.Typeface.BOLD);
        float d = getResources().getDisplayMetrics().density;
        t.setPadding(0, Math.round(10 * d), 0, Math.round(6 * d));
        return t;
    }

    private Button button(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(24);
        if (Build.VERSION.SDK_INT >= 14) b.setAllCaps(false);
        float d = getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.round(76 * d));
        lp.setMargins(0, Math.round(10 * d), 0, Math.round(10 * d));
        b.setLayoutParams(lp);
        return b;
    }
}
