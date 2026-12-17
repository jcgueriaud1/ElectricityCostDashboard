package com.vesanieminen.froniusvisualizer.ui;

import com.vaadin.testing.unified.UnifiedPage;
import com.vaadin.testing.unified.component.UnifiedHeading;
import com.vaadin.testing.unified.component.UnifiedListItem;
import com.vaadin.testing.unified.component.UnifiedSpan;
import com.vesanieminen.froniusvisualizer.services.NordpoolSpotService;
import com.vesanieminen.froniusvisualizer.views.PriceListView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.regex.Pattern;

import static com.vaadin.testing.unified.assertion.UnifiedAssertions.assertThat;
import static com.vesanieminen.froniusvisualizer.ui.OfflinePriceData.FI;

/**
 * The list shows 15-minute prices by default. The UI's locale is the browser's (en-US here) until the visitor picks a
 * language, so dates read "December 17, 2026".
 */
class PriceListTest extends LiukuriUiTest {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(Locale.US);

    @Test
    @DisplayName("A visitor sees today's and tomorrow's prices, with the current quarter hour marked")
    void showsTodayAndTomorrow(UnifiedPage page) {
        // given
        final var today = LocalDate.now(FI);
        final var now = ZonedDateTime.now(FI);
        final var quarter = now.truncatedTo(ChronoUnit.HOURS).plusMinutes(now.getMinute() / 15 * 15L);

        // when
        page.navigate(PriceListView.class);

        // then
        assertThat(page.find(UnifiedHeading.class).withText(DAY.format(today))).isVisible();
        assertThat(page.find(UnifiedHeading.class).withText(DAY.format(today.plusDays(1)))).isVisible();
        assertThat(page.find(UnifiedSpan.class).withAccessibleName("Current")).isVisible();
        assertThat(page.find(UnifiedListItem.class).withTextMatching(
                Pattern.quote(quarter.format(DateTimeFormatter.ofPattern("HH:mm"))) + "\\s*" + Pattern.quote(priceWithVat(quarter))))
                .isVisible();
    }

    /** The price with VAT as the list shows it, from the fixed test data. */
    private static String priceWithVat(ZonedDateTime quarter) {
        final double cents = NordpoolSpotService.getPriceMap().get(quarter.toInstant());
        return String.format(Locale.US, "%.2f¢", cents * 1.255);
    }
}
