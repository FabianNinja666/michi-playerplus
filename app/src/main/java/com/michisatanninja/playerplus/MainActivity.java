package com.michisatanninja.playerplus;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;
import org.json.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    EditText m3u, search;
    TextView status, info;
    ListView list;
    PlayerView playerView;
    ExoPlayer player;
    LinearLayout top, bottom, root;
    ArrayList<String> names = new ArrayList<>(), urls = new ArrayList<>();
    ArrayList<String> allNames = new ArrayList<>(), allUrls = new ArrayList<>();
    ArrayAdapter<String> adapter;
    SharedPreferences prefs;
    String curServer = "", curUser = "", curPass = "";
    boolean showPass = false, full = false;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("michi", MODE_PRIVATE);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0014"));
        top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setPadding(42, 44, 42, 10);
        root.addView(top);
        TextView title = text(top, "😈 MICHI SATAN NINJA 🐱", 28, "#FF2E88");
        title.setGravity(Gravity.CENTER);
        TextView sub = text(top, "Pega tu lista M3U y yo hago el resto", 15, "#CCCCCC");
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 8, 0, 22);
        m3u = field(top, "🔗 Pega aquí tu link M3U");
        m3u.setText(prefs.getString("m3u", ""));
        Button enter = button(top, "ENTRAR 🔥");
        info = text(top, "", 15, "#B388FF");
        info.setPadding(0, 18, 0, 0);
        info.setOnClickListener(v -> {
            showPass = !showPass;
            updateInfo();
        });
        status = text(top, "", 15, "#00E676");
        status.setPadding(0, 10, 0, 14);
        player = new ExoPlayer.Builder(this)
            .setMediaSourceFactory(new DefaultMediaSourceFactory(
                new DefaultHttpDataSource.Factory()
                    .setUserAgent("VLC/3.0.20 LibVLC/3.0.20")
                    .setAllowCrossProtocolRedirects(true)
                    .setConnectTimeoutMs(15000)
                    .setReadTimeoutMs(20000)))
            .build();
        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setLayoutParams(new LinearLayout.LayoutParams(-1, 560));
        playerView.setBackgroundColor(Color.BLACK);
        root.addView(playerView);
        player.addListener(new Player.Listener() {
            public void onPlayerError(PlaybackException e) {
                status.setText("⚠️ No respondió: " + e.errorCodeName);
                exitFull();
            }
        });
        bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(42, 10, 42, 30);
        bottom.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(bottom);
        search = field(bottom, "🔎 Buscar canal...");
        search.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable e) { filter(e.toString()); }
            public void beforeTextChanged(CharSequence s,int a,int b,int c) {}
            public void onTextChanged(CharSequence s,int a,int b,int c) {}
        });
        list = new ListView(this);
        list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
        list.setDividerHeight(2);
        adapter = new ArrayAdapter<String>(this,
            android.R.layout.simple_list_item_1, names) {
            public View getView(int p, View v, ViewGroup parent) {
                TextView t = (TextView) super.getView(p, v, parent);
                t.setTextColor(Color.WHITE);
                t.setTextSize(18);
                t.setPadding(28, 28, 28, 28);
                t.setBackgroundColor(Color.parseColor("#1E0633"));
                return t;
            }
        };
        list.setAdapter(adapter);
        bottom.addView(list);
        list.setOnItemClickListener((p,v,pos,id) -> {
            status.setText("▶ " + names.get(pos));
            player.setMediaItem(MediaItem.fromUri(Uri.parse(urls.get(pos))));
            player.prepare();
            player.play();
            enterFull();
        });
        enter.setOnClickListener(v -> start());
        setContentView(root);
    }

    void enterFull() {
        full = true;
        top.setVisibility(View.GONE);
        bottom.setVisibility(View.GONE);
        playerView.setLayoutParams(new LinearLayout.LayoutParams(-1, -1));
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    void exitFull() {
        if (!full) return;
        full = false;
        top.setVisibility(View.VISIBLE);
        bottom.setVisibility(View.VISIBLE);
        playerView.setLayoutParams(new LinearLayout.LayoutParams(-1, 560));
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }

    public void onBackPressed() {
        if (full) {
            player.pause();
            exitFull();
        } else super.onBackPressed();
    }

    protected void onDestroy() {
        super.onDestroy();
        if (player != null) player.release();
    }

    void updateInfo() {
        if (curUser.isEmpty()) return;
        info.setText("🌐 Servidor: " + curServer +
            "\n👤 Usuario: " + curUser +
            "\n🔑 Clave: " + (showPass ? curPass : "••••••••") +
            (showPass ? "   🙈 Ocultar" : "   👁️ Mostrar"));
    }

    TextView text(LinearLayout r, String s, int size, String color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(Color.parseColor(color));
        t.setTypeface(null, 1);
        r.addView(t);
        return t;
    }

    EditText field(LinearLayout r, String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(Color.GRAY);
        e.setTextColor(Color.WHITE);
        e.setPadding(32, 28, 32, 28);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1E0633"));
        bg.setCornerRadius(28);
        bg.setStroke(2, Color.parseColor("#7B1FA2"));
        e.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 10, 0, 10);
        e.setLayoutParams(lp);
        r.addView(e);
        return e;
    }

    Button button(LinearLayout r, String s) {
        Button btn = new Button(this);
        btn.setText(s);
        btn.setTextSize(19);
        btn.setTextColor(Color.WHITE);
        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{Color.parseColor("#7B1FA2"),
                      Color.parseColor("#FF2E88")});
        bg.setCornerRadius(32);
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 145);
        lp.setMargins(0, 14, 0, 6);
        btn.setLayoutParams(lp);
        r.addView(btn);
        return btn;
    }

    void filter(String q) {
        names.clear(); urls.clear();
        q = q.toLowerCase();
        for (int i = 0; i < allNames.size(); i++) {
            if (allNames.get(i).toLowerCase().contains(q)) {
                names.add(allNames.get(i));
                urls.add(allUrls.get(i));
            }
        }
        adapter.notifyDataSetChanged();
    }

    String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection)
