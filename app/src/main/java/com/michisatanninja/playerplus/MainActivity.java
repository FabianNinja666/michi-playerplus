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
LinearLayout top,bottom;
ScrollView multiScroll; LinearLayout multi;
EditText[] listas=new EditText[5];
TextView[] resultados=new TextView[5];
boolean[] listaOk=new boolean[5];
ArrayList<String> names=new ArrayList<>(),urls=new ArrayList<>();
ArrayList<String> allNames=new ArrayList<>(),allUrls=new ArrayList<>();
ArrayAdapter<String> adapter; SharedPreferences prefs;
String curServer="",curUser="",curPass="";
  String scanText="",scanImgInfo="";
boolean showPass=false,full=false;
protected void onCreate(Bundle b){
super.onCreate(b);
prefs=getSharedPreferences("michi",MODE_PRIVATE);
LinearLayout root=new LinearLayout(this);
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
flecha.setOnClickListener(v->{portada.setVisibility(android.view.View.GONE);flecha.setVisibility(android.view.View.GONE);top.setVisibility(android.view.View.VISIBLE);});
  TextView title=text(top,"😈 MICHI SATAN NINJA 🐱",28,"#FF2E88");
title.setGravity(Gravity.CENTER);
TextView sub=text(top,"Pega tu lista M3U y yo hago el resto",15,"#CCCCCC");
sub.setGravity(Gravity.CENTER); sub.setPadding(0,8,0,22);
nombre=field(top,"🥷 ¿Quién escanea? Ej: Michi Satán Ninja");
nombre.setText(prefs.getString("nombre","Michi Satán Ninja"));
m3u=field(top,"🔗 Pega aquí tu link M3U");
m3u.setText(prefs.getString("m3u",""));
Button enter=button(top,"ENTRAR 🔥");
Button multiBtn=button(top,"🔥 PROBAR 5 LISTAS");
Button img=button(top,"📋 COPIAR ARBOLITO NINJA");
img.setOnClickListener(v->copyTree());
info=text(top,"",15,"#B388FF"); info.setPadding(0,18,0,0);
info.setOnClickListener(v->{showPass=!showPass;updateInfo();});
status=text(top,"",15,"#00E676"); status.setPadding(0,10,0,14);
// ===== PRESENTACION 3: 5 LISTAS =====
multiScroll=new ScrollView(this);
multiScroll.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
multi=new LinearLayout(this);
multi.setOrientation(LinearLayout.VERTICAL);
multi.setPadding(42,44,42,40);
multiScroll.addView(multi);
root.addView(multiScroll);
multiScroll.setVisibility(View.GONE);
TextView mt=text(multi,"🔥 5 LISTAS DE UN SOLO PORRAZO",24,"#FF2E88");
mt.setGravity(Gravity.CENTER);
TextView ms=text(multi,"Pega tus listas, pruébalas y toca la que salga en verde 🟢",15,"#CCCCCC");
ms.setGravity(Gravity.CENTER); ms.setPadding(0,8,0,22);
for(int i=0;i<5;i++){
final int idx=i;
listas[i]=field(multi,"🔗 Lista "+(i+1));
listas[i].setText(prefs.getString("lista"+i,""));
resultados[i]=text(multi,"⚪ Sin probar",16,"#AAAAAA");
resultados[i].setPadding(10,4,10,16);
resultados[i].setOnClickListener(v->{
if(listaOk[idx]){
m3u.setText(listas[idx].getText().toString().trim());
hideMulti(); start();
}});
}
Button probar=button(multi,"⚡ PROBAR TODAS");
Button volver=button(multi,"⬅ VOLVER");
probar.setOnClickListener(v->probarTodas());
volver.setOnClickListener(v->hideMulti());
multiBtn.setOnClickListener(v->showMulti());
// ===== FIN PRESENTACION 3 =====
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
status.setText("⚠️ No respondió:`"+e.getErrorCodeName()); exitFull();}});
bottom=new LinearLayout(this);
bottom.setOrientation(LinearLayout.VERTICAL);
bottom.setPadding(42,10,42,30);
bottom.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1));
root.addView(bottom);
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
TextView t=(TextView)super.getView(p,v,parent);
t.setTextColor(Color.WHITE); t.setTextSize(18);
t.setPadding(28,28,28,28);
t.setBackgroundColor(Color.parseColor("#1E0633")); return t;}};
list.setAdapter(adapter); bottom.addView(list);
list.setOnItemClickListener((p,v,pos,id)->{
status.setText("▶ "+names.get(pos));
player.setMediaItem(MediaItem.fromUri(Uri.parse(urls.get(pos))));
player.prepare(); player.play(); enterFull();});
enter.setOnClickListener(v->start());
setContentView(root);}
void showMulti(){
top.setVisibility(View.GONE);
playerView.setVisibility(View.GONE);
bottom.setVisibility(View.GONE);
multiScroll.setVisibility(View.VISIBLE);}
void hideMulti(){
multiScroll.setVisibility(View.GONE);
top.setVisibility(View.VISIBLE);
playerView.setVisibility(View.VISIBLE);
bottom.setVisibility(View.VISIBLE);}
void probarTodas(){
SharedPreferences.Editor ed=prefs.edit();
for(int i=0;i<5;i++){
ed.putString("lista"+i,listas[i].getText().toString().trim());
listaOk[i]=false;
resultados[i].setText("⚪ En espera...");
resultados[i].setTextColor(Color.parseColor("#AAAAAA"));}
ed.apply();
new Thread(()->{
for(int i=0;i<5;i++){
final int idx=i;
String link=listas[i].getText().toString().trim();
if(link.isEmpty()){
runOnUiThread(()->resultados[idx].setText("⚪ Vacía"));
continue;}
runOnUiThread(()->{
resultados[idx].setText("⏳ Probando lista "+(idx+1)+"...");
resultados[idx].setTextColor(Color.parseColor("#FFD54F"));});
try{
String r=testOne(link);
listaOk[idx]=true;
runOnUiThread(()->{
resultados[idx].setText("🟢 "+r+"  👆 Toca para entrar");
resultados[idx].setTextColor(Color.parseColor("#00E676"));});
}catch(Exception e){
runOnUiThread(()->{
resultados[idx].setText("🔴 No responde / vencida");
resultados[idx].setTextColor(Color.parseColor("#FF5252"));});
}
try{Thread.sleep(800);}catch(Exception ignored){}
}
}).start();}
String testOne(String link)throws Exception{
URL u=new URL(link);
String user=param(u.getQuery(),"username");
String pass=param(u.getQuery(),"password");
int port=u.getPort();
String server=u.getProtocol()+"://"+u.getHost()+(port>0?":"+port:"");
if(user.isEmpty()){
HttpURLConnection c=(HttpURLConnection)u.openConnection();
c.setConnectTimeout(12000); c.setReadTimeout(20000);
c.setRequestProperty("User-Agent","VLC/3.0.20 LibVLC/3.0.20");
BufferedReader br=new BufferedReader(new InputStreamReader(c.getInputStream()));
String line; int count=0,lines=0;
while((line=br.readLine())!=null&&lines<20000){
lines++; if(line.startsWith("#EXTINF"))count++;}
br.close();
if(count==0)throw new Exception("sin canales");
return "Activa • "+count+" canales";}
String api=server+"/player_api.php?username="+
URLEncoder.encode(user,"UTF-8")+"&password="+
URLEncoder.encode(pass,"UTF-8");
JSONObject ui=new JSONObject(get(api)).getJSONObject("user_info");
if(ui.optInt("auth",0)!=1)throw new Exception("sin acceso");
String st=ui.optString("status","");
if(!st.equalsIgnoreCase("Active"))throw new Exception(st);
String exp=ui.optString("exp_date","0");
String fecha=exp.equals("null")||exp.equals("0")?
"Sin vencimiento":new SimpleDateFormat("dd/MM/yyyy",Locale.US)
.format(new Date(Long.parseLong(exp)*1000));
return "Activa • Vence "+fecha+" • "+
ui.optString("active_cons")+"/"+ui.optString("max_connections")+" conexiones";}
void enterFull(){full=true;
top.setVisibility(View.GONE); bottom.setVisibility(View.GONE);
playerView.setLayoutParams(new LinearLayout.LayoutParams(-1,-1));
setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);}
void exitFull(){if(!full)return; full=false;
top.setVisibility(View.VISIBLE); bottom.setVisibility(View.VISIBLE);
playerView.setLayoutParams(new LinearLayout.LayoutParams(-1,560));
setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);}
public void onBackPressed(){
if(multiScroll.getVisibility()==View.VISIBLE){hideMulti();}
else if(full){player.pause();exitFull();}else super.onBackPressed();}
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
void filter(String q){names.clear(); urls.clear();
q=q.toLowerCase();
for(int i=0;i<allNames.size();i++){
if(allNames.get(i).toLowerCase().contains(q)){
names.add(allNames.get(i)); urls.add(allUrls.get(i));}}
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
ArrayList<String> n=new ArrayList<>(),l=new ArrayList<>();
for(int i=0;i<arr.length();i++){
JSONObject ch=arr.getJSONObject(i);
n.add("📺 "+ch.optString("name"));
l.add(server+"/live/"+user+"/"+pass+"/"+
ch.optString("stream_id")+".ts");}
String msg="✅ "+userInfo.optString("status")+
"  •  Vence "+fecha+"  •  "+
userInfo.optString("active_cons")+"/"+
userInfo.optString("max_connections")+
" conexiones\n"+n.size()+" canales cargados";
runOnUiThread(()->{allNames=n;allUrls=l;
filter(search.getText().toString());status.setText(msg);});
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
runOnUiThread(()->{allNames=n;allUrls=l;filter("");
info.setText("🌐 Lista M3U directa");
status.setText("✅ "+n.size()+" canales");});}
void makeImage(){
try{
String quien=nombre.getText().toString().trim();
if(quien.isEmpty())quien="Michi Satán Ninja";
prefs.edit().putString("nombre",quien).apply();
android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(1080,1350,android.graphics.Bitmap.Config.ARGB_8888);
android.graphics.Canvas c=new android.graphics.Canvas(b);
android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
p.setShader(new android.graphics.LinearGradient(0,0,1080,1350,0xFF2B0A4A,0xFFFF2E88,android.graphics.Shader.TileMode.CLAMP));
c.drawRect(0,0,1080,1350,p);
p.setShader(null);
p.setColor(0xFFFFFFFF);
p.setTextAlign(android.graphics.Paint.Align.CENTER);
p.setFakeBoldText(true);
p.setTextSize(54);
c.drawText("SCHOOL NINJA",540,150,p);
p.setTextSize(quien.length()>16?52:72);
c.drawText(quien.toUpperCase(),540,280,p);
String fecha=new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date());
String[] lab={"ESCANEA","COMUNIDAD","ESCUELA","FECHA"};
String[] val={quien,"NINJA","SCHOOL NINJA",fecha};
int y=420;
for(int i=0;i<4;i++){
p.setColor(0x66000000);
c.drawRoundRect(new android.graphics.RectF(90,y,990,y+150),35,35,p);
p.setColor(0xFFFFD1E8);
p.setTextAlign(android.graphics.Paint.Align.LEFT);
p.setTextSize(38);
c.drawText(lab[i],140,y+55,p);
p.setColor(0xFFFFFFFF);
p.setTextSize(52);
c.drawText(val[i],140,y+120,p);
y+=190;
}
p.setTextAlign(android.graphics.Paint.Align.CENTER);
p.setTextSize(42);
c.drawText("APP BY NINJA",540,1280,p);
android.content.ContentValues cv=new android.content.ContentValues();
cv.put(android.provider.MediaStore.Images.Media.DISPLAY_NAME,"ninja-"+System.currentTimeMillis()+".png");
cv.put(android.provider.MediaStore.Images.Media.MIME_TYPE,"image/png");
cv.put(android.provider.MediaStore.Images.Media.RELATIVE_PATH,"Pictures/MichiPlayer");
android.net.Uri uri=getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cv);
java.io.OutputStream out=getContentResolver().openOutputStream(uri);
b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out);
out.close();
status.setText("✅ Imagen Ninja guardada en tu galería");
}catch(Exception e){status.setText("Error imagen: "+e.getMessage());}
}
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

}
