package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * Base class of every Unified UI Test: one Spring context for all of them, on the offline "test" profile with
 * the fixed price data of {@link OfflinePriceData}.
 */
@UnifiedSpringBootTest
@ActiveProfiles("test")
@Import(OfflinePriceData.class)
public abstract class LiukuriUiTest {

    static {
        OfflinePriceData.skipStartupFetches();
    }
}
