package com.michisatanninja.playerplus;
import android.app.Activity;
import android.content.*;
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
EditText m3u,search,nombre; TextView status,info; ListView list;
PlayerView playerView; ExoPlayer player;
LinearLayout top,bottom,multi,root; ScrollView sc;
EditText[] multiFields=new EditText[5];
TextView[] multiStatus=new TextView[5];
ArrayList<String> names=new ArrayList<>(),urls=new ArrayList<>();
ArrayList<String> allNames=new ArrayList<>(),allUrls=new ArrayList<>();
ArrayList<String> icons=new ArrayList<>(),allIcons=new ArrayList<>();
java.util.HashMap<String,android.graphics.Bitmap> logoCache=new java.util.HashMap<>();
  ArrayAdapter<String> adapter; SharedPreferences prefs;
String curServer="",curUser="",curPass="";
String scanText="",scanImgInfo="";
boolean showPass=false,full=false,entered=false;
  java.util.HashSet<String> favs=new java.util.HashSet<>();
protected void onCreate(Bundle b){
super.onCreate(b);
prefs=getSharedPreferences("michi",MODE_PRIVATE);
  String fv=prefs.getString("favs","");if(!fv.isEmpty())favs.addAll(java.util.Arrays.asList(fv.split("\n")));
root=new LinearLayout(this);
root.setOrientation(LinearLayout.VERTICAL);
root.setBackgroundColor(Color.parseColor("#000000"));
top=new LinearLayout(this);
top.setOrientation(LinearLayout.VERTICAL);
top.setPadding(42,44,42,10); root.addView(top);
ImageView portada=new ImageView(this);
portada.setImageResource(R.drawable.portada);
portada.setScaleType(ImageView.ScaleType.CENTER_CROP);
portada.setAdjustViewBounds(false);
root.addView(portada,new LinearLayout.LayoutParams(-1,1500));
TextView flecha=new TextView(this);
flecha.setText("➜");
flecha.setTextSize(80);
flecha.setTextColor(Color.parseColor("#FF2E9A"));
flecha.setGravity(Gravity.CENTER);
root.addView(flecha);
top.setVisibility(android.view.View.GONE);
flecha.setOnClickListener(v->checkKey(portada,flecha));
portada.setOnClickListener(v->checkKey(portada,flecha));
  TextView title=text(top,"😈 MICHI SATAN NINJA 🐱",28,"#FF2E88");
title.setGravity(Gravity.CENTER);
TextView sub=text(top,"Pega tu lista M3U y yo hago el resto",15,"#CCCCCC");
sub.setGravity(Gravity.CENTER); sub.setPadding(0,8,0,22);
nombre=field(top,"🥷 ¿Quién escanea? Ej: Michi Satán Ninja");
nombre.setText(prefs.getString("nombre","Michi Satán Ninja"));
m3u=field(top,"🔗 Pega aquí tu link M3U");
m3u.setText(prefs.getString("m3u",""));
EditText host=field(top,"📺 Host Ej: servidor.com:8080");
EditText userTv=field(top,"👤 Usuario");
EditText passTv=field(top,"🔑 Clave");
Button armar=button(top,"📺 ARMAR LINK");armar.setVisibility(View.GONE);
armar.setOnClickListener(v->{String h=host.getText().toString().trim(); if(!h.startsWith("http"))h="http://"+h; m3u.setText(h+"/get.php?username="+userTv.getText().toString().trim()+"&password="+passTv.getText().toString().trim()+"&type=m3u_plus&output=ts"); status.setText("📺 Link armado, toca ENTRAR 🔥");});
Button partir=button(top,"✂️ PARTIR LINK");
partir.setOnClickListener(v->{try{String s=m3u.getText().toString().trim(); host.setText(s.substring(s.indexOf("://")+3,s.indexOf("/get.php"))); userTv.setText(s.split("username=")[1].split("&")[0]); passTv.setText(s.split("password=")[1].split("&")[0]); status.setText("✂️ Link partido en Host, Usuario y Clave");}catch(Exception e){status.setText("⚠️ Ese link no se pudo partir");}});
  Button enter=button(top,"ENTRAR 🔥");
Button img=button(top,"📋 COPIAR ARBOLITO NINJA");
Button multiBtn=button(top,"🔥 PROBAR 5 LISTAS");

  img.setOnClickListener(v->copyTree());
  img.setVisibility(android.view.View.GONE);
info=text(top,"",15,"#B388FF"); info.setPadding(0,18,0,0);
info.setOnClickListener(v->{showPass=!showPass;updateInfo();});
  info.setVisibility(android.view.View.GONE);
status=text(top,"",15,"#00E676"); status.setPadding(0,10,0,14);
player=new ExoPlayer.Builder(this).setMediaSourceFactory(
new DefaultMediaSourceFactory(new DefaultHttpDataSource.Factory()
.setUserAgent("VLC/3.0.20 LibVLC/3.0.20")
.setAllowCrossProtocolRedirects(true)
.setConnectTimeoutMs(15000).setReadTimeoutMs(20000))).build();
playerView=new PlayerView(this); playerView.setPlayer(player);
playerView.setLayoutParams(new LinearLayout.LayoutParams(-1,560));
playerView.setBackgroundColor(Color.BLACK); root.addView(playerView);
player.addListener(new Player.Listener(){
public void onPlayerError(PlaybackException e){
status.setText("⚠️ No respondió:"+e.getErrorCodeName()); exitFull();}});
bottom=new LinearLayout(this);
bottom.setOrientation(LinearLayout.VERTICAL);
bottom.setPadding(42,10,42,30);
bottom.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
root.addView(bottom);
playerView.setVisibility(View.GONE);bottom.setVisibility(View.GONE);
  search=field(bottom,"🔎 Buscar canal...");
search.addTextChangedListener(new TextWatcher(){
public void afterTextChanged(Editable e){filter(e.toString());}
public void beforeTextChanged(CharSequence s,int a,int b,int c){}
public void onTextChanged(CharSequence s,int a,int b,int c){}});
list=new ListView(this);
list.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
list.setDividerHeight(2);
adapter=new ArrayAdapter<String>(this,
android.R.layout.simple_list_item_1,names){
public View getView(int p,View v,ViewGroup parent){
LinearLayout row=new LinearLayout(MainActivity.this);
row.setOrientation(LinearLayout.HORIZONTAL);
row.setGravity(Gravity.CENTER_VERTICAL);
row.setPadding(20,14,20,14);
row.setBackgroundColor(Color.parseColor("#1E0633"));
ImageView im=new ImageView(MainActivity.this);
im.setLayoutParams(new LinearLayout.LayoutParams(150,100));
im.setScaleType(ImageView.ScaleType.FIT_CENTER);
row.addView(im);
TextView t=new TextView(MainActivity.this);
t.setText((p<urls.size()&&favs.contains(urls.get(p))?"⭐ ":"")+names.get(p));
t.setTextColor(Color.WHITE); t.setTextSize(18);
t.setPadding(24,0,0,0); row.addView(t);
String ic=p<icons.size()?icons.get(p):"";
im.setTag(ic);
if(logoCache.containsKey(ic))im.setImageBitmap(logoCache.get(ic));
else if(ic.startsWith("http"))new Thread(()->{try{
android.graphics.Bitmap bm=android.graphics.BitmapFactory.decodeStream(new URL(ic).openStream());
if(bm!=null){logoCache.put(ic,bm);
runOnUiThread(()->{if(ic.equals(im.getTag()))im.setImageBitmap(bm);});}
}catch(Exception e){}}).start();
return row;}};
  list.setAdapter(adapter); bottom.addView(list);
list.setOnItemClickListener((p,v,pos,id)->{
status.setText("▶ "+names.get(pos));
player.setMediaItem(MediaItem.fromUri(Uri.parse(urls.get(pos))));
player.prepare(); player.play(); enterFull();});
  list.setOnItemLongClickListener((p,v,pos,id)->{
String u=urls.get(pos);
if(favs.contains(u)){favs.remove(u);Toast.makeText(this,"☆ Quitado de favoritos",Toast.LENGTH_SHORT).show();}
else{favs.add(u);Toast.makeText(this,"⭐ ¡Favorito!",Toast.LENGTH_SHORT).show();}
prefs.edit().putString("favs",String.join("\n",favs)).apply();
adapter.notifyDataSetChanged();return true;});
  
enter.setOnClickListener(v->start());
buildMulti(root);
multiBtn.setOnClickListener(v->showMulti());
sc=new ScrollView(this); root.removeView(top); top.setVisibility(View.VISIBLE); sc.addView(top); sc.setVisibility(View.GONE); root.addView(sc,0,new LinearLayout.LayoutParams(-1,0,1)); setContentView(root);}

