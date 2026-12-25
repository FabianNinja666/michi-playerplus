package com.michisatanninja.playerplus;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    EditText server, user, pass, m3u;
    TextView status;
    ListView list;
    VideoView video;
    ArrayList<String> names = new ArrayList<>();
    ArrayList<String> urls = new ArrayList<>();
    ArrayAdapter<String> adapter;
    String base, usr, pwd;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 36, 36, 36);
        root.setBackgroundColor(Color.BLACK);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("😈 Michi Satan Ninja 🐱");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        root.addView(title);

        server = field(root, "Servidor Xtream  http://ejemplo.com:8080");
        user = field(root, "Usuario");
        pass = field(root, "Clave");
        pass.setInputType(129);

        Button check = button(root, "CHECK ✅");
        Button live = button(root, "CARGAR CANALES 📺");

        m3u = field(root, "O pega link M3U");
        Button loadM3u = button(root, "CARGAR M3U");

        status = new TextView(this);
        status.setTextColor(Color.GREEN);
        status.setPadding(0, 20, 0, 20);
        root.addView(status);

        video = new VideoView(this);
        video.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 600));
        video.setMediaController(new MediaController(this));
        root.addView(video);

        list = new ListView(this);
        list.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 1200));
        adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_list_item_1, names);
        list.setAdapter(adapter);
        root.addView(list);

        list.setOnItemClickListener((p, v, pos, id) -> {
            status.setText("▶ " + names.get(pos));
            video.setVideoURI(Uri.parse(urls.get(pos)));
            video.start();
        });

        check.setOnClickListener(v -> xtream(false));
        live.setOnClickListener(v -> xtream(true));
        loadM3u.setOnClickListener(v -> loadM3u());
        setContentView(scroll);
    }

    EditText field(LinearLayout r, String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(Color.GRAY);
        e.setTextColor(Color.WHITE);
        r.addView(e);
        return e;
    }

    Button button(LinearLayout r, String text) {
        Button btn = new Button(this);
        btn.setText(text);
        r.addView(btn);
        return btn;
    }

    String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(20000);
        c.setRequestProperty("User-Agent", "MichiSatanNinja/1.0");
        BufferedReader br = new BufferedReader(
            new InputStreamReader(c.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        return sb.toString();
    }

    void xtream(boolean channels) {
        base = server.getText().toString().trim().replaceAll("/+$", "");
        usr = user.getText().toString().trim();
        pwd = pass.getText().toString().trim();
        if (base.isEmpty() || usr.isEmpty()) {
            status.setText("Pon servidor y usuario, Michi");
            return;
        }
        status.setText("Chequeando... 😈");
        new Thread(() -> {
            try {
                String api = base + "/player_api.php?username=" +
                    URLEncoder.encode(usr, "UTF-8") + "&password=" +
                    URLEncoder.encode(pwd, "UTF-8");
                JSONObject info = new JSONObject(get(api))
                    .getJSONObject("user_info");
                String exp = info.optString("exp_date", "0");
                String fecha = exp.equals("null") || exp.equals("0")
                    ? "Sin vencimiento"
                    : new SimpleDateFormat("dd/MM/yyyy", Locale.US)
                        .format(new Date(Long.parseLong(exp) * 1000));
                String msg = "Estado: " + info.optString("status") +
                    "\nVence: " + fecha +
                    "\nConexiones: " + info.optString("active_cons") +
                    "/" + info.optString("max_connections") +
                    "\nPrueba: " + info.optString("is_trial");
                if (channels) {
                    JSONArray arr = new JSONArray(
                        get(api + "&action=get_live_streams"));
                    names.clear(); urls.clear();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject ch = arr.getJSONObject(i);
                        names.add(ch.optString("name"));
                        urls.add(base + "/live/" + usr + "/" + pwd +
                            "/" + ch.optString("stream_id") + ".m3u8");
                    }
                }
                runOnUiThread(() -> {
                    status.setText(msg);
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                    status.setText("❌ No responde: " + e.getMessage()));
            }
        }).start();
    }

    void loadM3u() {
        String url = m3u.getText().toString().trim();
        status.setText("Cargando M3U... 😈");
        new Thread(() -> {
            try {
                String data = get(url);
                names.clear(); urls.clear();
                String name = "Canal";
                for (String line : data.split("\n")) {
                    line = line.trim();
                    if (line.startsWith("#EXTINF")) {
                        int i = line.lastIndexOf(",");
                        if (i >= 0) name = line.substring(i + 1);
                    } else if (line.startsWith("http")) {
                        names.add(name);
                        urls.add(line);
                    }
                }
                runOnUiThread(() -> {
                    status.setText("✅ " + names.size() + " canales");
                    adapter.notifyDataSetChanged();
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                    status.setText("❌ " + e.getMessage()));
            }
        }).start();
    }
}
