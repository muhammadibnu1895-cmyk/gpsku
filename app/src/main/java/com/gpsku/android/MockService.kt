package com.gpsku.android
import android.app.*
import android.content.Intent
import android.location.*
import android.os.*
class MockService : Service() {
 companion object { var running = false; private set; var lastError:String?=null; private set }
 private val handler=Handler(Looper.getMainLooper())
 private lateinit var lm:LocationManager
 private var installed=false
 private var lat=0.0
 private var lon=0.0
 private var accuracy=5f
 private var route:Route?=null
 private var routeStart=0L
 private var overlay:android.view.View?=null
 private fun showJoystick() {
 if(overlay!=null || !android.provider.Settings.canDrawOverlays(this)) return
 val wm=getSystemService(android.view.WindowManager::class.java)
 val panel=android.widget.LinearLayout(this).apply { orientation=android.widget.LinearLayout.VERTICAL; setBackgroundColor(0xdd222222.toInt()) }
 fun key(label:String,dy:Double,dx:Double):android.widget.Button = android.widget.Button(this).apply { text=label; setOnClickListener { route=null; val bearing=Math.atan2(dx,dy); val angular=10.0/6371000.0; val phi=Math.toRadians(lat); val lambda=Math.toRadians(lon); val nextPhi=Math.asin((Math.sin(phi)*Math.cos(angular)+Math.cos(phi)*Math.sin(angular)*Math.cos(bearing)).coerceIn(-1.0,1.0)); val nextLambda=lambda+Math.atan2(Math.sin(bearing)*Math.sin(angular)*Math.cos(phi),Math.cos(angular)-Math.sin(phi)*Math.sin(nextPhi)); lat=Math.toDegrees(nextPhi); lon=Coordinates.wrap(Math.toDegrees(nextLambda)) } }
 panel.addView(key("↑",0.0001,0.0))
 val row=android.widget.LinearLayout(this)
 row.addView(key("←",0.0,-0.0001));row.addView(key("→",0.0,0.0001));panel.addView(row)
 panel.addView(key("↓",-0.0001,0.0))
 panel.addView(android.widget.Button(this).apply { text="Tutup";setOnClickListener { hideJoystick() } })
 panel.addView(android.widget.Button(this).apply { text="Stop simulasi";setOnClickListener { stopSelf() } })
 val params=android.view.WindowManager.LayoutParams(-2,-2,android.view.WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.TRANSLUCENT)
 params.gravity=android.view.Gravity.END or android.view.Gravity.CENTER_VERTICAL
 try { wm.addView(panel,params);overlay=panel } catch(e:Exception) { lastError="Joystick gagal: "+(e.message ?: e.javaClass.simpleName); android.util.Log.e("GPSku","Joystick overlay failed",e) }
 }
 private fun hideJoystick(){
 val view=overlay ?: return
 try { getSystemService(android.view.WindowManager::class.java).removeViewImmediate(view); overlay=null }
 catch(e:Exception) { lastError="Joystick gagal ditutup: "+(e.message ?: e.javaClass.simpleName); android.util.Log.e("GPSku","Joystick overlay removal failed",e); if(!view.isAttachedToWindow) overlay=null }
 }
 private val provider=LocationManager.GPS_PROVIDER
 private val tick=object:Runnable { override fun run() {
 route?.let { r ->
 val fraction=((SystemClock.elapsedRealtime()-routeStart)/1000.0/r.seconds).coerceIn(0.0,1.0)
 val point=r.point(fraction);lat=point.first;lon=point.second
 if(fraction>=1.0) route=null
 }
 try { lm.setTestProviderLocation(provider,Location(provider).apply { latitude=lat; longitude=lon; this.accuracy=this@MockService.accuracy; time=System.currentTimeMillis(); elapsedRealtimeNanos=SystemClock.elapsedRealtimeNanos() }); handler.postDelayed(this,1000) } catch(e:Exception) { lastError="Mock GPS gagal: "+(e.message ?: e.javaClass.simpleName); android.util.Log.e("GPSku","Mock location failed",e); stopSelf() }
 } }
 override fun onBind(intent:Intent?) : IBinder? = null
 override fun onCreate() { super.onCreate(); lm=getSystemService(LocationManager::class.java); getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("mock","GPSku simulation",NotificationManager.IMPORTANCE_LOW)) }
 @android.annotation.SuppressLint("WrongConstant")
 @Suppress("DEPRECATION")
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
 if(intent==null || intent.action=="STOP") { stopSelf(); return START_NOT_STICKY }
 if(intent.action=="CANCEL_ROUTE"){route=null;if(!running) stopSelf();return START_NOT_STICKY}
 if(intent.action=="ROUTE"){
 if(running){val x=intent.getDoubleExtra("destLat",Double.NaN);val y=intent.getDoubleExtra("destLon",Double.NaN);val seconds=intent.getIntExtra("seconds",0)
 if(Coordinates.valid(x,y)&&seconds in 1..86400){route=Route(lat,lon,x,y,seconds);routeStart=SystemClock.elapsedRealtime()}} else stopSelf()
 return START_NOT_STICKY
 }
 if(intent.action=="JOYSTICK") { if(running) showJoystick() else stopSelf(); return START_NOT_STICKY }
 val stop=PendingIntent.getService(this,1,Intent(this,MockService::class.java).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE)
 val open=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)
 startForeground(1,Notification.Builder(this,"mock").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("GPSku simulasi aktif").setContentIntent(open).addAction(Notification.Action.Builder(null,"Stop",stop).build()).setOngoing(true).build())
 lastError=null
 route=null
 lat=intent.getDoubleExtra("lat",lat); lon=intent.getDoubleExtra("lon",lon); accuracy=intent.getFloatExtra("accuracy",accuracy)
 if(!Coordinates.valid(lat,lon)||accuracy !in 1f..1000f){lastError="Koordinat atau akurasi tidak valid";stopSelf();return START_NOT_STICKY}
 try {
 if(!installed) {
 if(Build.VERSION.SDK_INT>=31) lm.addTestProvider(provider,android.location.provider.ProviderProperties.Builder().setHasSatelliteRequirement(true).setPowerUsage(android.location.provider.ProviderProperties.POWER_USAGE_LOW).setAccuracy(android.location.provider.ProviderProperties.ACCURACY_FINE).build())
 else lm.addTestProvider(provider,false,true,false,false,true,true,true,1,1)
 installed=true; lm.setTestProviderEnabled(provider,true)
 }
 running=true; handler.removeCallbacks(tick); handler.post(tick)
 } catch(e:Exception) { lastError="Mock GPS gagal: "+(e.message ?: e.javaClass.simpleName); android.util.Log.e("GPSku","Mock location failed",e); stopSelf() }
 return START_NOT_STICKY
 }
 override fun onDestroy(){ running=false;handler.removeCallbacks(tick);route=null;hideJoystick();if(installed) try{lm.removeTestProvider(provider)}catch(e:Exception){lastError="Pembersihan mock GPS gagal: "+(e.message ?: e.javaClass.simpleName);android.util.Log.e("GPSku","Mock provider cleanup failed",e)};super.onDestroy() }
}