package com.edureminder.quicktube.core.playerui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CollapseGestureRoutingTest {
    @Test fun centralVerticalSwipeRoutesToCollapseOnlyWhenAvailable() {
        assertTrue(routeVerticalSwipeToCollapse(500f, 1000f, 8f, 40f, true))
        assertFalse(routeVerticalSwipeToCollapse(500f, 1000f, 8f, 40f, false))
        assertFalse(routeVerticalSwipeToCollapse(500f, 1000f, 40f, 8f, true))
    }

    @Test fun edgeVerticalSwipesRemainBrightnessAndVolume() {
        assertFalse(routeVerticalSwipeToCollapse(100f, 1000f, 5f, 40f, true))
        assertFalse(routeVerticalSwipeToCollapse(900f, 1000f, 5f, 40f, true))
    }

    @Test fun thresholdRequiresLongDownwardMotion() {
        assertFalse(collapseSwipeThresholdReached(90f, 800f, 100f))
        assertTrue(collapseSwipeThresholdReached(150f, 800f, 100f))
        assertFalse(collapseSwipeThresholdReached(-150f, 800f, 100f))
        assertTrue(collapseSwipeThresholdReached(200f, 1000f, 100f))
    }
}
