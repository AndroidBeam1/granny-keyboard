package com.auliam.grannykeyboard;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.view.inputmethod.InputMethodManager;
import android.widget.LinearLayout;

/**
 * Granny Keyboard: big tall keys for old people and big hands.
 * No permissions, no internet, no tracking. It only types what you tap.
 */
public class GrannyKeyboardService extends InputMethodService {

    private static final String[] NUMBERS = {"1","2","3","4","5","6","7","8","9","0"};
    private static final String[] ROW1 = {"q","w","e","r","t","y","u","i","o","p"};
    private static final String[] ROW2 = {"a","s","d","f","g","h","j","k","l"};
    private static final String[] ROW3 = {"z","x","c","v","b","n","m"};
    private static final String[][] SYMBOLS = {
            {"!","@","#","$","%","^","&","*","(",")"},
            {"-","_","=","+","[","]","{","}",";"},
            {":","'","\"","<",">","/","?","|","~"}
    };

    // Exact widths from Auliam's decrypted Keys Cafe layout (fractions x1000).
    private static final float[] W_NUM = {96,96,96,96,96,96,96,96,96,90};
    private static final float[] W_ROW1 = {94,94,94,94,94,94,94,94,94,105};
    private static final float[] W_ROW2 = {94,94,100,94,94,94,94,94,94};
    private static final float[] W_ROW3 = {98,108,97,86,92,83,74};
    private static final float W_SHIFT = 85, W_DELETE = 81;
    // bottom: !#1, globe, comma, space, period, enter
    private static final float[] W_BOTTOM = {118,82,82,386,82,131};
    private static final int KEY_H = 74;      // tall keys
    private static final int BOTTOM_H = 58;   // ~78% of letter rows, like his

