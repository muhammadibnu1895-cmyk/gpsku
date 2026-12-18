package com.gpsku.android
object UpdateVersion {
 fun newer(remote:String,local:String):Boolean {
 fun parts(s:String):List<Int>? { val p=s.removePrefix("v").split(".");if(p.size!=3)return null;return p.map{it.toIntOrNull()?.takeIf{n->n>=0}?:return null} }
 val a=parts(remote)?:return false;val b=parts(local)?:return false
 for(i in 0..2) if(a[i]!=b[i])return a[i]>b[i]
 return false
 }
}