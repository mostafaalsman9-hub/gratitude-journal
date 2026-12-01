package com.mano.grat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#120A1A"), CARD = Color.parseColor("#241634"), ACC = Color.parseColor("#F9A8D4"),
            TXT = Color.parseColor("#FBF1FC"), SUB = Color.parseColor("#B79CC4"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), DEEP = Color.parseColor("#41215E");
    SharedPreferences sp; JSONObject log; LinearLayout body; EditText[] ins = new EditText[3];

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    String day(int back) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -back); return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime()); }
    void save() { sp.edit().putString("log", log.toString()).apply(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { log = new JSONObject(sp.getString("log", "{}")); } catch (Exception e) { log = new JSONObject(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🌸 الحمد لله", 30, ACC, true));
        c.addView(tv("اكتب ٣ حاجات ممتن ليها النهارده", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    void render() {
        body.removeAllViews(); String today = day(0);
        int streak = 0; for (int d = log.has(today) ? 0 : 1; d < 1000 && log.has(day(d)); d++) streak++;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv("🔥 " + streak + " يوم متتالي", 22, TXT, true)); s.addView(tv("إجمالي الأيام المسجلة: " + log.length(), 13, SUB, false), lp(3));
        body.addView(s);
        JSONArray t = log.optJSONArray(today);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(14), dp(14), dp(14), dp(14)); f.setBackground(bg(CARD, 16));
        f.addView(tv(t != null ? "✅ سجلت النهارده (تقدر تعدل)" : "النهارده، أنا ممتن لـ:", 15, t != null ? GRN : TXT, true));
        for (int i = 0; i < 3; i++) { ins[i] = new EditText(this); ins[i].setHint((i + 1) + ". "); ins[i].setTextColor(TXT); ins[i].setHintTextColor(SUB); if (t != null && i < t.length()) ins[i].setText(t.optString(i)); f.addView(ins[i]); }
        TextView go = tv(t != null ? "حفظ التعديل" : "حفظ", 16, Color.BLACK, true); go.setGravity(Gravity.CENTER); go.setPadding(dp(12), dp(13), dp(12), dp(13)); go.setBackground(bg(ACC, 14)); go.setOnClickListener(v -> store()); f.addView(go, lp(10));
        body.addView(f, lp(12));
        body.addView(tv("الأيام السابقة", 16, TXT, true), lp(16));
        List<String> keys = new ArrayList<>(); Iterator<String> it = log.keys(); while (it.hasNext()) keys.add(it.next()); Collections.sort(keys, Collections.reverseOrder());
        int shown = 0; for (final String k : keys) { if (k.equals(today)) continue; if (shown++ >= 30) break; JSONArray a = log.optJSONArray(k); StringBuilder sb = new StringBuilder(); for (int i = 0; i < a.length(); i++) sb.append("• ").append(a.optString(i)).append("\n");
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(11), dp(14), dp(11)); c.setBackground(bg(CARD, 12));
            c.addView(tv(k, 12, ACC, true)); c.addView(tv(sb.toString().trim(), 14, TXT, false), lp(3));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف يوم " + k + "؟").setPositiveButton("حذف", (y, w) -> { log.remove(k); save(); render(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(c, lp(7)); }
        if (shown == 0) body.addView(tv("لسه مفيش أيام سابقة.", 13, SUB, false), lp(4));
        body.addView(tv("الأبحاث بتقول إن كتابة الامتنان يومياً بتحسّن المزاج. آخر ٣٠ يوم معروضة. ضغطة طويلة تحذف يوماً.", 12, SUB, false), lp(14));
    }

    void store() {
        JSONArray a = new JSONArray(); for (EditText e : ins) { String s = e.getText().toString().trim(); if (!s.isEmpty()) a.put(s); }
        if (a.length() == 0) { Toast.makeText(this, "اكتب حاجة واحدة على الأقل", Toast.LENGTH_SHORT).show(); return; }
        try { log.put(day(0), a); } catch (Exception e) {} save(); Toast.makeText(this, "الحمد لله 🌸", Toast.LENGTH_SHORT).show(); render();
    }
}
