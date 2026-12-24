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
}
