package com.nyxlauncher.app;

import android.app.Activity;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class MainActivity extends Activity {
    private static final int BG=0xff100e1b, CARD=0xdd201a30, WHITE=0xfff7f2ff, MUTED=0xffd2c6e4, ACCENT=0xffd1afff;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TextView gta, result;
    private EditText server, nickname;
    private Button query;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xff160d22); getWindow().setNavigationBarColor(0xff160d22);

        FrameLayout root=new FrameLayout(this);
        root.setBackgroundColor(BG);
        ImageView background=new ImageView(this);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        String imageName=getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE
                ? "backgrounds/nyx-landscape.jpg" : "backgrounds/nyx-portrait.jpg";
        try (java.io.InputStream in=getAssets().open(imageName)) {
            android.graphics.Bitmap bitmap=BitmapFactory.decodeStream(in);
            if(bitmap==null) throw new IOException("Invalid background image: "+imageName);
            background.setImageDrawable(new BitmapDrawable(getResources(),bitmap));
        } catch (IOException | RuntimeException ignored) {
            // Keep a clean purple fallback until the artwork assets are present.
            GradientDrawable fallback=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{0xff100d1c,0xff321347,0xff100d1c});
            background.setBackground(fallback);
        }
        root.addView(background,new FrameLayout.LayoutParams(-1,-1));

        View shade=new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xb8000000,0x660b0612,0xb8000000}));
        root.addView(shade,new FrameLayout.LayoutParams(-1,-1));

        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(Color.TRANSPARENT); scroll.setFillViewport(true);
        LinearLayout page=column(); page.setPadding(dp(20),dp(24),dp(20),dp(26)); scroll.addView(page);
        root.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        if(Build.VERSION.SDK_INT>=35) scroll.setOnApplyWindowInsetsListener((v,i)->{
            android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            page.setPadding(dp(20)+a.left,dp(24)+a.top,dp(20)+a.right,dp(26)+a.bottom); return i;
        });
        ImageView logo=new ImageView(this); logo.setImageResource(R.drawable.ic_nyx);
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        page.addView(logo,new LinearLayout.LayoutParams(dp(68),dp(68)));
        text(page,"NYX LAUNCHER",30,WHITE,true);
        text(page,"SA-MP / GTA SAN ANDREAS 2.00",13,ACCENT,true);
        LinearLayout play=card(page,"01  /  Cliente integrado");
        text(play,"Prévia: o motor multiplayer ainda não está integrado. Esta versão não abre outro launcher.",15,MUTED,false);
        Button disabled=new Button(this); disabled.setText("Jogar · indisponível"); disabled.setEnabled(false); play.addView(disabled);
        LinearLayout device=card(page,"02  /  Diagnóstico do GTA");
        gta=text(device,"",15,MUTED,false);
        LinearLayout connect=card(page,"03  /  Perfil e consulta de servidor");
        text(connect,"Consulta o status por UDP. Não entra no servidor.",14,MUTED,false);
        server=new EditText(this); server.setId(601); server.setSingleLine(true); server.setTextColor(WHITE); server.setHintTextColor(MUTED);
        server.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI); server.setHint("servidor.exemplo:7777");
        server.setText(getPreferences(MODE_PRIVATE).getString("server", "")); connect.addView(server);
        nickname=new EditText(this); nickname.setId(602); nickname.setSingleLine(true); nickname.setTextColor(WHITE); nickname.setHintTextColor(MUTED);
        nickname.setHint("Nickname"); nickname.setText(getPreferences(MODE_PRIVATE).getString("nickname","")); connect.addView(nickname);
        Button save=new Button(this); save.setText("Salvar perfil"); save.setOnClickListener(v->saveProfile()); connect.addView(save);
        query=new Button(this); query.setText("Consultar servidor"); query.setOnClickListener(v->doQuery()); connect.addView(query);
        result=text(connect,"",15,WHITE,false); result.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    }
    @Override public void onResume() {
        super.onResume();
        String msg;
        try {
            PackageInfo p=getPackageManager().getPackageInfo("com.rockstargames.gtasa",0);
            msg="GTA detectado · versão " + (p.versionName == null ? "não informada" : p.versionName) + ". Detectar o app não dá acesso ao motor.";
        } catch (PackageManager.NameNotFoundException e) {
            msg="GTA oficial não detectado neste perfil Android.";
        }
        msg+=Build.SUPPORTED_32_BIT_ABIS.length == 0 ? "\nAndroid sem suporte a apps de 32 bits." : "\nABIs de 32 bits: " + String.join(", ",Build.SUPPORTED_32_BIT_ABIS) + ".";
        gta.setText(msg);
    }
    @Override public void onDestroy() { worker.shutdownNow(); super.onDestroy(); }
    private void saveProfile() {
        try {
            Build69Profile p=Build69Profile.parse(server.getText().toString(),nickname.getText().toString());
            getPreferences(MODE_PRIVATE).edit().putString("server",p.host+":"+p.port).putString("nickname",p.nick).apply();
            result.setText("Perfil salvo no Nyx. Não inicia o multiplayer.");
        } catch (IllegalArgumentException e) { result.setText(e.getMessage()); }
    }
    private void doQuery() {
        SampQuery.Endpoint e;
        try { e=SampQuery.Endpoint.parse(server.getText().toString()); }
        catch (IllegalArgumentException err) { server.setError(err.getMessage()); return; }
        query.setEnabled(false); result.setText("Consultando…");
        worker.submit(()->{
            String msg;
            try {
                SampQuery.Info i=SampQuery.query(e,3500);
                msg=i.name()+"\nJogadores: "+i.players()+"/"+i.capacity()+"\nModo: "+i.mode()+"\nIdioma: "+i.language()+"\nSenha: "+(i.password()?"sim":"não");
            } catch(SocketTimeoutException err) { msg="Sem resposta UDP. O servidor pode bloquear consultas ou estar indisponível."; }
            catch(UnknownHostException err) { msg="Não foi possível resolver um IPv4 para esse endereço."; }
            catch(IOException err) { msg="Falha de rede ou resposta SA-MP inválida."; }
            final String message=msg;
            runOnUiThread(()->{ if(!isDestroyed()&&!isFinishing()){ result.setText(message); query.setEnabled(true); }});
        });
    }
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l;}
    private LinearLayout card(LinearLayout parent,String title){
        LinearLayout l=column(); l.setPadding(dp(16),dp(12),dp(16),dp(14));
        GradientDrawable g=new GradientDrawable(); g.setColor(CARD); g.setCornerRadius(dp(16)); l.setBackground(g);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(14); parent.addView(l,p); text(l,title,17,ACCENT,true); return l;
    }
    private TextView text(LinearLayout parent,String s,int size,int color,boolean bold){
        TextView v=new TextView(this); v.setText(s); v.setTextSize(size); v.setTextColor(color); v.setPadding(0,dp(4),0,dp(4));
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD); parent.addView(v); return v;
    }
}
