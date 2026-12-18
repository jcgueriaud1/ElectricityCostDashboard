package com.vesanieminen.froniusvisualizer.ui;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.html.Image;
import com.vaadin.testing.unified.HasEscapeHatch;
import com.vaadin.testing.unified.RequiresTestingTool;
import com.vaadin.testing.unified.TestingTool;
import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedButton;
import com.vaadin.testing.unified.component.UnifiedCheckbox;
import com.vaadin.testing.unified.component.UnifiedDateTimePicker;
import com.vaadin.testing.unified.component.UnifiedDetails;
import com.vaadin.testing.unified.component.UnifiedLink;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vaadin.testing.unified.component.UnifiedUpload;
import com.vaadin.testing.unified.productvideo.ProductVideo;
import com.vaadin.testing.unified.productvideo.ProductVideo.Pace;
import com.vesanieminen.froniusvisualizer.components.BarChartTemplate;
import com.vesanieminen.froniusvisualizer.components.BarChartTemplateTimo;
import com.vesanieminen.froniusvisualizer.views.ChartTemplateView;
import com.vesanieminen.froniusvisualizer.views.ChartTemplateViewForTimo;
import com.vesanieminen.froniusvisualizer.views.NordpoolspotView;
import com.vesanieminen.froniusvisualizer.views.NotificationsView;
import com.vesanieminen.froniusvisualizer.views.PriceCalculatorView;
import com.vesanieminen.froniusvisualizer.views.PriceListView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Duration;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;

/**
 * The product video of Liukuri, recorded from {@code docs/unified-testing/product-video-script.md}: why Liukuri
 * exists, the chart, the day-planning views, and the cost calculator on a household's own Datahub consumption.
 * Narration, callouts and title cards are drawn into the video when it is recorded:
 *
 * <pre>
 * ./mvnw test -Pplaywright -Dvaadin.testing.video=on -Dtest=LiukuriProductVideoTest
 * </pre>
 *
 * The video is kept as {@code target/product-videos/liukuri.webm}, with its captions as {@code liukuri.vtt}.
 * It runs on Playwright only: it types into the calculator's price fields and clicks the chart's zoom buttons through
 * Playwright, and on Browserless ticking the calculator's options does not reach their checkbox group (see the
 * findings in {@code docs/unified-testing/README.md}).
 */
@RequiresTestingTool(TestingTool.PLAYWRIGHT)
class LiukuriProductVideoTest extends LiukuriUiTest {

    static final Path VIDEO = Path.of("target/product-videos/liukuri.webm");

