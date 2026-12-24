package com.matchstats.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final int PICK_OLD = 10, PICK_NEW = 11;
    private final Map<String, Double> oldStats = new LinkedHashMap<>();
    private final Map<String, Double> newStats = new LinkedHashMap<>();
    private TextView oldStatus, newStatus, results;
    private Uri oldUri, newUri;
    private int bg = Color.rgb(11,17,24), panel = Color.rgb(22,31,42), green = Color.rgb(57,217,138);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(22,28,22,20); root.setBackgroundColor(bg);
        TextView brand = text("MATCHSTATS", 13, green, true); root.addView(brand);
        TextView title = text("Futbol statistikası", 27, Color.WHITE, true); title.setPadding(0,8,0,4); root.addView(title);
        TextView sub = text("İki matç statistikası şəklini yüklə və müqayisə et", 14, 0xFF9EABB9, false); root.addView(sub);
        root.addView(space(22));
        oldStatus = addPicker(root, "01  ƏVVƏLKİ ŞƏKİL", "Şəkil seç", PICK_OLD);
        root.addView(space(12));
        newStatus = addPicker(root, "02  SONRAKI ŞƏKİL", "Şəkil seç", PICK_NEW);
        root.addView(space(18));
        Button compare = button("STATİSTİKALARI MÜQAYİSƏ ET");
        compare.setOnClickListener(v -> compare()); root.addView(compare);
        root.addView(space(18));
        results = text("Nəticələr burada görünəcək.\n\nDəstəklənən göstəricilər: qollar, topa sahibolma, zərbələr, qapıya dəqiq zərbələr, künc zərbələri, faullar, sarı/qırmızı kartlar, seyvlər və ofsaydlar.", 14, 0xFFD6DEE7, false);
        results.setPadding(16,18,16,18); results.setBackgroundColor(panel); root.addView(results);
        ScrollView scroll = new ScrollView(this); scroll.addView(root); setContentView(scroll);
    }

    private TextView addPicker(LinearLayout root, String label, String buttonText, int code) {
        LinearLayout card = new LinearLayout(this); card.setOrientation(1); card.setPadding(16,14,16,14); card.setBackgroundColor(panel);
        TextView l = text(label, 12, 0xFF9EABB9, true); card.addView(l);
        TextView status = text("Hələ şəkil seçilməyib", 14, Color.WHITE, false); status.setPadding(0,10,0,10); card.addView(status);
        Button b = button(buttonText); b.setOnClickListener(v -> pick(code)); card.addView(b); root.addView(card); return status;
    }
    private void pick(int code) { Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*"); startActivityForResult(Intent.createChooser(i,"Şəkil seç"),code); }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data); if(resultCode!=RESULT_OK || data==null || data.getData()==null)return;
        Uri uri=data.getData(); if(requestCode==PICK_OLD){oldUri=uri; oldStats.clear(); oldStatus.setText("Şəkil seçildi — oxunmağa hazırdır");} else if(requestCode==PICK_NEW){newUri=uri; newStats.clear(); newStatus.setText("Şəkil seçildi — oxunmağa hazırdır");}
    }
    private void compare() {
        if(oldUri==null || newUri==null){Toast.makeText(this,"Hər iki şəkli seç",Toast.LENGTH_SHORT).show();return;}
        results.setText("Şəkillər oxunur...");
        read(oldUri, oldStats, () -> read(newUri, newStats, () -> showResults()));
    }
    private void read(Uri uri, Map<String,Double> target, Runnable done) {
        try {
            InputImage image=InputImage.fromFilePath(this,uri);
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image)
              .addOnSuccessListener(t -> { parse(t.getText(),target); done.run(); })
              .addOnFailureListener(e -> { results.setText("Şəkil oxunmadı. Daha aydın ekran görüntüsü seç və yenidən yoxla."); });
        } catch(Exception e){results.setText("Şəkli açmaq mümkün olmadı.");}
    }
    private void parse(String raw, Map<String,Double> out) {
        String[] labels={"topa sahibolma","possession","qapıya dəqiq zərbələr","shots on target","zərbələr","shots","künc zərbələri","corners","sarı kartlar","yellow cards","qırmızı kartlar","red cards","seyvlər","saves","ofsayd","offsides","faullar","fouls","qollar","goals"};
        String[] names={"Topa sahibolma","Topa sahibolma","Dəqiq zərbələr","Dəqiq zərbələr","Zərbələr","Zərbələr","Künc zərbələri","Künc zərbələri","Sarı kartlar","Sarı kartlar","Qırmızı kartlar","Qırmızı kartlar","Seyvlər","Seyvlər","Ofsayd","Ofsayd","Faullar","Faullar","Qollar","Qollar"};
        for(String line:raw.split("\\n")) {
            String low=line.toLowerCase(Locale.ROOT);
            for(int i=0;i<labels.length;i++) if(low.contains(labels[i])) {
                Matcher m=Pattern.compile("(\\d+(?:[.,]\\d+)?)\\s*%?").matcher(line);
                Double last=null; while(m.find()) try {last=Double.parseDouble(m.group(1).replace(',','.'));}catch(Exception ignored){}
                if(last!=null) out.put(names[i],last);
            }
        }
    }
    private void showResults() {
        StringBuilder s=new StringBuilder("MÜQAYİSƏ NƏTİCƏSİ\n\n"); int count=0;
        for(String k:oldStats.keySet()) if(newStats.containsKey(k)) {
            double a=oldStats.get(k), b=newStats.get(k), d=b-a; String arrow=d>0?"↑":d<0?"↓":"=";
            s.append(k).append("\n").append(fmt(a)).append("  →  ").append(fmt(b)).append("    ").append(arrow).append(" ").append(d>0?"+":"").append(fmt(d)).append("\n\n"); count++;
        }
        if(count==0)s.append("Ortaq göstərici tapılmadı. Şəkillərdə statistikaların adları aydın görünməlidir.");
        s.append("\nQeyd: Nəticə yalnız tanınan futbol statistikalarına əsaslanır; OCR səhvləri ola bilər."); results.setText(s.toString());
    }
    private String fmt(double v){return (v==(long)v)?String.valueOf((long)v):String.format(Locale.US,"%.1f",v);}
    private TextView text(String t,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null,1);return v;}
    private View space(int h){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(1,h));return v;}
    private Button button(String t){Button b=new Button(this);b.setText(t);b.setTextColor(Color.BLACK);b.setTextSize(12);b.setAllCaps(false);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));return b;}
}
