package nl.stepbystep.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends Activity {
    LinearLayout root;
    android.content.SharedPreferences prefs;
    FirebaseAuth auth;
    boolean english = false;
    int ink = 0xff17324d, green = 0xff26734d;
    String[] nlNames = {"Een rondje in huis", "Naar de brievenbus", "Een korte wandeling", "Een frisse neus"};
    String[] enNames = {"A lap around the house", "To the mailbox", "A short walk", "Get some fresh air"};
    String[] nlDesc = {"Loop rustig een rondje binnen.", "Wandel naar de brievenbus en terug.", "Kies een veilig, vlak stukje buiten.", "Geniet van een korte wandeling."};
    String[] enDesc = {"Take a gentle lap indoors.", "Walk to the mailbox and back.", "Choose a safe, flat outdoor path.", "Enjoy a short walk."};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("stepbystep", MODE_PRIVATE);
        auth = FirebaseAuth.getInstance();
        english = prefs.getBoolean("english", false);
        FirebaseUser user = auth.getCurrentUser();
        if (user != null && user.isEmailVerified()) showHome();
        else { if (user != null) auth.signOut(); showLogin(); }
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
    EditText field(String hint, int inputType) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(18);
        e.setHint(hint); e.setInputType(inputType); root.addView(e); return e;
    }
    void message(String msg) {
        new AlertDialog.Builder(this).setMessage(msg).setPositiveButton("OK", null).show();
    }
    void showLogin() {
        start(s("Welkom!","Welcome!"));
        root.addView(text(s("Maak een account met je e-mailadres. Je krijgt een e-mail om je adres te bevestigen.", "Create an account with your email address. We will email you a link to verify it."),18,false));
        EditText name = field(s("Je voornaam (bij aanmelden)","Your first name (when registering)"), android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        EditText email = field(s("E-mailadres","Email address"), android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText password = field(s("Wachtwoord (minimaal 6 tekens)","Password (at least 6 characters)"), android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(button(s("Account aanmaken","Create account"), () -> {
            String n=name.getText().toString().trim(), em=email.getText().toString().trim(), pw=password.getText().toString();
            if(n.isEmpty() || em.isEmpty() || pw.length()<6) { message(s("Vul je naam en e-mailadres in. Het wachtwoord moet minstens 6 tekens hebben.","Enter your name and email. Password must be at least 6 characters.")); return; }
            auth.createUserWithEmailAndPassword(em,pw).addOnCompleteListener(this, task -> {
                if(task.isSuccessful()) {
                    prefs.edit().putString("name",n).apply();
                    FirebaseUser user=auth.getCurrentUser();
                    if(user!=null) user.sendEmailVerification().addOnCompleteListener(mailTask -> {
                        auth.signOut();
                        if(mailTask.isSuccessful()) message(s("Je account is aangemaakt! We hebben een bevestigingsmail gestuurd naar ","Your account is created! We sent a verification email to ")+em+s(". Klik op de link in die e-mail en log daarna in.",". Click the link in that email, then log in."));
                        else message(s("Account aangemaakt, maar de e-mail kon niet worden verstuurd. Probeer later opnieuw.","Account created, but the email could not be sent. Please try again later."));
                    });
                } else message(s("Account aanmaken is niet gelukt: ","Could not create account: ")+task.getException().getLocalizedMessage());
            });
        }));
        root.addView(button(s("Inloggen","Log in"), () -> {
            String em=email.getText().toString().trim(), pw=password.getText().toString();
            if(em.isEmpty() || pw.isEmpty()) { message(s("Vul je e-mailadres en wachtwoord in.","Enter your email and password.")); return; }
            auth.signInWithEmailAndPassword(em,pw).addOnCompleteListener(this, task -> {
                if(task.isSuccessful()) {
                    FirebaseUser user=auth.getCurrentUser();
                    if(user!=null && user.isEmailVerified()) showHome();
                    else {
                        if(user!=null) user.sendEmailVerification();
                        auth.signOut();
                        message(s("Bevestig eerst je e-mailadres via de link in je e-mail. We hebben opnieuw een bevestigingsmail gestuurd.","Please verify your email using the link in your inbox. We sent another verification email."));
                    }
                } else message(s("Inloggen is niet gelukt. Controleer je gegevens.","Login failed. Please check your details."));
            });
        }));
        root.addView(button(s("English","Nederlands"), () -> { english=!english; prefs.edit().putBoolean("english",english).apply(); showLogin(); }));
    }
    void showHome() {
        String displayName=prefs.getString("name","");
        start(s("Hallo, ","Hello, ")+displayName+"!");
        root.addView(text(s("Elke stap telt. Kies een uitdaging die vandaag bij je past.","Every step counts. Choose a challenge that feels right today."),18,false));
        root.addView(button(s("Mijn wandeluitdagingen","My walking challenges"), this::showChallenges));
        root.addView(button(s("Mijn voortgang","My progress"), this::showProgress));
        root.addView(button(s("Taal wijzigen: Nederlands / English","Change language: English / Nederlands"), () -> { english=!english; prefs.edit().putBoolean("english",english).apply(); showHome(); }));
        root.addView(button(s("Uitloggen","Log out"), () -> { auth.signOut(); showLogin(); }));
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
