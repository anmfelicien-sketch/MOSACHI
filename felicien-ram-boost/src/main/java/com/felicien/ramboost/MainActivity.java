package com.felicien.ramboost;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.StatFs;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(7, 16, 34);
    private final int panel = Color.rgb(20, 36, 62);
    private final int cyan = Color.rgb(70, 196, 255);
    private TextView ramValue, freeValue, storageValue, choiceLabel;
    private int selectedGb = 2;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(30), dp(22), dp(24));
        root.setBackgroundColor(bg);

        TextView title = label("FELICIEN RAM BOOST", 25, Color.WHITE, true);
        root.addView(title);
        TextView subtitle = label("GESTION INTELLIGENTE DE LA MÉMOIRE", 12, cyan, true);
        LinearLayout.LayoutParams sl = lp(-1,-2); sl.topMargin=dp(7); sl.bottomMargin=dp(24);
        root.addView(subtitle,sl);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20),dp(20),dp(20),dp(20));
        card.setBackgroundColor(panel);
        card.addView(label("RAM PHYSIQUE",13,cyan,true));
        ramValue = label("--",34,Color.WHITE,true);
        LinearLayout.LayoutParams rv=lp(-1,-2);rv.topMargin=dp(8);card.addView(ramValue,rv);
        freeValue = label("Disponible : --",15,Color.LTGRAY,false);
        LinearLayout.LayoutParams fv=lp(-1,-2);fv.topMargin=dp(8);card.addView(freeValue,fv);
        storageValue = label("Stockage libre : --",15,Color.LTGRAY,false);
        LinearLayout.LayoutParams st=lp(-1,-2);st.topMargin=dp(12);card.addView(storageValue,st);
        root.addView(card);

        TextView choose = label("CHOISIS TON ESPACE VIRTUEL SOUHAITÉ",14,Color.WHITE,true);
        LinearLayout.LayoutParams cl=lp(-1,-2);cl.topMargin=dp(25);cl.bottomMargin=dp(12);root.addView(choose,cl);
        int[] values={1,2,4,6,8,10};
        for(int row=0;row<2;row++){
            LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);
            for(int col=0;col<3;col++){
                int gb=values[row*3+col];
                Button b=new Button(this);b.setText(gb+" Go");b.setTextSize(13);
                b.setOnClickListener(v->{selectedGb=gb;choiceLabel.setText("Choix : "+gb+" Go");Toast.makeText(this,"Choix enregistré : "+gb+" Go",Toast.LENGTH_SHORT).show();});
                LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(52),1);bp.setMargins(dp(3),dp(3),dp(3),dp(3));line.addView(b,bp);
            }
            root.addView(line);
        }
        choiceLabel=label("Choix : 2 Go",16,cyan,true);
        LinearLayout.LayoutParams q=lp(-1,-2);q.topMargin=dp(12);root.addView(choiceLabel,q);

        Button info=new Button(this);info.setText("VOIR LES OPTIONS MÉMOIRE ANDROID");
        info.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_SETTINGS));}catch(Exception e){}});
        LinearLayout.LayoutParams il=lp(-1,dp(54));il.topMargin=dp(20);root.addView(info,il);

        TextView warning=label("IMPORTANT : sans root, Android ne permet pas à cette application d'activer un fichier de stockage comme vraie RAM. Le choix ci-dessus sert de réglage indicatif ; aucune RAM supplémentaire n'est créée.",13,Color.rgb(255,205,110),false);
        warning.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams wl=lp(-1,-2);wl.topMargin=dp(18);root.addView(warning,wl);
        setContentView(root);
        refresh();
    }

    @Override protected void onResume(){super.onResume();if(ramValue!=null)refresh();}
    private void refresh(){
        ActivityManager am=(ActivityManager)getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);
        long total=mi.totalMem,avail=mi.availMem;
        ramValue.setText(String.format(Locale.getDefault(),"%.2f Go",total/1073741824.0));
        freeValue.setText(String.format(Locale.getDefault(),"Disponible : %.2f Go",avail/1073741824.0));
        StatFs fs=new StatFs(getFilesDir().getAbsolutePath());
        storageValue.setText(String.format(Locale.getDefault(),"Stockage libre : %.2f Go",fs.getAvailableBytes()/1073741824.0));
    }
    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
}
