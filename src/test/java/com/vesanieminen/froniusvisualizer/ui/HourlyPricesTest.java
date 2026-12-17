package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedDatePicker;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vesanieminen.froniusvisualizer.services.PriceCalculatorService;
import com.vesanieminen.froniusvisualizer.views.HourlyPricesView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static com.vesanieminen.froniusvisualizer.ui.OfflinePriceData.FI;

class HourlyPricesTest extends LiukuriUiTest {

    private static final String HOUR = "Hour";
    private static final String AVERAGE = "Average Price (c/kWh)";

    @Test
    @DisplayName("A visitor sees the average price of each hour over the last week")
    void showsLastWeeksHourlyAverages(UnifiedPage page) {
        // given
        final var end = LocalDate.now(FI).plusDays(1);
        final var start = end.minusWeeks(1);

        // when
        page.navigate(HourlyPricesView.class);

        // then
        assertThat(page.find(UnifiedDatePicker.class).withLabel("Start period")).hasValue(start);
        assertThat(page.find(UnifiedDatePicker.class).withLabel("End period")).hasValue(end);
        final var grid = page.find(UnifiedGrid.class);
        assertThat(grid).hasColumnHeaders(HOUR, AVERAGE).hasRowCount(24);
        assertThat(grid.row().withCellText(HOUR, "17:00 - 18:00")).hasCellText(AVERAGE, average(start, end, 17));
    }

    @Test
    @DisplayName("Narrowing the period to today shows today's price for each hour")
    void narrowsThePeriodToToday(UnifiedPage page) {
        // given
        final var today = LocalDate.now(FI);
        page.navigate(HourlyPricesView.class);

        // when
        page.find(UnifiedDatePicker.class).withLabel("Start period").setValue(today);

        // then
        final var grid = page.find(UnifiedGrid.class);
        assertThat(grid.row().withCellText(HOUR, "8:00 - 9:00")).hasCellText(AVERAGE, average(today, today.plusDays(1), 8));
        assertThat(grid.row().withCellText(HOUR, "17:00 - 18:00")).hasCellText(AVERAGE, average(today, today.plusDays(1), 17));
    }

    /** The view's own average, from the fixed test data, formatted as the grid shows it. */
    private static String average(LocalDate start, LocalDate end, int hour) {
        final var averages = PriceCalculatorService.getHourlyAveragePrices(
                start.atStartOfDay(FI).toInstant(), end.atStartOfDay(FI).toInstant(), true).average();
        return String.format("%.2f", averages[hour].doubleValue());
    }
}
