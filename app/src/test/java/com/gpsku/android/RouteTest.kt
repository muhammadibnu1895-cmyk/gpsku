package com.gpsku.android
import org.junit.Test
import org.junit.Assert.*
class RouteTest {
 @Test fun midpoint(){val p=Route(0.0,0.0,10.0,20.0,60).point(0.5);assertEquals(5.0,p.first,0.00001);assertEquals(10.0,p.second,0.00001)}
 @Test fun dateLine(){assertEquals(-180.0,Route(0.0,179.0,0.0,-179.0,60).point(0.5).second,0.00001)}
 @Test fun end(){assertEquals(10.0,Route(0.0,0.0,10.0,20.0,60).point(2.0).first,0.00001)}
}