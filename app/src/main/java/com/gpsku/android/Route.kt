package com.gpsku.android
data class Route(val startLat:Double,val startLon:Double,val endLat:Double,val endLon:Double,val seconds:Int){
 fun point(fraction:Double):Pair<Double,Double>{
 val f=fraction.coerceIn(0.0,1.0)
 return (startLat+(endLat-startLat)*f) to Coordinates.wrap(startLon+Coordinates.wrap(endLon-startLon)*f)
 }
}