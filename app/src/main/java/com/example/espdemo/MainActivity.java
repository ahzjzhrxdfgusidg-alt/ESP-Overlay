package com.example.espdemo;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Typeface;

public class MainActivity extends Activity {
    private EspDemoView demo;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(24, 28, 35));
        TextView header = new TextView(this);
        header.setText("ESP DEMO  •  TEST TARGETS ONLY");
        header.setTextColor(Color.WHITE); header.setTextSize(18); header.setTypeface(null, Typeface.BOLD);
        header.setGravity(Gravity.CENTER); header.setPadding(8, 12, 8, 12);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));
        demo = new EspDemoView();
        root.addView(demo, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER); controls.setPadding(8, 8, 8, 12);
        Button toggle = new Button(this); toggle.setText("ESP: ON");
        toggle.setOnClickListener(v -> { demo.enabled = !demo.enabled; toggle.setText(demo.enabled ? "ESP: ON" : "ESP: OFF"); demo.invalidate(); });
        Button move = new Button(this); move.setText("Новые цели");
        move.setOnClickListener(v -> { demo.shift = (demo.shift + 1) % 3; demo.invalidate(); });
        controls.addView(toggle); controls.addView(move);
        root.addView(controls, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }
    private class EspDemoView extends View {
        Paint p = new Paint(3); boolean enabled = true; int shift = 0;
        EspDemoView() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); float w=getWidth(), h=getHeight();
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(42,52,63)); c.drawRect(0,0,w,h,p);
            p.setColor(Color.rgb(57,72,83)); for(int i=0;i<8;i++) c.drawRect(i*w/8f, h*.72f, (i+1)*w/8f-2, h, p);
            p.setColor(Color.WHITE); p.setTextSize(16); p.setStyle(Paint.Style.FILL);
            c.drawText("Учебная сцена — условные объекты, не игроки", 18, 28, p);
            if (!enabled) { c.drawText("ESP выключен", 18, 56, p); return; }
            float[] xs={.25f,.52f,.78f}; float[] ys={.35f,.48f,.30f};
            for(int i=0;i<3;i++) {
                float x=w*xs[(i+shift)%3], y=h*ys[i]; float bw=w*.075f, bh=h*.38f;
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3); p.setColor(Color.RED);
                c.drawRect(x-bw/2,y-bh/2,x+bw/2,y+bh/2,p);
                p.setStrokeWidth(2); p.setColor(Color.RED); c.drawLine(w/2,h,x,y+bh/2,p);
                p.setStyle(Paint.Style.FILL); p.setTextSize(17); p.setTypeface(Typeface.DEFAULT_BOLD);
                c.drawText("TARGET " +(i+1),x-bw/2,y-bh/2-9,p);
                p.setTextSize(15); p.setTypeface(Typeface.DEFAULT);
                c.drawText((12+i*7)+" m",x-bw/2,y+bh/2+20,p);
            }
        }
    }
}
