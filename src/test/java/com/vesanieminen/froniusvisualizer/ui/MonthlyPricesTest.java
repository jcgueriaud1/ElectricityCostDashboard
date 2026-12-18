package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vesanieminen.froniusvisualizer.services.PriceCalculatorService;
import com.vesanieminen.froniusvisualizer.views.MonthlyPricesView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static com.vesanieminen.froniusvisualizer.ui.OfflinePriceData.FI;

class MonthlyPricesTest extends LiukuriUiTest {

    @Test
    @DisplayName("A visitor compares this month's average price with the same month of earlier years")
    void comparesMonthsAcrossYears(UnifiedPage page) {
        // given
        final var thisMonth = YearMonth.now(FI);
        final var lastYear = thisMonth.minusYears(1);
        final var month = thisMonth.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, Locale.UK);

        // when
        page.navigate(MonthlyPricesView.class);

        // then
        final var grid = page.find(UnifiedGrid.class);
        assertThat(grid).hasColumn(String.valueOf(thisMonth.getYear())).hasColumn(String.valueOf(lastYear.getYear()));
        final var row = grid.row().withCellText("Month", month);
        assertThat(row).hasCellText(String.valueOf(thisMonth.getYear()), average(thisMonth));
        assertThat(row).hasCellText(String.valueOf(lastYear.getYear()), average(lastYear));
    }

    private static String average(YearMonth month) {
        return String.format("%.2f", PriceCalculatorService.getAveragePriceMap().get(month));
    }
}
