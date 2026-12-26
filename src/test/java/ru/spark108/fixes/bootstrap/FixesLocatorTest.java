package ru.spark108.fixes.bootstrap;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FixesLocatorTest {
    @Test
    void onlyProvideBridgeWhenNeeded() {
        assertFalse(FixesLocator.needsBridge(Map.of()));
        assertFalse(FixesLocator.needsBridge(Map.of("ic2", "21.1.0")));
        assertFalse(FixesLocator.needsBridge(Map.of("gravitation_suite", "1.0.5-1.21.1")));
        assertFalse(FixesLocator.needsBridge(Map.of("ic2", "21.1.0", "ic2r", "21.1.0",
                "gravitation_suite", "1.0.5-1.21.1")));
        assertFalse(FixesLocator.needsBridge(Map.of("ic2", "21.1.0", "gravitation_suite", "2.0")));
        assertTrue(FixesLocator.needsBridge(Map.of("ic2", "21.1.0", "gravitation_suite", "1.0.5-1.21.1")));
        assertTrue(FixesLocator.needsBridge(Map.of("ic2", "21.1.0", "advanced_solar_panels", "1.1.9-1.21.1")));
    }
}
