package com.gpsku.android
object UpdateVersion {
 fun allowedDownloadHost(url:String):Boolean = try {
  val uri=java.net.URI(url)
  uri.scheme=="https" &&
   uri.host in setOf("github.com","release-assets.githubusercontent.com") &&
   uri.port==-1 && uri.rawUserInfo==null &&
   uri.rawPath!=null && uri.rawPath==uri.path &&
   uri.normalize()==uri
 } catch(e:java.net.URISyntaxException){false}

 fun newer(remote:String,local:String):Boolean {
 fun parts(s:String):List<Int>? { val p=s.removePrefix("v").split(".");if(p.size!=3)return null;return p.map{it.toIntOrNull()?.takeIf{n->n>=0}?:return null} }
 val a=parts(remote)?:return false;val b=parts(local)?:return false
 for(i in 0..2) if(a[i]!=b[i])return a[i]>b[i]
 return false
 }
 fun eligibleReleaseApk(name:String,url:String):Boolean {
  // Accept only a single, plain path segment for the APK beneath an exact release tag.
  // Reject encoded separators/dot segments so URL normalization cannot change the target.
  if(!name.matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]*\\.apk"))) return false
  return try {
   val uri=java.net.URI(url)
   val prefix="/muhammadibnu1895-cmyk/gpsku/releases/download/"
   val path=uri.rawPath ?: return false
   val segments=path.removePrefix(prefix).split('/')
   uri.scheme=="https" && uri.host=="github.com" && uri.port==-1 &&
    uri.rawUserInfo==null && uri.rawQuery==null && uri.rawFragment==null &&
    uri.rawPath==uri.path && uri.normalize()==uri &&
    path.startsWith(prefix) && segments.size==2 &&
    segments[0].matches(Regex("[A-Za-z0-9][A-Za-z0-9._-]*")) &&
    segments[1]==name
  } catch(e:java.net.URISyntaxException){false}
 }
}