    @Test
    @DisplayName("Liukuri, from spot price to your own bill")
    void tourOfLiukuri(UnifiedPage page) {
        final ProductVideo video = ProductVideo.of(page).saveAs(VIDEO);
        video.title("Liukuri", "Finnish electricity spot prices, and what they mean for your bill");

        // 1. Why Liukuri exists
        page.navigate(NordpoolspotView.class);
        assertThat(page).isAt(NordpoolspotView.class);
        video.title("Autumn 2022", "The energy crisis");
        say(video, "Liukuri started in the energy crisis of autumn 2022.");
        say(video, "Its author's fixed-price contract was ending, and the next offer was about nine times the old price.");
        say(video, "Was spot price the safer choice? The author built a calculator to find out, on their own consumption.");
        final var chart = page.findComponent(Chart.class);
        try (var callout = video.annotate(chart, "Spot price", Duration.ZERO)) {
            say(video, "The answer was yes, and the calculator became Liukuri.");
        }
        final var logo = page.findComponent(Image.class).withAttribute("alt", "Liukuri");
        try (var callout = video.annotate(logo, "Liukuri: a snow sled", Duration.ZERO)) {
            say(video, "The name is Finnish for a snow sled: its fox rides the price curve down.");
        }
        final var vaadin = page.find(UnifiedLink.class).withText("Built with Vaadin");
        try (var callout = video.annotate(vaadin, "Open source, built with Vaadin", Duration.ZERO)) {
            say(video, "Liukuri is open source, built with Vaadin, and improved by its users' own contributions.");
        }

        // 2. Prices and the grid
        final var priceNow = page.find(UnifiedSpan.class).withText("Price now");
        assertThat(priceNow).isVisible();
        try (var callout = video.annotate(priceNow, "Price now, VAT included", Duration.ZERO)) {
            say(video, "The chart shows the Finnish spot price, VAT included, for the past week and the coming day.");
        }
        try (var callout = video.annotate(chart, "Production and consumption, from Fingrid", Duration.ZERO)) {
            say(video, "Against it: Finland's production and consumption, from Fingrid's open data.");
        }
        try (var callout = video.annotate(chart, "Wind production", Duration.ZERO)) {
            say(video, "Wind sets the price: lots of wind, cheap electricity; little wind, expensive.");
        }
        video.scene(Pace.SLOW, () -> zoom(page, chart, "1d"));
        say(video, "Zoom in on a single day, or look back over the whole week.");
        video.scene(Pace.SLOW, () -> zoom(page, chart, "7d"));

        // 3. Planning the day
        video.scene(Pace.SLOW, () -> menuItem(page, "Column chart").click());
        assertThat(page).isAt(ChartTemplateView.class);
        final var columns = page.findComponent(BarChartTemplate.class);
        try (var callout = video.annotate(columns, "Today's prices, hour by hour", Duration.ZERO)) {
            say(video, "The column chart is for planning the day: when to charge, heat or run the sauna.");
            say(video, "Colours compare each hour with the average: the cheapest, below average, above average.");
        }
        video.scene(Pace.SLOW, () -> menuItem(page, "Pörssisähkö group").click());
        assertThat(page).isAt(ChartTemplateViewForTimo.class);
        final var limits = page.findComponent(BarChartTemplateTimo.class);
        try (var callout = video.annotate(limits, "Under 5, under 10, over 10 c/kWh", Duration.ZERO)) {
            say(video, "This view uses fixed limits instead: under 5, under 10, and over 10 cents per kWh.");
        }
        video.scene(Pace.SLOW, () -> menuItem(page, "List").click());
        assertThat(page).isAt(PriceListView.class);
        final var current = page.find(UnifiedSpan.class).withAccessibleName("Current");
        scrollIntoView(current);
        try (var callout = video.annotate(current, "Now", Duration.ZERO)) {
            say(video, "Prefer a list to a graph? Every quarter hour of today and tomorrow, the current one marked.");
        }

        // 4. Your consumption from Datahub
        video.scene(Pace.SLOW, () -> menuItem(page, "Calculator").click());
        assertThat(page).isAt(PriceCalculatorView.class);
        final var datahub = page.find(UnifiedLink.class).withText("Open Datahub");
        try (var callout = video.annotate(datahub, "Fingrid Datahub", Duration.ZERO)) {
            say(video, "The calculator works on your own consumption, from Fingrid Datahub.");
            say(video, "Datahub holds the hourly consumption of every electricity contract in Finland, whatever your company.");
        }
        video.scene(Pace.SLOW, () -> page.find(UnifiedButton.class).withText("Click to show/hide help").click());
        final var step2 = page.find(UnifiedSpan.class).withTextContaining("Press energy reporting");
        assertThat(step2).isVisible();
        scrollIntoView(step2);
        try (var callout = video.annotate(step2, "Log in, pick your contract, energy reporting", Duration.ZERO)) {
            say(video, "Log in with your bank credentials, pick your contract, and open energy reporting.");
        }
        final var step2b = page.find(UnifiedSpan.class).withTextContaining("The first one is your consumption");
        scrollIntoView(step2b);
        try (var callout = video.annotate(step2b, "Consumption first, production second", Duration.ZERO)) {
            say(video, "Download the data: the first metering point is your consumption, a second one your solar production.");
        }
        final var upload = page.find(UnifiedUpload.class).visible();
        scrollIntoView(upload);
        try (var callout = video.annotate(upload, "Drop the Datahub file here", Duration.ZERO)) {
            say(video, "Drop the file here. A tick tells you Liukuri could read it.");
        }
        video.scene(Pace.SLOW, () -> page.step("Upload the consumption file exported from Datahub",
                () -> upload.upload(PriceCalculatorTest.CONSUMPTION)));
        final var endPeriod = page.find(UnifiedDateTimePicker.class).withLabel("End period");
        scrollIntoView(endPeriod);
        try (var callout = video.annotate(endPeriod, "A day ends at 23:00", Duration.ZERO)) {
            say(video, "The period comes from the file. A day ends at 23:00, the start of its last hour.");
        }

        // 5. What to compare
        final var calculations = page.findComponent(CheckboxGroup.class);
        scrollIntoView(calculations);
        try (var callout = video.annotate(calculations, "Select calculations", Duration.ZERO)) {
            say(video, "Spot price is always calculated. Add what you want to compare it with.");
        }
        final var fixed = page.find(UnifiedCheckbox.class).withLabel("Fixed price");
        video.scene(Pace.SLOW, fixed::check);
        try (var callout = video.annotate(fixed, "Fixed price", Duration.ZERO)) {
            say(video, "A fixed price, to see whether a fixed contract would have been cheaper.");
        }
        final var nightTransfer = page.find(UnifiedCheckbox.class).withLabel("Night transfer");
        video.scene(Pace.SLOW, () -> {
            page.find(UnifiedCheckbox.class).withLabel("General transfer").check();
            nightTransfer.check();
        });
        try (var callout = video.annotate(nightTransfer, "General or night transfer", Duration.ZERO)) {
            say(video, "General or night transfer: which tariff suits the way you really use electricity?");
        }
        final var production = page.find(UnifiedCheckbox.class).withLabel("Spot production price");
        try (var callout = video.annotate(production, "For solar panels", Duration.ZERO)) {
            say(video, "With solar panels, \"Spot production price\" values the surplus you sell.");
        }
        video.scene(Pace.SLOW, () -> page.find(UnifiedCheckbox.class).withLabel("Locked price").check());
        video.scene(Pace.SLOW, () -> priceField(page, "Fixed price").scrollIntoViewIfNeeded());
        say(video, "Each field shows an example, so you know what kind of number goes in.");
        video.scene(Pace.SLOW, () -> {
            fillPrice(page, "Fixed price", 9.5);
            fillPrice(page, "Locked price", 8.5);
            fillPrice(page, "General transfer", 5.26);
            fillPrice(page, "Day transfer", 5.11);
            fillPrice(page, "Night transfer", 3.12);
        });
        final var calculate = page.find(UnifiedButton.class).withText("Calculate costs");
        assertThat(calculate).isEnabled();
        video.scene(Pace.SLOW, calculate::click);

        // 6. Reading the results
        final var summary = page.find(UnifiedDetails.class).withSummaryText("Summary");
        assertThat(summary).isOpen();
        scrollIntoView(summary);
        try (var callout = video.annotate(summary, "Spot, fixed and locked, side by side", Duration.ZERO)) {
            say(video, "The summary puts the totals side by side: compare any line with the ones above and below it.");
        }
        final var profile = page.findComponent(Chart.class);
        scrollIntoView(profile);
        try (var callout = video.annotate(profile, "Consumption / cost per hour", Duration.ZERO)) {
            say(video, "The chart below is your consumption profile: how much you use at each hour of the day.");
        }
        try (var callout = video.annotate(profile, "Spot average during period", Duration.ZERO)) {
            say(video, "The flat line is the period's average spot price.");
        }
        try (var callout = video.annotate(profile, "Own spot average per hour", Duration.ZERO)) {
            say(video, "The other line is your price at each hour. Where it dips below the average, that hour lowered your price.");
            say(video, "Move what you can to the hours below the line: heating, the car, the sauna.");
        }

        // 7. Consumption impact
        final var ownAverage = page.find(UnifiedSpan.class).withText("Own avg. spot price (incl. margin)");
        scrollIntoView(ownAverage);
        try (var callout = video.annotate(ownAverage, "Weighted by when you used it", Duration.ZERO)) {
            say(video, "Your own average price is weighted by when you used electricity.");
        }
        final var spotDifference = page.find(UnifiedSpan.class).withText("Spot difference");
        assertThat(spotDifference).isVisible();
        scrollIntoView(spotDifference);
        try (var callout = video.annotate(spotDifference, "Your consumption impact", Duration.ZERO)) {
            say(video, "Compare it with the month's plain average: the difference is your consumption impact.");
            video.narrate("Own average 12.5 cents, market 13.5: an impact of minus 1 cent per kWh.", Duration.ofSeconds(7));
            say(video, "Negative means your timing saved money; positive, that it cost you.");
        }

        // 8. Price locking
        final var locked = page.find(UnifiedDetails.class).withSummaryText("Locked price");
        scrollIntoView(locked);
        say(video, "Some spot contracts let you lock the average price of coming months in advance.");
        say(video, "You still pay spot, so your consumption impact still counts, on top of the price you locked.");
        say(video, "A lock of 8.5 cents with an impact of minus 1 makes 7.5 cents, plus the contract's margin.");
        final var lockedCost = page.find(UnifiedSpan.class).withText("Locked price cost");
        scrollIntoView(lockedCost);
        try (var callout = video.annotate(lockedCost, "Locked price cost", Duration.ZERO)) {
            say(video, "Enter your locked price, and Liukuri compares it with spot on your own consumption.");
        }

        // 9. Choosing a contract
        scrollIntoView(summary);
        try (var callout = video.annotate(summary, "What each would have cost", Duration.ZERO)) {
            say(video, "Fixed, spot, or spot with price locking: Liukuri won't choose for you.");
            say(video, "It shows what each would have cost on your own consumption, so the choice is yours.");
        }
        assertThat(page).hasNoErrors();

        // 10. Price alerts
        final var notifications = menuItem(page, "Notifications");
        try (var callout = video.annotate(notifications, "Price alerts", Duration.ZERO)) {
            say(video, "Add Liukuri to your phone's home screen to get an alert when the price crosses your limit.");
        }
        video.scene(Pace.SLOW, notifications::click);
        assertThat(page).isAt(NotificationsView.class);

        video.endNarration();
        video.outro("Liukuri", "liukuri.fi");
    }

