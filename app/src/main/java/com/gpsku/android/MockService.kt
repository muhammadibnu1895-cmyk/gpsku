package com.gpsku.android
import android.app.*
import android.content.Intent
import android.location.*
import android.os.*
class MockService : Service() {
 companion object { var running = false; private set }
 private val handler=Handler(Looper.getMainLooper())
 private lateinit var lm:LocationManager
 private var installed=false
 private var lat=0.0
 private var lon=0.0
 private var accuracy=5f
 private val provider=LocationManager.GPS_PROVIDER
 private val tick=object:Runnable { override fun run() {
 try { lm.setTestProviderLocation(provider,Location(provider).apply { latitude=lat; longitude=lon; this.accuracy=this@MockService.accuracy; time=System.currentTimeMillis(); elapsedRealtimeNanos=SystemClock.elapsedRealtimeNanos() }); handler.postDelayed(this,1000) } catch(e:Exception) { stopSelf() }
 } }
 override fun onBind(intent:Intent?) : IBinder? = null
 override fun onCreate() { super.onCreate(); lm=getSystemService(LocationManager::class.java); getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("mock","GPSku simulation",NotificationManager.IMPORTANCE_LOW)) }
 @android.annotation.SuppressLint("WrongConstant")
 @Suppress("DEPRECATION")
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
 if(intent==null || intent.action=="STOP") { stopSelf(); return START_NOT_STICKY }
 val stop=PendingIntent.getService(this,1,Intent(this,MockService::class.java).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE)
 val open=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE)
 startForeground(1,Notification.Builder(this,"mock").setSmallIcon(android.R.drawable.ic_menu_mylocation).setContentTitle("GPSku simulasi aktif").setContentIntent(open).addAction(Notification.Action.Builder(null,"Stop",stop).build()).setOngoing(true).build())
 lat=intent.getDoubleExtra("lat",lat); lon=intent.getDoubleExtra("lon",lon); accuracy=intent.getFloatExtra("accuracy",accuracy)
 if(!Coordinates.valid(lat,lon)||accuracy !in 1f..1000f){stopSelf();return START_NOT_STICKY}
 try {
 if(!installed) {
 if(Build.VERSION.SDK_INT>=31) lm.addTestProvider(provider,android.location.provider.ProviderProperties.Builder().setHasSatelliteRequirement(true).setPowerUsage(android.location.provider.ProviderProperties.POWER_USAGE_LOW).setAccuracy(android.location.provider.ProviderProperties.ACCURACY_FINE).build())
 else lm.addTestProvider(provider,false,true,false,false,true,true,true,1,1)
 installed=true; lm.setTestProviderEnabled(provider,true)
 }
 running=true; handler.removeCallbacks(tick); handler.post(tick)
 } catch(e:Exception) { stopSelf() }
 return START_NOT_STICKY
 }
 override fun onDestroy(){ running=false;handler.removeCallbacks(tick);if(installed) try{lm.removeTestProvider(provider)}catch(_:Exception){};super.onDestroy() }
}