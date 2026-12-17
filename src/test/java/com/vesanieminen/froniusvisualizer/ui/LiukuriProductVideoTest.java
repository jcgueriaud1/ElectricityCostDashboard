package com.vesanieminen.froniusvisualizer.ui;

import com.microsoft.playwright.Locator;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.testing.unified.HasEscapeHatch;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedGrid;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedSideNavItem;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedUpload;
import com.vaadin.testing.unified.productvideo.ProductVideo;
import com.vaadin.testing.unified.productvideo.ProductVideo.Pace;
import com.vesanieminen.froniusvisualizer.views.HourlyPricesView;
import com.vesanieminen.froniusvisualizer.views.NordpoolspotView;
import com.vesanieminen.froniusvisualizer.views.PriceCalculatorView;
import com.vesanieminen.froniusvisualizer.views.PriceListView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static com.vesanieminen.froniusvisualizer.ui.OfflinePriceData.FI;

/**
 * The product video of Liukuri: a tour of the chart, the price list, the hourly prices and the cost calculator.
 * Narration, callouts and title cards are drawn into the video only when it is recorded on Playwright:
 *
 * <pre>
 * ./mvnw test -Pplaywright -Dvaadin.testing.video=on -Dtest=LiukuriProductVideoTest
 * </pre>
 *
 * The video is kept as {@code target/product-videos/liukuri.webm}, with its captions as {@code liukuri.vtt}.
 * Elsewhere, on Browserless too, it runs as an ordinary test of the same journey.
 */
class LiukuriProductVideoTest extends LiukuriUiTest {

    static final Path VIDEO = Path.of("target/product-videos/liukuri.webm");

    @Test
    @DisplayName("A tour of Liukuri: today's prices, the coming hours and what your consumption costs")
    void tourOfLiukuri(UnifiedPage page) {
        final ProductVideo video = ProductVideo.of(page).saveAs(VIDEO);
        video.title("Liukuri", "Finnish electricity spot prices at a glance");

        // the chart: prices, production and the weather of the week
        page.navigate(NordpoolspotView.class);
        assertThat(page).isAt(NordpoolspotView.class);
        final var priceNow = page.find(UnifiedSpan.class).withText("Price now");
        assertThat(priceNow).isVisible();
        video.narrate("Liukuri opens on the Nord Pool spot price of Finland, VAT included");
        try (var callout = video.annotate(priceNow, "The price of the current quarter hour", Duration.ZERO)) {
            video.narrate("The figures at the top answer the first question: what does electricity cost now?");
        }
        final var chart = page.findComponent(Chart.class);
        try (var callout = video.annotate(chart, "A week of prices and production", Duration.ZERO)) {
            video.narrate("The chart sets the price against the production and consumption data of Fingrid");
        }

        // the price list: every quarter hour of today and tomorrow
        video.scene(Pace.SLOW, () -> page.find(UnifiedSideNavItem.class).withLabel("List").click());
        assertThat(page).isAt(PriceListView.class);
        final var today = page.find(UnifiedHeading.class)
                .withText(PriceListTest.DAY.format(LocalDate.now(FI)));
        assertThat(today).isVisible();
        final var current = page.find(UnifiedSpan.class).withAccessibleName("Current");
        try (var callout = video.annotate(current, "Now", Duration.ZERO)) {
            video.narrate("The list shows every quarter hour of today and, from the afternoon, of tomorrow");
        }

        // the hourly averages: when to run the dishwasher
        video.scene(Pace.SLOW, () -> page.find(UnifiedSideNavItem.class).withLabel("Hourly Prices").click());
        assertThat(page).isAt(HourlyPricesView.class);
        final var hours = page.find(UnifiedGrid.class);
        assertThat(hours).hasRowCount(24);
        scrollIntoView(hours);
        try (var callout = video.annotate(hours, "Average price of each hour", Duration.ZERO)) {
            video.narrate("Hourly Prices averages each hour of the day over a period you choose");
        }

        // the calculator: what the consumption of a household cost
        video.scene(Pace.SLOW, () -> page.find(UnifiedSideNavItem.class).withLabel("Calculator").click());
        assertThat(page).isAt(PriceCalculatorView.class);
        final var upload = page.find(UnifiedUpload.class).visible();
        scrollIntoView(upload);
        try (var callout = video.annotate(upload, "Your consumption, as Fingrid Datahub exports it", Duration.ZERO)) {
            video.narrate("The calculator takes your hourly consumption from Fingrid Datahub");
        }
        page.step("Upload the consumption file exported from Datahub",
                () -> upload.upload(PriceCalculatorTest.CONSUMPTION));
        final var calculate = page.find(UnifiedButton.class).withText("Calculate costs");
        assertThat(calculate).isEnabled();
        video.narrate("The period is read from the file: January to October 2022");
        video.scene(Pace.SLOW, calculate::click);

        assertThat(page.find(UnifiedDetails.class).withSummaryText("Summary")).isOpen();
        final var months = page.find(UnifiedGrid.class);
        assertThat(months).hasRowCount(10);
        scrollIntoView(months);
        try (var callout = video.annotate(months, "Consumption and cost, month by month", Duration.ZERO)) {
            video.narrate("It shows what that consumption cost on spot price, month by month");
        }
        assertThat(page).hasNoErrors();

        video.endNarration();
        video.outro("Liukuri", "liukuri.fi");
    }

    /** Scrolls {@code component} into view on Playwright, for the viewer; nothing to see on Browserless. */
    private static void scrollIntoView(HasEscapeHatch component) {
        component.tryUnwrap(Locator.class).ifPresent(Locator::scrollIntoViewIfNeeded);
    }
}