    /**
     * Narrates {@code text}, held a third longer than it takes to read: long enough for the voice that CI adds
     * ({@code voice_product_video.py}) to say it before the next line, numbers included.
     */
    private static void say(ProductVideo video, String text) {
        video.narrate(text, ProductVideo.readingTime(text).multipliedBy(4).dividedBy(3));
    }

    /** Clicks a zoom button of the chart's range selector, drawn by Highcharts inside the chart. */
    private static void zoom(UnifiedPage page, HasEscapeHatch chart, String range) {
        page.step("Zoom the chart to " + range, () -> chart.unwrap(Locator.class)
                .locator(".highcharts-range-selector-buttons .highcharts-button")
                .filter(new Locator.FilterOptions().setHasText(range))
                .click());
    }

    /**
     * Types {@code value} into the price field labelled {@code label}. The calculator's price fields are superfields
     * {@code SuperDoubleField}s, which the Unified finders do not know, so this goes through the Playwright page.
     */
    private static void fillPrice(UnifiedPage page, String label, double value) {
        page.step("Enter " + value + " in “" + label + "”", () -> {
            final var input = priceField(page, label);
            input.fill(String.valueOf(value));
            input.press("Tab");
        });
    }

    private static Locator priceField(UnifiedPage page, String label) {
        return page.unwrap(Page.class).getByRole(AriaRole.TEXTBOX,
                new Page.GetByRoleOptions().setName(label).setExact(true));
    }

    /** Scrolls {@code component} into view, for the viewer. */
    private static void scrollIntoView(HasEscapeHatch component) {
        component.tryUnwrap(Locator.class).ifPresent(Locator::scrollIntoViewIfNeeded);
    }
}
