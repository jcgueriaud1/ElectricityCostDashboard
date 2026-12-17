package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vesanieminen.froniusvisualizer.views.DailyHourlyPricesView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

class DailyHourlyPricesTest extends LiukuriUiTest {

    @Test
    @DisplayName("A visitor sees each hour's average price by weekday, with weekday and weekend averages")
    void showsHourlyPricesByWeekday(UnifiedPage page) {
        // when
        page.navigate(DailyHourlyPricesView.class);

        // then
        final var grid = page.find(UnifiedGrid.class);
        assertThat(grid).hasColumnHeaders("Hour", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun",
                "Avg.", "Mon - Fri", "Sat - Sun");
        // 24 hours and a summary row
        assertThat(grid).hasRowCount(25);
        assertThat(grid.row().withCellText("Hour", "0:00")).exists();
        assertThat(grid.row().withCellText("Hour", "23:00")).exists();
    }
}
