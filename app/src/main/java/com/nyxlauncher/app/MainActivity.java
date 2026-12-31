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
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

public class MainActivity extends Activity {
    private static final int WHITE=0xfff7f2ff, MUTED=0xffc9bfd8, ACCENT=0xffc78cff;
    private static final int PANEL=0xd91a1426, FIELD=0xe6241a32, PURPLE=0xff8b35d1, PURPLE_DARK=0xff57208c;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private TextView gta,result;
    private EditText server,nickname;
    private Button query;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0x99100918);
        getWindow().setNavigationBarColor(0xff100b18);
        getWindow().getDecorView().setSystemUiVisibility(0);

        FrameLayout root=new FrameLayout(this);
        ImageView background=new ImageView(this);
        background.setScaleType(ImageView.ScaleType.CENTER_CROP);
        String imageName=getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE
                ? "backgrounds/nyx-landscape.jpg":"backgrounds/nyx-portrait.jpg";
        try(java.io.InputStream in=getAssets().open(imageName)){
            android.graphics.Bitmap bitmap=BitmapFactory.decodeStream(in);
            if(bitmap==null)throw new IOException("Invalid background image");
            background.setImageDrawable(new BitmapDrawable(getResources(),bitmap));
        }catch(IOException|RuntimeException ignored){
            GradientDrawable fallback=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{0xff100d1c,0xff321347,0xff100d1c});
            background.setBackground(fallback);
        }
        root.addView(background,new FrameLayout.LayoutParams(-1,-1));
        View shade=new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xc9000000,0x550b0612,0xe6100715}));
        root.addView(shade,new FrameLayout.LayoutParams(-1,-1));

        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        LinearLayout page=column();
        page.setPadding(dp(20),dp(20),dp(20),dp(30));
        scroll.addView(page);
        root.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);
        if(Build.VERSION.SDK_INT>=35)scroll.setOnApplyWindowInsetsListener((v,i)->{
            android.graphics.Insets a=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            page.setPadding(dp(20)+a.left,dp(20)+a.top,dp(20)+a.right,dp(30)+a.bottom);
            return i;
        });

        LinearLayout header=new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);
        ImageView logo=new ImageView(this);
        logo.setImageResource(R.drawable.ic_launcher);
        logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        logo.setBackground(round(0xff21152f,dp(18),0x887f42a8,dp(1)));
        logo.setClipToOutline(true);
        header.addView(logo,new LinearLayout.LayoutParams(dp(76),dp(76)));
        LinearLayout brand=column();
        brand.setPadding(dp(14),0,0,0);
        TextView title=text(brand,"NYX",30,WHITE,true);
        title.setLetterSpacing(0.12f);
        TextView subtitle=text(brand,"LAUNCHER  /  MOBILE",11,ACCENT,true);
        subtitle.setLetterSpacing(0.13f);
        header.addView(brand,new LinearLayout.LayoutParams(-2,-2));
        page.addView(header);
        TextView tagline=text(page,getString(R.string.tagline),11,MUTED,true);
        tagline.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams tagP=(LinearLayout.LayoutParams)tagline.getLayoutParams();
        tagP.topMargin=dp(14); tagline.setLayoutParams(tagP);

        LinearLayout play=card(page,"01",getString(R.string.section_client));
        text(play,getString(R.string.client_status),13,MUTED,false);
        Button disabled=actionButton(getString(R.string.play_development),false);
        play.addView(disabled,matchTop());

        LinearLayout device=card(page,"02",getString(R.string.section_device));
        gta=text(device,getString(R.string.checking_android),13,MUTED,false);

        LinearLayout connect=card(page,"03",getString(R.string.section_server_profile));
        text(connect,getString(R.string.server_profile_help),13,MUTED,false);
        server=field(getString(R.string.server_hint));
        server.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        server.setText(getPreferences(MODE_PRIVATE).getString("server",""));
        connect.addView(server,matchTop());
        nickname=field(getString(R.string.nickname_hint));
        nickname.setText(getPreferences(MODE_PRIVATE).getString("nickname",""));
        LinearLayout.LayoutParams fieldP=matchTop(); fieldP.topMargin=dp(10);
        connect.addView(nickname,fieldP);
        Button save=actionButton(getString(R.string.save_profile),true);
        LinearLayout.LayoutParams buttonP=matchTop(); buttonP.topMargin=dp(12);
        connect.addView(save,buttonP); save.setOnClickListener(v->saveProfile());
        query=actionButton(getString(R.string.query_server),false);
        LinearLayout.LayoutParams queryP=matchTop(); queryP.topMargin=dp(8);
        connect.addView(query,queryP); query.setOnClickListener(v->doQuery());
        result=text(connect,"",13,WHITE,false);
        result.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);

        TextView footer=text(page,getString(R.string.footer),10,0xffb7a8c9,true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footP=(LinearLayout.LayoutParams)footer.getLayoutParams();
        footP.topMargin=dp(18); footer.setLayoutParams(footP);
    }

    @Override public void onResume(){
        super.onResume();
        String msg;
        try{
            PackageInfo p=getPackageManager().getPackageInfo("com.rockstargames.gtasa",0);
            msg=getString(R.string.gta_detected)+(p.versionName==null?getString(R.string.not_reported):p.versionName)+getString(R.string.gta_detection_note);
        }catch(PackageManager.NameNotFoundException e){msg=getString(R.string.gta_not_detected);}
        msg+=Build.SUPPORTED_32_BIT_ABIS.length==0?"\n"+getString(R.string.no_32bit_support):"\n"+getString(R.string.abis_32bit)+String.join(", ",Build.SUPPORTED_32_BIT_ABIS)+".";
        gta.setText(msg);
    }
    @Override public void onDestroy(){worker.shutdownNow();super.onDestroy();}

    private void saveProfile(){
        try{
            Build69Profile p=Build69Profile.parse(server.getText().toString(),nickname.getText().toString());
            getPreferences(MODE_PRIVATE).edit().putString("server",p.host+":"+p.port).putString("nickname",p.nick).apply();
            result.setText(getString(R.string.profile_saved));
        }catch(IllegalArgumentException e){result.setText(e.getMessage());}
    }
    private void doQuery(){
        SampQuery.Endpoint e;
        try{e=SampQuery.Endpoint.parse(server.getText().toString());}
        catch(IllegalArgumentException err){server.setError(err.getMessage());return;}
        query.setEnabled(false);result.setText(getString(R.string.querying_server));
        worker.submit(()->{
            String msg;
            try{
                SampQuery.Info i=SampQuery.query(e,3500);
                msg=i.name()+"\n"+getString(R.string.players)+i.players()+"/"+i.capacity()+"\n"+getString(R.string.mode)+i.mode()+"\n"+getString(R.string.language)+i.language()+"\n"+getString(R.string.password)+(i.password()?getString(R.string.yes):getString(R.string.no));
            }catch(SocketTimeoutException err){msg=getString(R.string.udp_no_response);}
            catch(UnknownHostException err){msg=getString(R.string.ipv4_resolution_failed);}
            catch(IOException err){msg=getString(R.string.network_or_samp_error);}
            final String message=msg;
            runOnUiThread(()->{if(!isDestroyed()&&!isFinishing()){result.setText(message);query.setEnabled(true);}});
        });
    }
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout card(LinearLayout parent,String number,String heading){
        LinearLayout box=column();box.setPadding(dp(16),dp(14),dp(16),dp(16));
        box.setBackground(round(PANEL,dp(20),0x557f54a0,dp(1)));
        LinearLayout.LayoutParams p=matchTop();p.topMargin=dp(14);parent.addView(box,p);
        LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
        TextView index=text(line,number,11,ACCENT,true);
        index.setPadding(0,0,dp(10),0);
        TextView label=text(line,heading,14,WHITE,true);
        label.setLetterSpacing(0.045f);
        box.addView(line);
        return box;
    }
    private TextView text(LinearLayout parent,String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        t.setPadding(0,dp(5),0,dp(5));t.setLineSpacing(dp(2),1f);
        if(bold)t.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        parent.addView(t);return t;
    }
    private EditText field(String hint){
        EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(14);
        e.setTextColor(WHITE);e.setHintTextColor(0xffa99ab9);e.setHint(hint);
        e.setPadding(dp(14),dp(12),dp(14),dp(12));
        e.setBackground(round(FIELD,dp(12),0x557e5a91,dp(1)));
        e.setSelectAllOnFocus(false);
        return e;
    }
    private Button actionButton(String label,boolean primary){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);
        b.setTextSize(12);b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        b.setLetterSpacing(0.035f);b.setTextColor(primary?WHITE:0xffe4cfff);
        b.setMinHeight(dp(48));b.setPadding(dp(12),0,dp(12),0);
        b.setBackground(round(primary?PURPLE:PURPLE_DARK,dp(13),0x887f4da0,dp(1)));
        b.setElevation(dp(2));
        if(!primary){b.setBackground(round(0xdd392052,dp(13),0xff8755a0,dp(1)));}
        return b;
    }
    private GradientDrawable round(int fill,int radius,int stroke,int strokeWidth){
        GradientDrawable d=new GradientDrawable();d.setColor(fill);d.setCornerRadius(radius);
        d.setStroke(strokeWidth,stroke);return d;
    }
    private LinearLayout.LayoutParams matchTop(){return new LinearLayout.LayoutParams(-1,-2);}
}
