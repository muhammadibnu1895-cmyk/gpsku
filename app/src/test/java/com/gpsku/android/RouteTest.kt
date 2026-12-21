package com.gpsku.android
import org.junit.Test
import org.junit.Assert.*
class RouteTest {
 @Test fun midpoint(){val p=Route(0.0,0.0,10.0,20.0,60).point(0.5);assertEquals(5.0,p.first,0.00001);assertEquals(10.0,p.second,0.00001)}
 @Test fun dateLine(){assertEquals(-180.0,Route(0.0,179.0,0.0,-179.0,60).point(0.5).second,0.00001)}
 @Test fun end(){assertEquals(10.0,Route(0.0,0.0,10.0,20.0,60).point(2.0).first,0.00001)}
 @Test fun invalidProgress(){val r=Route(1.0,179.0,2.0,-179.0,60);assertEquals(1.0,r.point(Double.NaN).first,0.0);assertEquals(-179.0,r.point(Double.POSITIVE_INFINITY).second,0.00001);assertEquals(179.0,r.point(Double.NEGATIVE_INFINITY).second,0.00001)}
 @Test fun exactEndpoints(){val r=Route(-6.2,106.8,-7.1,110.4,60);assertEquals(-6.2,r.point(0.0).first,0.0);assertEquals(-7.1,r.point(1.0).first,0.0)}
}
