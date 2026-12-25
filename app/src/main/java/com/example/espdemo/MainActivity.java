package com.example.espdemo;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private EspDemoView demo;
    private LinearLayout menu;
    private FrameLayout stage;
    private FrameLayout.LayoutParams menuParams;
    private SharedPreferences prefs;
    private int colorIndex;
    private final int[] colors = { Color.RED, Color.GREEN, Color.CYAN, Color.YELLOW };
    private float boxWidth = 3f;
    private boolean showLines = true;
    private boolean showDistance = true;
    private boolean menuAtTop = true;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        prefs = getSharedPreferences("esp_demo_settings", MODE_PRIVATE);
        colorIndex = prefs.getInt("color", 0);
        boxWidth = prefs.getFloat("width", 3f);
        showLines = prefs.getBoolean("lines", true);
        showDistance = prefs.getBoolean("distance", true);
        menuAtTop = prefs.getBoolean("menu_top", true);

        stage = new FrameLayout(this);
        demo = new EspDemoView();
        stage.addView(demo, new FrameLayout.LayoutParams(-1, -1));

        menu = new LinearLayout(this);
        menu.setOrientation(LinearLayout.VERTICAL);
        menu.setPadding(10, 8, 10, 8);
        menu.setBackgroundColor(Color.argb(225, 22, 27, 35));

        TextView header = new TextView(this);
        header.setText("ESP DEMO • ТОЛЬКО ТЕСТОВАЯ СЦЕНА");
        header.setTextColor(Color.WHITE);
        header.setTextSize(15);
        header.setTypeface(null, Typeface.BOLD);
        header.setGravity(Gravity.CENTER);
        menu.addView(header, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout row1 = new LinearLayout(this);
        row1.setGravity(Gravity.CENTER);
        Button toggle = button(demo.enabled ? "ESP: ON" : "ESP: OFF");
        toggle.setOnClickListener(v -> {
            demo.enabled = !demo.enabled;
            toggle.setText(demo.enabled ? "ESP: ON" : "ESP: OFF");
            demo.invalidate();
        });
        Button color = button("Цвет рамки");
        color.setOnClickListener(v -> {
            colorIndex = (colorIndex + 1) % colors.length;
            saveSettings();
            demo.invalidate();
        });
        Button width = button("Толщина +");
        width.setOnClickListener(v -> {
            boxWidth = boxWidth >= 6f ? 2f : boxWidth + 1f;
            saveSettings();
            demo.invalidate();
        });
        row1.addView(toggle); row1.addView(color); row1.addView(width);
        menu.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setGravity(Gravity.CENTER);
        Button lines = button(showLines ? "Линии: ON" : "Линии: OFF");
        lines.setOnClickListener(v -> {
            showLines = !showLines;
            lines.setText(showLines ? "Линии: ON" : "Линии: OFF");
            saveSettings(); demo.invalidate();
        });
        Button distance = button(showDistance ? "Дистанция: ON" : "Дистанция: OFF");
        distance.setOnClickListener(v -> {
            showDistance = !showDistance;
            distance.setText(showDistance ? "Дистанция: ON" : "Дистанция: OFF");
            saveSettings(); demo.invalidate();
        });
        Button move = button("Новые цели");
        move.setOnClickListener(v -> { demo.shift = (demo.shift + 1) % 3; demo.invalidate(); });
        Button position = button("Меню: " + (menuAtTop ? "сверху" : "снизу"));
        position.setOnClickListener(v -> {
            menuAtTop = !menuAtTop;
            position.setText("Меню: " + (menuAtTop ? "сверху" : "снизу"));
            placeMenu(); saveSettings();
        });
        row2.addView(lines); row2.addView(distance);
        row2.addView(move); row2.addView(position);
        menu.addView(row2);

        menuParams = new FrameLayout.LayoutParams(-1, -2,
                menuAtTop ? Gravity.TOP : Gravity.BOTTOM);
        stage.addView(menu, menuParams);
        setContentView(stage);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(11);
        return b;
    }

    private void placeMenu() {
        menuParams.gravity = menuAtTop ? Gravity.TOP : Gravity.BOTTOM;
        menu.setLayoutParams(menuParams);
    }

    private void saveSettings() {
        prefs.edit().putInt("color", colorIndex).putFloat("width", boxWidth)
                .putBoolean("lines", showLines).putBoolean("distance", showDistance)
                .putBoolean("menu_top", menuAtTop).apply();
    }

    private class EspDemoView extends View {
        Paint p = new Paint(3);
        boolean enabled = true;
        int shift = 0;
        EspDemoView() { super(MainActivity.this); }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(42, 52, 63));
            c.drawRect(0, 0, w, h, p);
            p.setColor(Color.rgb(57, 72, 83));
            for (int i = 0; i < 8; i++)
                c.drawRect(i*w/8f, h*.72f, (i+1)*w/8f-2, h, p);
            p.setColor(Color.WHITE); p.setTextSize(16);
            c.drawText("Учебная сцена — условные объекты, не игроки", 18, h*.18f, p);
            if (!enabled) {
                c.drawText("ESP выключен", 18, h*.18f+28, p);
                return;
            }
            float[] xs = {.25f, .52f, .78f};
            float[] ys = {.35f, .48f, .30f};
            for (int i = 0; i < 3; i++) {
                float x = w*xs[(i+shift)%3], y = h*ys[i];
                float bw = w*.075f, bh = h*.30f;
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(boxWidth);
                p.setColor(colors[colorIndex]);
                c.drawRect(x-bw/2, y-bh/2, x+bw/2, y+bh/2, p);
                if (showLines) {
                    p.setStrokeWidth(2f);
                    c.drawLine(w/2, h, x, y+bh/2, p);
                }
                p.setStyle(Paint.Style.FILL);
                p.setTextSize(17);
                p.setTypeface(Typeface.DEFAULT_BOLD);
                c.drawText("TARGET " + (i+1), x-bw/2, y-bh/2-9, p);
                if (showDistance) {
                    p.setTextSize(15);
                    p.setTypeface(Typeface.DEFAULT);
                    c.drawText((12+i*7) + " m", x-bw/2, y+bh/2+20, p);
                }
            }
        }
    }
}
