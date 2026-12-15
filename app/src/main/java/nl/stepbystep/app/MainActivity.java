package nl.stepbystep.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root;
    android.content.SharedPreferences prefs;
    boolean english = false;
    int ink = 0xff17324d, green = 0xff26734d, pale = 0xffedf5ef;
    String[] nlNames = {"Een rondje in huis", "Naar de brievenbus", "Een korte wandeling", "Een frisse neus"};
    String[] enNames = {"A lap around the house", "To the mailbox", "A short walk", "Get some fresh air"};
    String[] nlDesc = {"Loop rustig een rondje binnen.", "Wandel naar de brievenbus en terug.", "Kies een veilig, vlak stukje buiten.", "Geniet van een korte wandeling."};
    String[] enDesc = {"Take a gentle lap indoors.", "Walk to the mailbox and back.", "Choose a safe, flat outdoor path.", "Enjoy a short walk."};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("stepbystep", MODE_PRIVATE);
        english = prefs.getBoolean("english", false);
        if (prefs.getBoolean("logged", false)) showHome(); else showLogin();
    }
    String s(String nl, String en) { return english ? en : nl; }
    TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(ink);
        t.setPadding(0, 8, 0, 8); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    Button button(String value, Runnable action) {
        Button b = new Button(this); b.setText(value); b.setTextSize(18); b.setAllCaps(false);
        b.setMinHeight(58); b.setOnClickListener(v -> action.run()); return b;
    }
    void start(String heading) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 18, 22, 24); root.setBackgroundColor(0xfffafcfb);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.addView(root);
        setContentView(scroll);
        TextView title = text("🚶 Step by Step", 28, true); title.setTextColor(green); root.addView(title);
        if (heading != null) root.addView(text(heading, 22, true));
    }
    void showLogin() {
        start(s("Welkom!","Welcome!"));
        root.addView(text(s("Zet kleine stappen, op jouw tempo.","Take small steps, at your own pace."),18,false));
        EditText name = new EditText(this); name.setSingleLine(true); name.setTextSize(18);
        name.setHint(s("Je voornaam","Your first name")); root.addView(name);
        EditText pin = new EditText(this); pin.setSingleLine(true); pin.setTextSize(18); pin.setInputType(2);
        pin.setHint(s("Kies een pincode (4 cijfers)","Choose a PIN (4 digits)")); root.addView(pin);
        root.addView(button(s("Account maken / Inloggen","Create account / Log in"), () -> {
            String n=name.getText().toString().trim(), p=pin.getText().toString().trim();
            if(n.isEmpty() || p.length()<4) { new AlertDialog.Builder(this).setMessage(s("Vul je naam en een pincode van minstens 4 cijfers in.","Enter your name and a PIN of at least 4 digits.")).setPositiveButton("OK",null).show(); return; }
            prefs.edit().putString("name",n).putString("pin",p).putBoolean("logged",true).apply(); showHome();
        }));
        root.addView(text(s("Dit is een eenvoudige demo. Je account wordt alleen op deze telefoon bewaard.","This is a simple demo. Your account is stored only on this phone."),14,false));
        root.addView(button(s("English","Nederlands"), () -> { english=!english; prefs.edit().putBoolean("english",english).apply(); showLogin(); }));
    }
    void showHome() {
        start(s("Hallo, ","Hello, ")+prefs.getString("name","")+"!");
        root.addView(text(s("Elke stap telt. Kies een uitdaging die vandaag bij je past.","Every step counts. Choose a challenge that feels right today."),18,false));
        root.addView(button(s("Mijn wandeluitdagingen","My walking challenges"), this::showChallenges));
        root.addView(button(s("Mijn voortgang","My progress"), this::showProgress));
        root.addView(button(s("Taal wijzigen: Nederlands / English","Change language: English / Nederlands"), () -> { english=!english; prefs.edit().putBoolean("english",english).apply(); showHome(); }));
        root.addView(button(s("Uitloggen","Log out"), () -> { prefs.edit().putBoolean("logged",false).apply(); showLogin(); }));
        root.addView(text(s("Veiligheid: gebruik je rollator of loophulpmiddel en kies een route die veilig voelt. Stop en vraag hulp als je je niet goed voelt.","Safety: use your walking aid and choose a route that feels safe. Stop and ask for help if you feel unwell."),15,false));
    }
    void showChallenges() {
        start(s("Kies een uitdaging","Choose a challenge"));
        for(int i=0;i<nlNames.length;i++) {
            final int id=i;
            root.addView(text((english?enNames[i]:nlNames[i])+"\n"+(english?enDesc[i]:nlDesc[i]),18,true));
            root.addView(button(s("Markeer als voltooid","Mark as completed"), () -> {
                prefs.edit().putBoolean("done"+id,true).apply();
                new AlertDialog.Builder(this).setMessage(s("Goed gedaan! Elke stap telt.","Well done! Every step counts.")).setPositiveButton("OK",(d,w)->showChallenges()).show();
            }));
            if(prefs.getBoolean("done"+i,false)) { TextView done=text(s("✓ Voltooid","✓ Completed"),16,true); done.setTextColor(green); root.addView(done); }
        }
        root.addView(button(s("Terug","Back"),this::showHome));
    }
    void showProgress() {
        start(s("Mijn voortgang","My progress"));
        int count=0; for(int i=0;i<4;i++) if(prefs.getBoolean("done"+i,false)) count++;
        root.addView(text(s("Je hebt ","You have ")+count+s(" van de 4 uitdagingen voltooid."," of 4 challenges completed."),22,true));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); bar.setMax(4); bar.setProgress(count); bar.setMinimumHeight(28); root.addView(bar);
        root.addView(text(s("Rustig opbouwen is prima. Je hoeft niets te forceren.","Taking it slowly is fine. You don't need to push yourself."),18,false));
        root.addView(button(s("Terug","Back"),this::showHome));
    }
}
