package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedAppLayout;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vesanieminen.froniusvisualizer.views.AboutView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

/**
 * The language button stores the choice in a cookie and reloads the page; Browserless runs no page reload with the
 * response's cookies, so this scenario needs a browser.
 */
@RequiresBrowser
class LanguageTest extends LiukuriUiTest {

    @Test
    @DisplayName("A visitor switches the application to Finnish and back to English")
    void switchesLanguage(UnifiedPage page) {
        // given
        page.navigate(AboutView.class);
        assertThat(menuItem(page, "Calculator")).isVisible();

        // when
        closeOverlayMenu(page);
        page.find(UnifiedButton.class).withAccessibleName("Switch to Finnish").click();

        // then
        assertThat(menuItem(page, "Laskuri")).isVisible();
        assertThat(menuItem(page, "Kaavio")).isVisible();
        assertThat(page.find(UnifiedButton.class).withAccessibleName("Switch to English")).isVisible();

        // when
        closeOverlayMenu(page);
        page.find(UnifiedButton.class).withAccessibleName("Switch to English").click();

        // then
        assertThat(menuItem(page, "Calculator")).isVisible();
        assertThat(page.find(UnifiedButton.class).withAccessibleName("Switch to Finnish")).isVisible();
    }

    /** On a phone the opened menu covers the navbar's language button, so a user closes it first. */
    private static void closeOverlayMenu(UnifiedPage page) {
        final var layout = page.find(UnifiedAppLayout.class);
        if (layout.isOverlay()) {
            layout.closeDrawer();
        }
    }
}
