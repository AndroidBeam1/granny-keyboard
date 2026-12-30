package com.auliam.grannykeyboard;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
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
            root.addView(row(NUMBERS, 1f));
            root.addView(row(ROW1, 1f));
            root.addView(row(ROW2, 1f));
            // shift + z..m + delete
            LinearLayout r = newRow();
            r.addView(specialKey(shifted ? "⬆ ON" : "⬆", 1.5f, v -> {
                shifted = !shifted;
                buildKeys();
            }));
            for (String k : ROW3) r.addView(letterKey(k, 1f));
            r.addView(deleteKey(1.5f));
            root.addView(r);
        } else {
            root.addView(row(NUMBERS, 1f));
            for (String[] s : SYMBOLS) root.addView(row(s, 1f));
        }
        // bottom row: symbols toggle, comma, big space, period, enter
        LinearLayout bottom = newRow();
        bottom.addView(specialKey(symbols ? "ABC" : "!#1", 1.6f, v -> {
            symbols = !symbols;
            buildKeys();
        }));
        bottom.addView(letterKey(",", 1f));
        Button space = specialKey("SPACE", 4f, v -> commit(" "));
        space.setTextSize(20);
        bottom.addView(space);
        bottom.addView(letterKey(".", 1f));
        bottom.addView(specialKey("↵", 1.6f, v -> enter()));
        root.addView(bottom);
    }

    private LinearLayout newRow() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER);
        return r;
    }

    private LinearLayout row(String[] keys, float weight) {
        LinearLayout r = newRow();
        for (String k : keys) r.addView(letterKey(k, weight));
        return r;
    }

    private Button baseKey(String label, float weight, boolean special) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(28);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(Color.BLACK);
        b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_pressed},
                rounded(Color.rgb(187, 222, 251)));
        bg.addState(new int[]{},
                rounded(special ? Color.rgb(207, 216, 220) : Color.WHITE));
        b.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, dp(74), weight); // tall keys: 74dp high
        lp.setMargins(dp(2), dp(3), dp(2), dp(3));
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

    private Button letterKey(String key, float weight) {
        String label = (!symbols && shifted && key.length() == 1
                && Character.isLetter(key.charAt(0)))
                ? key.toUpperCase() : key;
        Button b = baseKey(label, weight, false);
        b.setOnClickListener(v -> {
            commit(label);
            if (shifted && !symbols) { shifted = false; buildKeys(); }
        });
        return b;
    }

    private Button specialKey(String label, float weight, View.OnClickListener l) {
        Button b = baseKey(label, weight, true);
        b.setTextSize(label.length() > 2 ? 20 : 26);
        b.setOnClickListener(l);
        return b;
    }

    private Button deleteKey(float weight) {
        Button b = baseKey("⌫", weight, true);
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
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) ic.commitText("", 1);
        else ic.deleteSurroundingText(1, 0);
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        EditorInfo ei = getCurrentInputEditorInfo();
        int action = ei != null ? ei.imeOptions & EditorInfo.IME_MASK_ACTION : 0;
        if (action != EditorInfo.IME_ACTION_NONE
                && action != EditorInfo.IME_ACTION_UNSPECIFIED
                && (ei.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0) {
            ic.performEditorAction(action);
        } else {
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
        }
    }
}
