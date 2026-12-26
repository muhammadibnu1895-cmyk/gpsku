package com.gpsku.android
import org.junit.Test
import org.junit.Assert.*
class UpdateVersionTest {
 @Test fun newer(){assertTrue(UpdateVersion.newer("v2.1.0","2.0.0"))}
 @Test fun same(){assertFalse(UpdateVersion.newer("v2.0.0","2.0.0"))}
 @Test fun prerelease(){assertFalse(UpdateVersion.newer("v3.0.0-beta","2.0.0"))}
 @Test fun older(){assertFalse(UpdateVersion.newer("v1.9.9","2.0.0"))}
 @Test fun numericOrdering(){assertTrue(UpdateVersion.newer("v2.10.0","2.9.9"))}
 @Test fun malformedRemote(){for(tag in listOf("", "v2", "v2.1", "v2.1.0.1", "v2.-1.0", "v2147483648.0.0")) assertFalse(tag,UpdateVersion.newer(tag,"2.0.0"))}
 @Test fun malformedLocal(){assertFalse(UpdateVersion.newer("v3.0.0","unknown"))}

 @Test fun validReleaseApk(){
  assertTrue(UpdateVersion.eligibleReleaseApk("gpsku.apk","https://github.com/muhammadibnu1895-cmyk/gpsku/releases/download/v2.0.0/gpsku.apk"))
 }
 @Test fun rejectsUnsafeReleaseApks(){
  val base="https://github.com/muhammadibnu1895-cmyk/gpsku/releases/download/v2.0.0/"
  for(url in listOf(base+"other.apk",base+"gpsku.apk?x=1",base+"gpsku.apk#x",base+"../gpsku.apk",base.replace("https:","http:")+"gpsku.apk",base.replace("github.com","github.com.evil.example")+"gpsku.apk",base.replace("github.com","github.com:443")+"gpsku.apk","not a URL")){
   assertFalse(url,UpdateVersion.eligibleReleaseApk("gpsku.apk",url))
  }
  assertFalse(UpdateVersion.eligibleReleaseApk("gpsku.zip",base+"gpsku.zip"))
 }
 @Test fun rejectsEncodedOrNestedReleasePaths(){
  val root="https://github.com/muhammadibnu1895-cmyk/gpsku/releases/download/"
  for(url in listOf(
   root+"v2.0.0%2fgpsku.apk",
   root+"%2e%2e/gpsku.apk",
   root+"v2.0.0/nested/gpsku.apk",
   root+"v2.0.0//gpsku.apk",
   root+"v2.0.0/gpsku.apk/extra"
  )) assertFalse(url,UpdateVersion.eligibleReleaseApk("gpsku.apk",url))
  assertFalse(UpdateVersion.eligibleReleaseApk("../gpsku.apk",root+"v2.0.0/../gpsku.apk"))
 }

 @Test fun allowsOnlyTrustedHttpsDownloadHosts(){
  assertTrue(UpdateVersion.allowedDownloadHost("https://github.com/muhammadibnu1895-cmyk/gpsku/releases/download/v2.0.0/gpsku.apk"))
  assertTrue(UpdateVersion.allowedDownloadHost("https://release-assets.githubusercontent.com/github-production-release-asset/123/asset.apk?token=temporary"))
  for(url in listOf(
   "http://github.com/releases/download/v2.0.0/gpsku.apk",
   "https://evil.example/releases/download/v2.0.0/gpsku.apk",
   "https://release-assets.githubusercontent.com.evil.example/asset.apk",
   "https://user@github.com/releases/download/v2.0.0/gpsku.apk",
   "https://github.com:443/releases/download/v2.0.0/gpsku.apk",
   "https://release-assets.githubusercontent.com/%2e%2e/asset.apk"
  )) assertFalse(url,UpdateVersion.allowedDownloadHost(url))
 }

}
