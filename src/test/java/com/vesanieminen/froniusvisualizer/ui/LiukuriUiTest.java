package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedAppLayout;
import com.vaadin.testing.unified.component.UnifiedSideNavItem;
import com.vaadin.testing.unified.spring.UnifiedSpringBootTest;
import org.junit.jupiter.api.BeforeAll;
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

    /** A unit test that ran before, in the same JVM, may have loaded other prices into the calculator. */
    @BeforeAll
    static void restoreCalculatorPrices() {
        OfflinePriceData.restoreCalculatorPrices();
    }

    /**
     * The side navigation entry {@code label}, as a user reaches it at any Viewport: on a phone the menu is in a
     * closed overlay drawer, so its toggle is tapped first. Where the drawer is open already, nothing is clicked.
     */
    protected static UnifiedSideNavItem menuItem(UnifiedPage page, String label) {
        page.find(UnifiedAppLayout.class).openDrawer();
        return page.find(UnifiedSideNavItem.class).withLabel(label);
    }
}
