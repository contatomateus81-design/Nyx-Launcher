package com.nyxlauncher.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;
import java.util.Arrays;

public final class GameBridge {
    private static final String PREFS = "nyx_game_profile";
    private static final String BOOT = "com.fastman92.main_activity_launcher.MainActivity";
    private static boolean configured;
    private GameBridge() {}
    private static SharedPreferences profile(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    static void start(Activity ui, Build69Profile p) {
        if (!Arrays.asList(Build.SUPPORTED_32_BIT_ABIS).contains("armeabi-v7a"))
            throw new IllegalStateException("Este cliente exige ARMv7.");
        if (configured)
            throw new IllegalStateException("Encerre o Nyx completamente para iniciar outro perfil.");
        if (!profile(ui).edit().putString("host", p.host).putString("nick", p.nick)
                .putInt("port", p.port).commit())
            throw new IllegalStateException("Não foi possível gravar o perfil.");
        ui.startActivity(new Intent().setClassName(ui.getPackageName(), BOOT));
    }
    // Called by the original game Activity before its surface/lifecycle starts.
    public static synchronized void beforeGame(Activity game) {
        if (configured) return;
        try {
            SharedPreferences p = profile(game);
            Build69Profile validated = Build69Profile.parse(p.getString("host", "") + ":" +
                    p.getInt("port", 0), p.getString("nick", ""));
            System.loadLibrary("samp");
            if (!validated.configureLoadedClient())
                throw new IllegalStateException("Cliente rejeitou o perfil.");
            configured = true;
            Log.i("NyxGame", "Build 69 carregado; perfil aceito. Ainda não conectado.");
        } catch (RuntimeException | LinkageError e) {
            Log.e("NyxGame", "Falha na inicialização SA-MP", e);
            Toast.makeText(game, "SA-MP não inicializado. Veja NyxGame no logcat.", Toast.LENGTH_LONG).show();
        }
    }
}
