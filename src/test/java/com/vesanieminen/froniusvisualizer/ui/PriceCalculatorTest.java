package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDateTimePicker;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedUpload;
import com.vesanieminen.froniusvisualizer.views.PriceCalculatorView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Locale;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static com.vesanieminen.froniusvisualizer.ui.OfflinePriceData.FI;

class PriceCalculatorTest extends LiukuriUiTest {

    /** Hourly consumption from 1 January to 15 October 2022, in the format Fingrid Datahub exports. */
    static final Path CONSUMPTION = Path.of("src/main/resources/data/fingrid/consumption.csv");

    @Test
    @DisplayName("A consumer uploads a Datahub export and sees their monthly consumption and costs")
    void calculatesCostsFromUploadedConsumption(UnifiedPage page) throws IOException {
        // given
        page.navigate(PriceCalculatorView.class);
        final var calculate = page.find(UnifiedButton.class).withText("Calculate costs");
        assertThat(calculate).isDisabled();

        // when
        uploadConsumption(page);

        // then
        assertThat(page.find(UnifiedDateTimePicker.class).withLabel("Start period"))
                .hasValue(LocalDateTime.of(2022, 1, 1, 2, 0));
        assertThat(page.find(UnifiedDateTimePicker.class).withLabel("End period"))
                .hasValue(LocalDateTime.of(2022, 10, 15, 23, 0));
        assertThat(calculate).isEnabled();

        // when
        calculate.click();

        // then
        assertThat(page.find(UnifiedDetails.class).withSummaryText("Spot price")).isOpen();
        assertThat(page.find(UnifiedDetails.class).withSummaryText("Summary")).isOpen();
        final var months = page.find(UnifiedGrid.class);
        assertThat(months).hasRowCount(10);
        assertThat(months.row().withCellText("Month / Year", "January / 22"))
                .hasCellText("Consumption", consumption(YearMonth.of(2022, 1)));
        assertThat(months.row().withCellText("Month / Year", "October / 22"))
                .hasCellText("Consumption", consumption(YearMonth.of(2022, 10)));
        assertThat(page.find(UnifiedButton.class).withText("Export to CSV")).isEnabled();
        assertThat(page).hasNoErrors();
    }

    private static void uploadConsumption(UnifiedPage page) {
        page.step("Upload the consumption file exported from Datahub",
                () -> page.find(UnifiedUpload.class).visible().upload(CONSUMPTION));
    }

    /** The month's consumption in kWh, summed from the uploaded file itself, as the grid formats it. */
    private static String consumption(YearMonth month) throws IOException {
        final double kWh = Files.readAllLines(CONSUMPTION).stream().skip(1)
                .map(line -> line.split(";"))
                .filter(cols -> YearMonth.from(Instant.parse(cols[4]).atZone(FI)).equals(month))
                .mapToDouble(cols -> Double.parseDouble(cols[5].replace(',', '.')))
                .sum();
        return String.format(Locale.UK, "%,.2f", kWh);
    }
}
