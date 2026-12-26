package com.gpsku.android
import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.content.Intent
import android.provider.Settings
import android.location.Location
import android.location.LocationManager
import android.widget.*
class MainActivity : Activity() {
 private val handler = Handler(Looper.getMainLooper())
 private lateinit var lm: LocationManager
 private lateinit var status: TextView
 private var active = false
 private var installed = false
 private var lat = 0.0
 private var lon = 0.0
 private var accuracyMeters = 5f
 private val provider = LocationManager.GPS_PROVIDER
 override fun onCreate(savedInstanceState: Bundle?) {
 super.onCreate(savedInstanceState)
 lm=getSystemService(LocationManager::class.java)
 val layout=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(32,64,32,32) }
 layout.addView(TextView(this).apply { text="GPSku"; textSize=32f })
 status=TextView(this).apply { text="GPS asli / standby" }; layout.addView(status)
 val a=EditText(this).apply { hint="Latitude"; inputType=android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED }
 val b=EditText(this).apply { hint="Longitude"; inputType=android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED }
 layout.addView(a); layout.addView(b)
 val prefs=getSharedPreferences("gpsku", MODE_PRIVATE)
 a.setText(prefs.getString("latitude",""))
 b.setText(prefs.getString("longitude",""))
 val accuracyInput=EditText(this).apply { hint="Akurasi (meter)"; inputType=android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(prefs.getString("accuracy","5")) }
 layout.addView(accuracyInput)
 val scroll=ScrollView(this).apply { addView(layout) }