    private LinearLayout root;
    private boolean shifted = false;
    private boolean symbols = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable repeatDelete;

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(224, 228, 232));
        root.setPadding(dp(4), dp(6), dp(4), dp(8));
        buildKeys();
        return root;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        shifted = false;
        symbols = false;
        if (root != null) buildKeys();
    }

    private void buildKeys() {
        root.removeAllViews();
        if (!symbols) {
            root.addView(rowW(NUMBERS, W_NUM, KEY_H));
            root.addView(rowW(ROW1, W_ROW1, KEY_H));
            // home row centered: total width 0.855, spacer each side
            LinearLayout home = newRow();
            home.addView(spacer(72));
            for (int i = 0; i < ROW2.length; i++)
                home.addView(letterKey(ROW2[i], W_ROW2[i], KEY_H));
            home.addView(spacer(73));
            root.addView(home);
            LinearLayout r = newRow();
            r.addView(specialKey(shifted ? "\u2B06 ON" : "\u2B06", W_SHIFT, KEY_H, v -> {
                shifted = !shifted;
                buildKeys();
            }));
            for (int i = 0; i < ROW3.length; i++)
                r.addView(letterKey(ROW3[i], W_ROW3[i], KEY_H));
            r.addView(deleteKey(W_DELETE, KEY_H));
            root.addView(r);
        } else {
            root.addView(rowW(NUMBERS, W_NUM, KEY_H));
            for (String[] sym : SYMBOLS) root.addView(row(sym, 1f));
        }
        // bottom row, shorter like his: !#1, globe, comma, space, period, enter
        LinearLayout bottom = newRow();
        bottom.addView(specialKey(symbols ? "ABC" : "!#1", W_BOTTOM[0], BOTTOM_H, v -> {
            symbols = !symbols;
            buildKeys();
        }));
        bottom.addView(specialKey("\uD83C\uDF10", W_BOTTOM[1], BOTTOM_H, v -> switchKeyboard()));
        bottom.addView(letterKey(",", W_BOTTOM[2], BOTTOM_H));
        Button space = specialKey("SPACE", W_BOTTOM[3], BOTTOM_H, v -> commit(" "));
        space.setTextSize(20);
        bottom.addView(space);
        bottom.addView(letterKey(".", W_BOTTOM[4], BOTTOM_H));
        bottom.addView(specialKey("\u21B5", W_BOTTOM[5], BOTTOM_H, v -> enter()));
        root.addView(bottom);
    }

    private View spacer(float weight) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, dp(KEY_H), weight));
        return v;
    }

    private void switchKeyboard() {
        if (Build.VERSION.SDK_INT >= 28) {
            switchToNextInputMethod(false);
        } else if (Build.VERSION.SDK_INT >= 11) {
            // showInputMethodPicker arrived in Android 3 (API 11).
            InputMethodManager imm = (InputMethodManager)
                    getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        } else {
            // Android 1.5-2.3: no picker, open keyboard settings instead.
            try {
                android.content.Intent i = new android.content.Intent(
                        "android.settings.INPUT_METHOD_SETTINGS");
                i.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(i);
            } catch (Exception ignored) {
                // Nothing else safe to do on a phone this old.
            }
        }
    }

    private LinearLayout newRow() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER);
        return r;
    }

    private LinearLayout row(String[] keys, float weight) {
        LinearLayout r = newRow();
        for (String k : keys) r.addView(letterKey(k, weight, KEY_H));
        return r;
    }

    private LinearLayout rowW(String[] keys, float[] weights, int heightDp) {
        LinearLayout r = newRow();
        for (int i = 0; i < keys.length; i++)
            r.addView(letterKey(keys[i], weights[i], heightDp));
        return r;
    }

    private Button baseKey(String label, float weight, int heightDp, boolean special) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(28);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(Color.BLACK);
        // setAllCaps needs Android 4 (API 14); min width/height setters
        // need Android 4.1 (API 16). Older phones just skip them.
        if (Build.VERSION.SDK_INT >= 14) b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        if (Build.VERSION.SDK_INT >= 16) {
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setMinHeight(0);
            b.setMinimumHeight(0);
        }
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed},
                rounded(Color.rgb(187, 222, 251)));
        bg.addState(new int[]{},
                rounded(special ? Color.rgb(207, 216, 220) : Color.WHITE));
        // setBackground needs Android 4.1 (API 16).
        if (Build.VERSION.SDK_INT >= 16) b.setBackground(bg);
        else b.setBackgroundDrawable(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(heightDp), weight);
        lp.setMargins(dp(1), dp(2), dp(1), dp(2)); // almost no side gap
        b.setLayoutParams(lp);
        return b;
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(10));
        d.setStroke(dp(1), Color.rgb(144, 164, 174));
        return d;
    }

    private Button letterKey(String key, float weight, int heightDp) {
        String label = (!symbols && shifted && key.length() == 1
                && Character.isLetter(key.charAt(0)))
                ? key.toUpperCase() : key;
        Button b = baseKey(label, weight, heightDp, false);
        b.setOnClickListener(v -> {
            commit(label);
            if (shifted && !symbols) { shifted = false; buildKeys(); }
        });
        return b;
    }

    private Button specialKey(String label, float weight, int heightDp, View.OnClickListener l) {
        Button b = baseKey(label, weight, heightDp, true);
        b.setTextSize(label.length() > 2 ? 20 : 26);
        b.setOnClickListener(l);
        return b;
    }

    private Button deleteKey(float weight, int heightDp) {
        Button b = baseKey("\u232B", weight, heightDp, true);
        b.setOnClickListener(v -> delete());
        b.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                repeatDelete = new Runnable() {
                    @Override public void run() {
                        delete();
                        handler.postDelayed(this, 90);
                    }
                };
                handler.postDelayed(repeatDelete, 450);
            } else if (e.getAction() == MotionEvent.ACTION_UP
                    || e.getAction() == MotionEvent.ACTION_CANCEL) {
                if (repeatDelete != null) handler.removeCallbacks(repeatDelete);
            }
            return false; // let the click still fire for a single tap
        });
        return b;
    }

    private void commit(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(text, 1);
    }

    private void delete() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        // getSelectedText arrived in Android 2.3 (API 9).
        CharSequence sel = Build.VERSION.SDK_INT >= 9
                ? ic.getSelectedText(0) : null;
        if (sel != null && sel.length() > 0) ic.commitText("", 1);
        else ic.deleteSurroundingText(1, 0);
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        EditorInfo ei = getCurrentInputEditorInfo();
        int action = ei != null ? ei.imeOptions & EditorInfo.IME_MASK_ACTION : 0;
        // performEditorAction arrived in Android 3 (API 11); older
        // phones fall through to a plain Enter key event.
        if (Build.VERSION.SDK_INT >= 11
                && action != EditorInfo.IME_ACTION_NONE
                && action != EditorInfo.IME_ACTION_UNSPECIFIED
                && (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0) {
            ic.performEditorAction(action);
        } else {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
        }
    }
}
