package com.gpsku.android
import org.junit.Test
import org.junit.Assert.*
class UpdateVersionTest {
 @Test fun newer(){assertTrue(UpdateVersion.newer("v2.1.0","2.0.0"))}
 @Test fun same(){assertFalse(UpdateVersion.newer("v2.0.0","2.0.0"))}
 @Test fun prerelease(){assertFalse(UpdateVersion.newer("v3.0.0-beta","2.0.0"))}
}