 fun button(label:String, action:()->Unit) { layout.addView(Button(this).apply { text=label; setOnClickListener { action() } }) }
 button("Developer Options") { openDeveloperOptions() }
 button("Start Fake GPS") {
 if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) {
 requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101); status.text="Izinkan notifikasi, lalu tekan Start kembali"; return@button
 }
 if(checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)!=android.content.pm.PackageManager.PERMISSION_GRANTED) {
 requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION),102)
 status.text="Izinkan lokasi presisi untuk foreground service GPS, lalu tekan Start kembali"
 return@button
 }
 val mockAppOps=getSystemService(android.app.AppOpsManager::class.java)
 val mockSelected=mockAppOps.checkOpNoThrow("android:mock_location",android.os.Process.myUid(),packageName)==android.app.AppOpsManager.MODE_ALLOWED
 if(!mockSelected) {
 status.text="Pilih GPSku di Developer Options > Select mock location app, lalu tekan Start kembali"
 openDeveloperOptions()
 return@button
 }
 val x=a.text.toString().toDoubleOrNull(); val y=b.text.toString().toDoubleOrNull()
 val acc=accuracyInput.text.toString().toFloatOrNull()
 if(acc==null || !MockConfiguration.valid(0.0,0.0,acc)) { status.text="Akurasi harus 1–1000 meter"; return@button }
 if(x==null || y==null || !MockConfiguration.valid(x,y,acc)) { status.text="Koordinat tidak valid" }
 else { stop(); lat=x; lon=y; accuracyMeters=acc
 prefs.edit().putString("accuracy",acc.toString()).apply()
 prefs.edit().putString("latitude",x.toString()).putString("longitude",y.toString()).apply()
 try { startForegroundService(Intent(this, MockService::class.java).putExtra("lat",x).putExtra("lon",y).putExtra("accuracy",acc)); active=true; status.text="Simulasi diminta; lihat notifikasi"; val next=org.json.JSONArray(); val entry="$x, $y"; next.put(entry); historyEntries().filter { it != entry }.take(19).forEach { next.put(it) }; prefs.edit().putString("history",next.toString()).apply() }
 catch(e:Exception) { stop(); status.text="Pilih GPSku sebagai aplikasi mock location: "+e.message }
 }
 }
 button("Simpan favorit") {
 val x=a.text.toString().toDoubleOrNull(); val y=b.text.toString().toDoubleOrNull()
 if(x!=null && y!=null && x in -90.0..90.0 && y in -180.0..180.0) {
 val entries = favoriteEntries()
 val entry = "$x, $y"
 val updated = org.json.JSONArray()
 updated.put(entry)
 entries.filter { it != entry }.take(49).forEach { updated.put(it) }
 prefs.edit().putString("favorites",updated.toString()).remove("favoriteLat").remove("favoriteLon").apply()
 status.text="Favorit disimpan"
 } else status.text="Koordinat tidak valid"
 }
 button("Riwayat lokasi") {
 val entries=historyEntries().toTypedArray()
 if(entries.isEmpty()) status.text="Riwayat kosong" else android.app.AlertDialog.Builder(this).setTitle("Riwayat lokasi").setItems(entries){_,i -> val parts=entries[i].split(", "); if(parts.size==2){a.setText(parts[0]); b.setText(parts[1])} }.setNeutralButton("Hapus riwayat"){_,_ -> prefs.edit().remove("history").apply()}.setNegativeButton("Tutup",null).show()
 }
 button("Muat favorit") {
 val entries = favoriteEntries()
 if(entries.isEmpty()) status.text="Favorit kosong"
 else android.app.AlertDialog.Builder(this).setTitle("Pilih favorit").setItems(entries.toTypedArray()){_,i ->
 val parts=entries[i].split(", ")
 if(parts.size==2){a.setText(parts[0]);b.setText(parts[1])}
 }.setNeutralButton("Kelola"){_,_ ->
 android.app.AlertDialog.Builder(this).setTitle("Hapus satu favorit").setItems(entries.toTypedArray()){_,i ->
 val updated=org.json.JSONArray()
 entries.filterIndexed { index,_ -> index!=i }.forEach { updated.put(it) }
 prefs.edit().putString("favorites",updated.toString()).remove("favoriteLat").remove("favoriteLon").apply()
 status.text="Favorit dihapus"
 }.setNegativeButton("Batal",null).show()
 }.setNegativeButton("Tutup",null).show()
 }
 val movement=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL }
 fun move(dLat:Double,dLon:Double) {
 val x=a.text.toString().toDoubleOrNull(); val y=b.text.toString().toDoubleOrNull()
 if(x==null || y==null || x !in -90.0..90.0 || y !in -180.0..180.0) { status.text="Koordinat tidak valid"; return }
 val nx=Coordinates.clamp(x+dLat)
 val ny=Coordinates.wrap(y+dLon)
 a.setText(nx.toString()); b.setText(ny.toString())
 if(MockService.running) { startService(Intent(this,MockService::class.java).putExtra("lat",nx).putExtra("lon",ny).putExtra("accuracy",accuracyMeters)); status.text="Mock GPS: $nx, $ny" }
 }
 listOf(Triple("N",0.0001,0.0),Triple("S",-0.0001,0.0),Triple("W",0.0,-0.0001),Triple("E",0.0,0.0001)).forEach { (label,dy,dx) ->
 movement.addView(Button(this).apply { text=label; setOnClickListener { move(dy,dx) } },LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f))
 }
 layout.addView(movement)
 button("Cari lokasi di aplikasi") {
 val query=EditText(this).apply { hint="Alamat atau kota" }
 android.app.AlertDialog.Builder(this).setTitle("Cari lokasi").setView(query).setPositiveButton("Cari"){_,_ ->
 val q=query.text.toString().trim()
 if(q.isNotEmpty()) {
 status.text="Mencari lokasi..."
 Thread {
 try {
 @Suppress("DEPRECATION")
 val results=android.location.Geocoder(this,java.util.Locale.getDefault()).getFromLocationName(q,5).orEmpty()
 runOnUiThread {
 if(!isFinishing && !isDestroyed) {
 if(results.isEmpty()) status.text="Lokasi tidak ditemukan"
 else android.app.AlertDialog.Builder(this).setTitle("Pilih lokasi").setItems(results.map { it.getAddressLine(0) ?: "${it.latitude}, ${it.longitude}" }.toTypedArray()){_,i ->
 val selected=results[i]; a.setText(selected.latitude.toString()); b.setText(selected.longitude.toString()); status.text="Lokasi dipilih"
 }.setNegativeButton("Batal",null).show()
 }
 }
 } catch(e:Exception) { runOnUiThread { if(!isDestroyed) status.text="Pencarian gagal: "+e.message } }
 }.start()
 }
 }.setNegativeButton("Batal",null).show()
 }
 button("Cari alamat") {
 val query=EditText(this).apply { hint="Nama jalan, kota atau gedung"; inputType=android.text.InputType.TYPE_CLASS_TEXT }
 android.app.AlertDialog.Builder(this).setTitle("Cari lokasi").setView(query).setPositiveButton("Cari"){_,_ ->
 val q=query.text.toString().trim()
 if(q.isNotEmpty()) {
 try { startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.openstreetmap.org/search?query="+android.net.Uri.encode(q)))) }
 catch(_:android.content.ActivityNotFoundException) { status.text="Browser tidak tersedia" }
 }
 }.setNegativeButton("Batal",null).show()
 }
 button("Pilih lokasi di peta OSM") {
 val map = org.osmdroid.views.MapView(this)
 org.osmdroid.config.Configuration.getInstance().userAgentValue = packageName
 map.setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
 map.setMultiTouchControls(true)
 val x=a.text.toString().toDoubleOrNull()?.takeIf { it in -85.0..85.0 } ?: -6.2
 val y=b.text.toString().toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: 106.8
 map.controller.setZoom(15.0)
 map.controller.setCenter(org.osmdroid.util.GeoPoint(x,y))
 val marker=org.osmdroid.views.overlay.Marker(map)
 marker.position=org.osmdroid.util.GeoPoint(x,y)
 marker.setAnchor(0.5f,1f)
 marker.isDraggable=true
 map.overlays.add(marker)
 map.overlays.add(0,org.osmdroid.views.overlay.MapEventsOverlay(object:org.osmdroid.events.MapEventsReceiver {
 override fun singleTapConfirmedHelper(p:org.osmdroid.util.GeoPoint):Boolean { marker.position=p; map.invalidate(); return true }
 override fun longPressHelper(p:org.osmdroid.util.GeoPoint):Boolean = false
 }))
 val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
 panel.addView(TextView(this).apply { text="Ketuk peta atau geser marker. © OpenStreetMap contributors" })
 panel.addView(map,LinearLayout.LayoutParams(-1,(400*resources.displayMetrics.density).toInt()))
 val dialog=android.app.AlertDialog.Builder(this).setTitle("Pilih lokasi").setView(panel).setPositiveButton("Gunakan lokasi"){_,_ ->
 a.setText(marker.position.latitude.toString()); b.setText(marker.position.longitude.toString()); status.text="Lokasi dipilih dari peta"
 }.setNegativeButton("Batal",null).create()
 dialog.setOnDismissListener { map.onPause(); map.onDetach() }
 dialog.show(); map.onResume()
 }
 button("Cek update (termasuk versi uji coba)") { checkUpdate(true) }
 checkUpdate(false)
 button("Cek rilis GPSku") {
 try { startActivity(Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://github.com/muhammadibnu1895-cmyk/gpsku/releases"))) }
 catch(_:android.content.ActivityNotFoundException) { status.text="Browser tidak tersedia" }
 }
 button("Simulasi rute") {
 if(!MockService.running){status.text="Aktifkan simulasi GPS dahulu";return@button}
 val fields=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
 fun field(h:String,v:String="")=EditText(this).apply { hint=h;setText(v);inputType=android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or android.text.InputType.TYPE_NUMBER_FLAG_SIGNED;fields.addView(this) }
 val destLat=field("Latitude tujuan");val destLon=field("Longitude tujuan");val duration=field("Durasi detik","60")
 android.app.AlertDialog.Builder(this).setTitle("Rute garis lurus").setView(fields).setPositiveButton("Mulai"){_,_ ->
 val x=destLat.text.toString().toDoubleOrNull();val y=destLon.text.toString().toDoubleOrNull();val seconds=duration.text.toString().toIntOrNull()
 if(x==null||y==null||seconds==null||!Coordinates.valid(x,y)||seconds !in 1..86400) status.text="Tujuan atau durasi tidak valid"
 else {startService(Intent(this,MockService::class.java).setAction("ROUTE").putExtra("destLat",x).putExtra("destLon",y).putExtra("seconds",seconds));status.text="Rute dimulai"}
 }.setNegativeButton("Batal",null).show()
 }
 button("Hentikan rute") { if(MockService.running) startService(Intent(this,MockService::class.java).setAction("CANCEL_ROUTE")) }
 button("Floating Joystick") {
 if(!Settings.canDrawOverlays(this)) { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+packageName))) }
 else if(MockService.running) { startService(Intent(this,MockService::class.java).setAction("JOYSTICK")) }
 else status.text="Aktifkan simulasi GPS dahulu"
 }
 button("Stop Fake GPS") { stop() }
 button("Stop dan buka Developer Options") { stop(); openDeveloperOptions() }
 setContentView(scroll)
 }
 @android.annotation.SuppressLint("WrongConstant") // Legacy overload uses Criteria constants on API 26–30.
 @Suppress("DEPRECATION")
 private fun addLegacyProvider() { lm.addTestProvider(provider,false,true,false,false,true,true,true,1,1) }
 private fun openDeveloperOptions() {
 try { startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)) }
 catch (_: android.content.ActivityNotFoundException) {
 status.text="Aktifkan Developer Options melalui pengaturan perangkat, lalu pilih GPSku sebagai aplikasi mock location"
 try { startActivity(Intent(Settings.ACTION_SETTINGS)) }
 catch (_: android.content.ActivityNotFoundException) { /* Keep the instructions visible. */ }
 }
 }
 private fun historyEntries(): List<String> {
 val prefs=getSharedPreferences("gpsku", MODE_PRIVATE)
 val array=try { org.json.JSONArray(prefs.getString("history","[]") ?: "[]") } catch(_:org.json.JSONException) { org.json.JSONArray() }
 return (0 until array.length()).mapNotNull { i ->
 val parts=array.optString(i).split(", ")
 val x=parts.getOrNull(0)?.toDoubleOrNull()
 val y=parts.getOrNull(1)?.toDoubleOrNull()
 if(parts.size==2 && x!=null && y!=null && Coordinates.valid(x,y)) "$x, $y" else null
 }.distinct().take(20)
 }
 private fun favoriteEntries(): List<String> {
 val prefs=getSharedPreferences("gpsku", MODE_PRIVATE)
 val stored=prefs.getString("favorites",null)
 if(stored!=null) {
 val array=try { org.json.JSONArray(stored) } catch(_:org.json.JSONException) { org.json.JSONArray() }
 return (0 until array.length()).map { array.optString(it) }.filter { entry ->
 val parts=entry.split(", ")
 val x=parts.getOrNull(0)?.toDoubleOrNull()
 val y=parts.getOrNull(1)?.toDoubleOrNull()
 parts.size==2 && x!=null && y!=null && Coordinates.valid(x,y)
 }.distinct().take(50)
 }
 val x=prefs.getString("favoriteLat",null)?.toDoubleOrNull()
 val y=prefs.getString("favoriteLon",null)?.toDoubleOrNull()
 return if(x!=null && y!=null && Coordinates.valid(x,y)) listOf("$x, $y") else emptyList()
 }
 private var checkingUpdate=false
 private fun checkUpdate(manual:Boolean) {
 if(checkingUpdate || downloadingUpdate || installerPending)return
 checkingUpdate=true
 Thread {
 try {
 val current=packageManager.getPackageInfo(packageName,0).versionName.orEmpty()
 val endpoint="releases?per_page=100"
 val connection=java.net.URL("https://api.github.com/repos/muhammadibnu1895-cmyk/gpsku/$endpoint").openConnection() as java.net.HttpURLConnection
 connection.connectTimeout=10000;connection.readTimeout=10000;connection.setRequestProperty("Accept","application/vnd.github+json")
 val body=try {
 val code=connection.responseCode
 if(code==404) null else {
 check(code==200)
 connection.inputStream.bufferedReader().use { it.readText() }
 }
 } finally { connection.disconnect() }
 val release=if(body==null) null else {
 val releases=org.json.JSONArray(body)
 var best:org.json.JSONObject?=null
 for(i in 0 until releases.length()){
 val candidate=releases.optJSONObject(i)?:continue
 if(candidate.optBoolean("draft"))continue
 val candidateAssets=candidate.optJSONArray("assets")
 val eligibleCount=(0 until (candidateAssets?.length() ?: 0)).count { index ->
 val asset=candidateAssets?.optJSONObject(index)
 UpdateVersion.eligibleReleaseApk(asset?.optString("name").orEmpty(), asset?.optString("browser_download_url").orEmpty())
 }
 if(eligibleCount!=1)continue
 val candidateTag=candidate.optString("tag_name")
 if(UpdateVersion.newer(candidateTag,best?.optString("tag_name")?:current))best=candidate
 }
 best
 }
 val tag=release?.optString("tag_name").orEmpty()
 runOnUiThread {
 if(!isFinishing&&!isDestroyed) {
 if(release!=null && UpdateVersion.newer(tag,current)) {
 val assets=release.optJSONArray("assets")
 val urls=(0 until (assets?.length() ?: 0)).mapNotNull { i ->
 val asset=assets?.optJSONObject(i)
 val url=asset?.optString("browser_download_url").orEmpty()
 url.takeIf { UpdateVersion.eligibleReleaseApk(asset?.optString("name").orEmpty(), it) }
 }
 val preview=release.optBoolean("prerelease")
 val dialog=android.app.AlertDialog.Builder(this).setTitle(if(preview) "Update GPSku uji coba" else "Update GPSku tersedia").setMessage(if(preview) "$tag — Pre-release, pengujian fisik belum dinyatakan lulus" else tag)
 if(urls.size==1) dialog.setPositiveButton("Unduh dan verifikasi"){_,_->downloadUpdate(urls.single())}
 else dialog.setMessage("$tag — APK rilis tunggal belum tersedia")
 dialog.setNegativeButton("Nanti",null).setOnDismissListener{checkingUpdate=false}.show()
 }
 else {checkingUpdate=false;if(manual) status.text="Tidak ada update yang lebih baru"}
 }
 }
 } catch(e:Exception){runOnUiThread{checkingUpdate=false;if(manual&&!isDestroyed)status.text="Rilis belum tersedia atau koneksi gagal"}}
 }.start()
 }
 private var downloadingUpdate=false
 private var installerPending=false
 private var installerApk:java.io.File?=null
 private fun downloadUpdate(url:String) {
 if(downloadingUpdate || installerPending)return
 if(!packageManager.canRequestPackageInstalls()) {
 status.text="Izinkan instalasi GPSku lalu cek update kembali"
 startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,android.net.Uri.parse("package:"+packageName)))
 return
 }
 downloadingUpdate=true
 status.text="Mengunduh dan memeriksa APK..."
 Thread {
 var apk:java.io.File?=null
 try {
 val dir=java.io.File(cacheDir,"updates")
 check(dir.isDirectory || dir.mkdirs())
 val file=java.io.File.createTempFile("gpsku-", ".apk",dir)
 apk=file
 val connection=java.net.URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
 connection.connectTimeout=15000;connection.readTimeout=30000
 try {
 check(connection.responseCode==200)
 check(UpdateVersion.allowedDownloadHost(connection.url.toString()))
 connection.inputStream.use { input ->
 file.outputStream().use { output ->
 val buffer=ByteArray(65536);var total=0L
 while(true){val count=input.read(buffer);if(count<0)break;total+=count;check(total<=150L*1024*1024);output.write(buffer,0,count)}
 }
 }
 } finally {connection.disconnect()}
 check(ApkUpdateVerifier.verify(this,file)) {"Paket, versi atau sertifikat tidak cocok"}
 runOnUiThread {
 if(isFinishing||isDestroyed){downloadingUpdate=false;file.delete();return@runOnUiThread}
 android.app.AlertDialog.Builder(this).setTitle("APK lolos pemeriksaan identitas")
 .setMessage("Lanjutkan ke installer Android untuk verifikasi akhir dan persetujuan instalasi?")
 .setPositiveButton("Instal"){_,_->
 try {
 val uri=androidx.core.content.FileProvider.getUriForFile(this,packageName+".updates",file)
 installerPending=true
 installerApk=file
 @Suppress("DEPRECATION")
 startActivityForResult(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),102)
 } catch(e:Exception){installerPending=false;installerApk=null;file.delete();status.text="Installer gagal: "+e.message}
 }.setNegativeButton("Batal"){_,_->file.delete()}.setOnCancelListener{file.delete()}.setOnDismissListener{downloadingUpdate=false;if(!installerPending)file.delete()}.show()
 }
 } catch(e:Exception){apk?.delete();runOnUiThread{downloadingUpdate=false;if(!isDestroyed)status.text="Update ditolak: "+e.message}}
 }.start()
 }
 @Deprecated("Legacy activity result for Android package installer")
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
 super.onActivityResult(requestCode,resultCode,data)
 if(requestCode==102){installerPending=false;installerApk?.delete();installerApk=null}
 }
 override fun onResume() { super.onResume(); if(::status.isInitialized) status.text=if(MockService.running) "Mock GPS aktif" else MockService.lastError ?: "GPS asli / standby" }
 private fun stop() { active=false; stopService(Intent(this,MockService::class.java)); status.text="Simulasi berhenti" }

}