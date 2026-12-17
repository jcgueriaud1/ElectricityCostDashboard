package com.vesanieminen.froniusvisualizer.ui;

import com.vesanieminen.froniusvisualizer.services.Nordpool60MinSpotService;
import com.vesanieminen.froniusvisualizer.services.NordpoolSpotService;
import com.vesanieminen.froniusvisualizer.services.PriceCalculatorService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * The application starts offline on the "test" profile, with the fixed price data loaded.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(OfflinePriceData.class)
class OfflinePriceDataTest {

    static {
        OfflinePriceData.skipStartupFetches();
    }

    @Test
    void pricesEndTomorrow() {
        final var tomorrow = LocalDate.now(OfflinePriceData.FI).plusDays(1);
        assertEquals(tomorrow, PriceCalculatorService.spotDataEnd.atZone(OfflinePriceData.FI).toLocalDate());
        assertEquals(tomorrow, PriceCalculatorService.spotDataEnd_60min.atZone(OfflinePriceData.FI).toLocalDate());
        assertEquals(24 * 4, PriceCalculatorService.getPricesToday().size());
    }

    @Test
    void nordPoolHasTheLastWeek() {
        assertFalse(NordpoolSpotService.getLatest7DaysList().isEmpty());
        assertFalse(Nordpool60MinSpotService.getLatest7DaysList().isEmpty());
        assertEquals(LocalDate.now(OfflinePriceData.FI).plusDays(1),
                NordpoolSpotService.getPriceList().getLast().timeInstant().atZone(OfflinePriceData.FI).toLocalDate());
    }
}
