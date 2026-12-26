package com.gpsku.android
import kotlin.math.*
data class Route(val startLat:Double,val startLon:Double,val endLat:Double,val endLon:Double,val seconds:Int){
 init {
  require(Coordinates.valid(startLat,startLon) && Coordinates.valid(endLat,endLon)) { "Route coordinates must be valid latitude/longitude pairs" }
  require(seconds in 1..86400) { "Route duration must be between 1 and 86400 seconds" }
 }
 fun point(fraction:Double):Pair<Double,Double>{
  val f=if(fraction.isNaN()) 0.0 else fraction.coerceIn(0.0,1.0)
  if(f==0.0) return startLat to Coordinates.wrap(startLon)
  if(f==1.0) return endLat to Coordinates.wrap(endLon)
  val a=Math.toRadians(startLat)
  val b=Math.toRadians(endLat)
  val d=Math.toRadians(Coordinates.wrap(endLon-startLon))
  val h=(sin((b-a)/2).pow(2)+cos(a)*cos(b)*sin(d/2).pow(2)).coerceIn(0.0,1.0)
  val angle=2*asin(sqrt(h))
  if(angle<1e-12) return startLat to Coordinates.wrap(startLon)
  val y=sin(d)*cos(b)
  val x=cos(a)*sin(b)-sin(a)*cos(b)*cos(d)
  // Exactly antipodal endpoints have no unique shortest path; choose north.
  val bearing=if(hypot(x,y)<1e-12) 0.0 else atan2(y,x)
  return Coordinates.move(startLat,startLon,bearing,angle*6371000.0*f)
 }
}
