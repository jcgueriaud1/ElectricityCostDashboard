package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.RequiresBrowser;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedSideNavItem;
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
        assertThat(page.find(UnifiedSideNavItem.class).withLabel("Calculator")).isVisible();

        // when
        page.find(UnifiedButton.class).withAccessibleName("Switch to Finnish").click();

        // then
        assertThat(page.find(UnifiedSideNavItem.class).withLabel("Laskuri")).isVisible();
        assertThat(page.find(UnifiedSideNavItem.class).withLabel("Kaavio")).isVisible();
        assertThat(page.find(UnifiedButton.class).withAccessibleName("Switch to English")).isVisible();

        // when
        page.find(UnifiedButton.class).withAccessibleName("Switch to English").click();

        // then
        assertThat(page.find(UnifiedSideNavItem.class).withLabel("Calculator")).isVisible();
        assertThat(page.find(UnifiedButton.class).withAccessibleName("Switch to Finnish")).isVisible();
    }
}
