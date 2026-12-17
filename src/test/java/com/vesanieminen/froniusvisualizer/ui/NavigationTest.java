package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedSideNavItem;
import com.vesanieminen.froniusvisualizer.views.AboutView;
import com.vesanieminen.froniusvisualizer.views.ChartTemplateView;
import com.vesanieminen.froniusvisualizer.views.ChartTemplateViewForTimo;
import com.vesanieminen.froniusvisualizer.views.DailyHourlyPricesView;
import com.vesanieminen.froniusvisualizer.views.HelpView;
import com.vesanieminen.froniusvisualizer.views.HistoryView;
import com.vesanieminen.froniusvisualizer.views.HourlyPricesView;
import com.vesanieminen.froniusvisualizer.views.MonthlyPricesView;
import com.vesanieminen.froniusvisualizer.views.NordpoolspotView;
import com.vesanieminen.froniusvisualizer.views.NotificationsView;
import com.vesanieminen.froniusvisualizer.views.PriceCalculatorView;
import com.vesanieminen.froniusvisualizer.views.PriceListView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

/**
 * Smoke test: every entry of the side navigation opens its view.
 */
class NavigationTest extends LiukuriUiTest {

    static Stream<Arguments> menuEntries() {
        return Stream.of(
                Arguments.of("Chart", NordpoolspotView.class),
                Arguments.of("Column chart", ChartTemplateView.class),
                Arguments.of("Pörssisähkö group", ChartTemplateViewForTimo.class),
                Arguments.of("History Chart", HistoryView.class),
                Arguments.of("List", PriceListView.class),
                Arguments.of("Monthly Prices", MonthlyPricesView.class),
                Arguments.of("Hourly Prices", HourlyPricesView.class),
                Arguments.of("Daily hourly prices", DailyHourlyPricesView.class),
                Arguments.of("Calculator", PriceCalculatorView.class),
                Arguments.of("Videos / help", HelpView.class),
                Arguments.of("Notifications", NotificationsView.class));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("menuEntries")
    @DisplayName("A visitor opens a view from the side navigation")
    void opensViewFromMenu(String label, Class<? extends Component> view, UnifiedPage page) {
        // given
        page.navigate(AboutView.class);
        UnifiedSideNavItem item = page.find(UnifiedSideNavItem.class).withLabel(label);

        // when
        item.click();

        // then
        assertThat(page).isAt(view);
        assertThat(item).isCurrent();
        assertThat(page).hasNoErrors();
    }
}
