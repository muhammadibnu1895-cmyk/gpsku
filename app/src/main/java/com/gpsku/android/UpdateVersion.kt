package com.gpsku.android
object UpdateVersion {
 fun newer(remote:String,local:String):Boolean {
 fun parts(s:String):List<Int>? { val p=s.removePrefix("v").split(".");if(p.size!=3)return null;return p.map{it.toIntOrNull()?.takeIf{n->n>=0}?:return null} }
 val a=parts(remote)?:return false;val b=parts(local)?:return false
 for(i in 0..2) if(a[i]!=b[i])return a[i]>b[i]
 return false
 }
 fun eligibleReleaseApk(name:String,url:String):Boolean {
 if(!name.endsWith(".apk"))return false
 return try {
 val uri=java.net.URI(url)
 uri.scheme=="https" && uri.host=="github.com" && uri.port==-1 &&
 uri.rawUserInfo==null && uri.rawQuery==null && uri.rawFragment==null &&
 uri.normalize()==uri &&
 uri.path.startsWith("/muhammadibnu1895-cmyk/gpsku/releases/download/") &&
 uri.path.substringAfterLast('/')==name
 } catch(e:java.net.URISyntaxException){false}
 }
}