void enterFull(){full=true; entered=true; root.getChildAt(0).setVisibility(View.GONE); bottom.setVisibility(View.GONE); if(playerView.getParent()==null)root.addView(playerView); playerView.setLayoutParams(new LinearLayout.LayoutParams(-1,-1)); setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE); getWindow().addFlags(1024); if(getActionBar()!=null)getActionBar().hide();}



void exitFull(){if(!full)return; full=false;
bottom.setVisibility(View.VISIBLE);
if(allNames.isEmpty())root.getChildAt(0).setVisibility(View.VISIBLE);
playerView.setLayoutParams(new LinearLayout.LayoutParams(-1,560));
setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);}
public void onBackPressed(){
if(full){player.pause();exitFull();}
else if(multi.getVisibility()==View.VISIBLE)showMain();
else if(entered&&sc.getVisibility()==View.GONE)root.getChildAt(0).setVisibility(View.VISIBLE);
else super.onBackPressed();}
protected void onDestroy(){super.onDestroy();
if(player!=null)player.release();}
void updateInfo(){if(curUser.isEmpty())return;
info.setText("🌐 Servidor: "+curServer+"\n👤 Usuario: "+curUser+
"\n🔑 Clave: "+(showPass?curPass:"••••••••")+
(showPass?"   🙈 Ocultar":"   👁️ Mostrar"));}
TextView text(LinearLayout r,String s,int size,String color){
TextView t=new TextView(this); t.setText(s); t.setTextSize(size);
t.setTextColor(Color.parseColor(color)); t.setTypeface(null,1);
r.addView(t); return t;}
EditText field(LinearLayout r,String hint){
EditText e=new EditText(this); e.setHint(hint);
e.setHintTextColor(Color.GRAY); e.setTextColor(Color.WHITE);
e.setPadding(32,28,32,28);
GradientDrawable bg=new GradientDrawable();
bg.setColor(Color.parseColor("#1E0633")); bg.setCornerRadius(28);
bg.setStroke(2,Color.parseColor("#7B1FA2")); e.setBackground(bg);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
lp.setMargins(0,10,0,10); e.setLayoutParams(lp);
r.addView(e); return e;}
Button button(LinearLayout r,String s){
Button btn=new Button(this); btn.setText(s); btn.setTextSize(19);
btn.setTextColor(Color.WHITE);
GradientDrawable bg=new GradientDrawable(
GradientDrawable.Orientation.LEFT_RIGHT,
new int[]{Color.parseColor("#7B1FA2"),Color.parseColor("#FF2E88")});
bg.setCornerRadius(32); btn.setBackground(bg);
LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,145);
lp.setMargins(0,14,0,6); btn.setLayoutParams(lp);
r.addView(btn); return btn;}
  void filter(String q){names.clear(); urls.clear(); icons.clear();
q=q.toLowerCase();
for(int i=0;i<allNames.size();i++){
if(q.contains("⭐")?favs.contains(allUrls.get(i)):allNames.get(i).toLowerCase().contains(q)){
names.add(allNames.get(i)); urls.add(allUrls.get(i));
icons.add(i<allIcons.size()?allIcons.get(i):"");}}
adapter.notifyDataSetChanged();}
String get(String url)throws Exception{
HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
c.setConnectTimeout(15000); c.setReadTimeout(30000);
c.setRequestProperty("User-Agent","VLC/3.0.20 LibVLC/3.0.20");
BufferedReader br=new BufferedReader(
new InputStreamReader(c.getInputStream()));
StringBuilder sb=new StringBuilder(); String line;
while((line=br.readLine())!=null)sb.append(line);
return sb.toString();}
String param(String query,String key)throws Exception{
if(query==null)return "";
for(String pair:query.split("&")){
String[] kv=pair.split("=",2);
if(kv.length==2&&kv[0].equals(key))
return URLDecoder.decode(kv[1],"UTF-8");}
return "";}
void start(){
String link=m3u.getText().toString().trim();
if(link.isEmpty()){status.setText("Pega tu link M3U, Michi");return;}
prefs.edit().putString("m3u",link).apply();
status.setText("Descomponiendo tu lista... 😈");
new Thread(()->{try{
URL u=new URL(link);
String user=param(u.getQuery(),"username");
String pass=param(u.getQuery(),"password");
int port=u.getPort();
String server=u.getProtocol()+"://"+u.getHost()+
(port>0?":"+port:"");
if(user.isEmpty()){loadM3u(link);return;}
curServer=server; curUser=user; curPass=pass;
runOnUiThread(()->updateInfo());
String api=server+"/player_api.php?username="+
URLEncoder.encode(user,"UTF-8")+"&password="+
URLEncoder.encode(pass,"UTF-8");
JSONObject userInfo=new JSONObject(get(api))
.getJSONObject("user_info");
String exp=userInfo.optString("exp_date","0");
String fecha=exp.equals("null")||exp.equals("0")?
"Sin vencimiento":new SimpleDateFormat("dd/MM/yyyy",Locale.US)
.format(new Date(Long.parseLong(exp)*1000));
JSONArray arr=new JSONArray(get(api+"&action=get_live_streams"));
ArrayList<String> n=new ArrayList<>(),l=new ArrayList<>(),ic=new ArrayList<>();
for(int i=0;i<arr.length();i++){
JSONObject ch=arr.getJSONObject(i);
n.add("📺 "+ch.optString("name"));ic.add(ch.optString("stream_icon"));
l.add(server+"/live/"+user+"/"+pass+"/"+
ch.optString("stream_id")+".ts");}
String msg="✅ "+userInfo.optString("status")+
"  •  Vence "+fecha+"  •  "+
userInfo.optString("active_cons")+"/"+
userInfo.optString("max_connections")+
" conexiones\n"+n.size()+" canales cargados";
runOnUiThread(()->{allNames=n;allUrls=l;allIcons=ic;
search.setText("");filter("");status.setText(msg);
sc.setVisibility(View.GONE);playerView.setVisibility(View.VISIBLE);bottom.setVisibility(View.VISIBLE);});
}catch(Exception e){
runOnUiThread(()->status.setText("❌ "+e.getMessage()));}
}).start();}
void loadM3u(String link)throws Exception{
HttpURLConnection c=(HttpURLConnection)new URL(link).openConnection();
c.setConnectTimeout(15000); c.setReadTimeout(30000);
c.setRequestProperty("User-Agent","VLC/3.0.20 LibVLC/3.0.20");
BufferedReader br=new BufferedReader(
new InputStreamReader(c.getInputStream()));
ArrayList<String> n=new ArrayList<>(),l=new ArrayList<>();
String line,name="Canal";
while((line=br.readLine())!=null&&n.size()<8000){
line=line.trim();
if(line.startsWith("#EXTINF")){
int i=line.lastIndexOf(",");
if(i>=0)name=line.substring(i+1);}
else if(line.startsWith("http")){
n.add("📺 "+name); l.add(line);}}
runOnUiThread(()->{allNames=n;allUrls=l;
search.setText("");filter("");
info.setText("🌐 Lista M3U directa");
status.setText("✅ "+n.size()+" canales");
sc.setVisibility(View.GONE);playerView.setVisibility(View.VISIBLE);bottom.setVisibility(View.VISIBLE);});}
void copyTree(){
String quien=nombre.getText().toString().trim();
if(quien.isEmpty())quien="Michi Satán Ninja";
prefs.edit().putString("nombre",quien).apply();
String fecha=new SimpleDateFormat("dd/MM/yyyy").format(new Date());
String t="╭───✦ 彡★ ɴɪɴᴊᴀ 彡★\n"
+"├● 🥷 ɴᴏᴍʙʀᴇ : "+quien+"\n"
+"├● 👑 ᴄᴏᴍᴜɴɪᴅᴀᴅ : NINJA\n"
+"├● 🏫 ᴇꜱᴄᴜᴇʟᴀ : SCHOOL NINJA\n"
+"├● 📺 ᴄᴀɴᴀʟᴇꜱ : "+allNames.size()+"\n"
+"├● 📅 ꜰᴇᴄʜᴀ : "+fecha+"\n"
+"╰───✦ 🥷 ᴀᴩᴩ ʙʏ ɴɪɴᴊᴀ 🌝";
android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
cm.setPrimaryClip(ClipData.newPlainText("ninja",t));
status.setText("✅ Arbolito copiado, pégalo donde quieras 🥷");
}
  void buildMulti(LinearLayout root){
multi=new LinearLayout(this);
multi.setOrientation(LinearLayout.VERTICAL);
multi.setPadding(42,44,42,30);
multi.setVisibility(View.GONE);
root.addView(multi,new LinearLayout.LayoutParams(-1,0,1));
TextView t=text(multi,"🔥 5 LISTAS DE UN PORRAZO",24,"#FF2E88");
t.setGravity(Gravity.CENTER);
TextView s=text(multi,"Pega tus listas y toca PROBAR TODAS.\nToca un resultado 🟢 para entrar con esa lista.",14,"#CCCCCC");
s.setGravity(Gravity.CENTER); s.setPadding(0,8,0,16);
for(int i=0;i<5;i++){
multiFields[i]=field(multi,"🔗 Lista "+(i+1));
multiFields[i].setText(prefs.getString("multi"+i,""));
multiStatus[i]=text(multi,"⚪ Sin probar",15,"#CCCCCC");
multiStatus[i].setPadding(10,4,10,14);
final int idx=i;
multiStatus[i].setOnClickListener(v->{
String link=multiFields[idx].getText().toString().trim();
if(link.isEmpty())return;
m3u.setText(link); showMain(); start();});}
Button test=button(multi,"⚡ PROBAR TODAS");
test.setOnClickListener(v->testAll());
Button back=button(multi,"⬅ VOLVER");
back.setOnClickListener(v->showMain());}
void showMulti(){
sc.setVisibility(View.GONE);
playerView.setVisibility(View.GONE);
bottom.setVisibility(View.GONE);
multi.setVisibility(View.VISIBLE);}
void showMain(){
multi.setVisibility(View.GONE);
sc.setVisibility(View.VISIBLE);
playerView.setVisibility(View.VISIBLE);
bottom.setVisibility(View.VISIBLE);}
void testAll(){
String[] links=new String[5];
for(int i=0;i<5;i++){
links[i]=multiFields[i].getText().toString().trim();
prefs.edit().putString("multi"+i,links[i]).apply();
multiStatus[i].setText(links[i].isEmpty()?"⚪ Vacía":"⏳ Esperando...");}
new Thread(()->{
for(int i=0;i<5;i++){
if(links[i].isEmpty())continue;
final int idx=i;
runOnUiThread(()->multiStatus[idx].setText("⏳ Probando..."));
String r=testOne(links[i]);
runOnUiThread(()->multiStatus[idx].setText(r));}
}).start();}
  String testOne(String link){
try{
URL u=new URL(link);
String user=param(u.getQuery(),"username");
String pass=param(u.getQuery(),"password");
if(user.isEmpty()){
String body=get(link);
int count=0,from=0;
while((from=body.indexOf("#EXTINF",from))>=0){count++;from+=7;}
return count>0?"🟢 Activa • "+count+" canales • toca para entrar":"🔴 Sin canales";}
int port=u.getPort();
String server=u.getProtocol()+"://"+u.getHost()+(port>0?":"+port:"");
String api=server+"/player_api.php?username="+
URLEncoder.encode(user,"UTF-8")+"&password="+
URLEncoder.encode(pass,"UTF-8");
JSONObject info=new JSONObject(get(api)).getJSONObject("user_info");
String st=info.optString("status","");
if(!st.equalsIgnoreCase("Active"))
return "🔴 "+(st.isEmpty()?"No activa":st);
String exp=info.optString("exp_date","0");
String fecha=exp.equals("null")||exp.equals("0")?"sin vencimiento":
new SimpleDateFormat("dd/MM/yyyy",Locale.US)
.format(new Date(Long.parseLong(exp)*1000));
int count=new JSONArray(get(api+"&action=get_live_streams")).length();
return "🟢 Activa • "+count+" canales • vence "+fecha+" • toca para entrar";
}catch(Exception e){return "🔴 No responde";}}
void enterApp(ImageView portada,TextView flecha){
entered=true;
portada.setVisibility(View.GONE);
flecha.setVisibility(View.GONE);
sc.setVisibility(View.VISIBLE);
int h=java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
String saludo=h<12?"☀️ Buenos días":h<19?"🌤️ Buenas tardes":"🌙 Buenas noches";
status.setText(saludo+", "+prefs.getString("nombre","Ninja")+" 🥷🎬 ¡Que empiece la función!");
new android.app.AlertDialog.Builder(this).setTitle(saludo+" 🥷").setMessage(prefs.getString("nombre","Ninja")+"\n🎬 ¡Que empiece la función!").setPositiveButton("ENTRAR 🔥",null).show();
  top.setAlpha(0f);top.setScaleX(0.92f);top.setScaleY(0.92f);
top.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(1400).start();}
String sha256(String s)throws Exception{
byte[] d=java.security.MessageDigest.getInstance("SHA-256")
.digest(s.getBytes("UTF-8"));
StringBuilder sb=new StringBuilder();
for(byte x:d)sb.append(String.format("%02x",x));
return sb.toString();}
  void checkKey(ImageView portada,TextView flecha){
new Thread(()->{
String remote="";
try{remote=get("https://raw.githubusercontent.com/FabianNinja666/michi-playerplus/main/clave.txt?t="+System.currentTimeMillis()).trim().toLowerCase();}
catch(Exception e){}
final String r=remote;
String saved=prefs.getString("claveHash","");
runOnUiThread(()->{
if(!r.isEmpty()&&r.equals(saved))enterApp(portada,flecha);
else if(r.isEmpty()&&!saved.isEmpty())enterApp(portada,flecha);
else askKey(portada,flecha,r);});
}).start();}
void askKey(ImageView portada,TextView flecha,String remote){
EditText input=new EditText(this);
input.setHint("🔒 Clave NINJA");
input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_NUMBER_VARIATION_PASSWORD);
input.setTextColor(Color.WHITE);
input.setHintTextColor(Color.GRAY);
new android.app.AlertDialog.Builder(this)
.setTitle("🥷 CLAVE NINJA")
.setMessage(remote.isEmpty()?"Sin internet no puedo verificar la clave 🌚":"Pídele la clave a Michi Satán Ninja 🌝")
.setView(input)
.setCancelable(false)
.setPositiveButton("ENTRAR 🔥",(d,w)->{
try{
String h=sha256(input.getText().toString().trim());
if(!remote.isEmpty()&&h.equals(remote)){
prefs.edit().putString("claveHash",h).apply();
enterApp(portada,flecha);}
else{
Toast.makeText(this,"❌ Clave incorrecta, Ninja",Toast.LENGTH_LONG).show();
askKey(portada,flecha,remote);}
}catch(Exception e){askKey(portada,flecha,remote);}})
.show();}
}
const HASH='59a03157fbb93633192930529deab305cdbd3133022a02271f2eeb7c949fd0d6';
async function sha256(t){
  let b=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(t));
  return [...new Uint8Array(b)].map(x=>x.toString(16).padStart(2,'0')).join('');
}
if(sessionStorage.getItem('ok')!='1'){
  document.body.style.display='none';
  let p=prompt('Pon la clave');
  sha256(p||'').then(h=>{
    if(h!=HASH){
      document.body.style.display='block';
      document.body.innerHTML='<h1>Clave incorrecta</h1>';
    }else{
      sessionStorage.setItem('ok','1');
      document.body.style.display='block';
    }
  });
}
