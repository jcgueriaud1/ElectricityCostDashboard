package com.vesanieminen.froniusvisualizer.ui;

import com.fatboyindustrial.gsonjavatime.Converters;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.vesanieminen.froniusvisualizer.services.FingridService;
import com.vesanieminen.froniusvisualizer.services.FmiService;
import com.vesanieminen.froniusvisualizer.services.Nordpool60MinSpotService;
import com.vesanieminen.froniusvisualizer.services.NordpoolSpotService;
import com.vesanieminen.froniusvisualizer.services.PriceCalculatorService;
import com.vesanieminen.froniusvisualizer.services.SahkovatkainService;
import com.vesanieminen.froniusvisualizer.services.SpotHintaService;
import com.vesanieminen.froniusvisualizer.services.model.FingridLiteResponse;
import com.vesanieminen.froniusvisualizer.services.model.FingridRealtimeResponse;
import com.vesanieminen.froniusvisualizer.services.model.FmiObservationResponse;
import com.vesanieminen.froniusvisualizer.services.model.NordpoolPrice;
import com.vesanieminen.froniusvisualizer.services.model.PakastinResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.test.context.TestConfiguration;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads fixed spot prices into the application's static price caches, so that UI tests never call the
 * external price APIs (Nord Pool, sahkotin.fi, FMI, spot-hinta.fi, Fingrid) and every run sees the same prices.
 * <p>
 * The source is {@code pakastin-60min.json}, the real hourly Finnish spot prices committed in the repository
 * (2020 to October 2025). The prices are moved forward by whole weeks so that they end tomorrow at 23:00
 * Finnish time, which keeps weekday patterns and gives the views a "today" and a "tomorrow".
 * <p>
 * The services keep their data in private static fields and fetch it themselves, so this class sets some of
 * those fields by reflection rather than changing the application.
 */
@TestConfiguration(proxyBeanMethods = false)
public class OfflinePriceData {

    /** Read by {@code Executor}: set before the Spring context starts, it skips the startup fetches. */
    public static final String INITIAL_DATA_FETCH_DONE = "initialDataFetchDone";

    static final ZoneId FI = ZoneId.of("Europe/Helsinki");
    static final Path SOURCE = Path.of("pakastin-60min.json");
    /** Six days of real 3-minute Fingrid production and consumption data, 4 to 9 October 2022. */
    static final Path FINGRID_SOURCE = Path.of("src/main/resources/data/fingrid/realtimedata.json");
    static final Path WORK_DIR = Path.of("target", "test-price-data");
    static final Path FILE_60MIN = WORK_DIR.resolve("pakastin-60min.json");
    static final Path FILE_15MIN = WORK_DIR.resolve("pakastin-15min.json");

    private static boolean loaded;

    /**
     * Makes {@code Executor} skip its startup fetches. Must run before the Spring context starts: a test class
     * calls it from a static initializer (Surefire also sets the property for the whole run).
     */
    public static void skipStartupFetches() {
        System.setProperty(INITIAL_DATA_FETCH_DONE, "true");
    }

    @PostConstruct
    void load() throws Exception {
        loadOnce();
    }

    public static synchronized void loadOnce() throws Exception {
        if (loaded) {
            return;
        }
        final var hourly = shiftedHourlyPrices();
        Files.createDirectories(WORK_DIR);
        Files.writeString(FILE_60MIN, toPakastinJson(hourly, 1));
        Files.writeString(FILE_15MIN, toPakastinJson(hourly, 4));
        loadCalculatorPrices();

        final var weekStart = LocalDate.now(FI).minusDays(7).atStartOfDay(FI).toInstant();
        seedNordpool(NordpoolSpotService.class, NordpoolSpotService.getPriceList(), NordpoolSpotService.getPriceMap(),
                hourly, weekStart, 4);
        seedNordpool(Nordpool60MinSpotService.class, Nordpool60MinSpotService.getPriceList(),
                Nordpool60MinSpotService.getPriceMap(), hourly, weekStart, 1);

        loadFingrid();

        // no price prediction, temperature forecast or observations
        setStatic(SahkovatkainService.class, "hourPrices", new ArrayList<SahkovatkainService.HourPrice>());
        setStatic(SpotHintaService.class, "spotHintaResponse", List.of());
        setStatic(FmiService.class, "lastResponse", new FmiObservationResponse(new FmiObservationResponse.FmiObservation[0]));
        setStatic(FmiService.class, "nextUpdate", LocalDateTime.now(FI).plusYears(1));
        loaded = true;
    }

    /**
     * Puts this class's prices back into {@code PriceCalculatorService}, once they were loaded. Unit tests such as
     * {@code UtilsTest} load their own price files into it, and they share the JVM with the UI tests: each UI test
     * class calls this first, so it never reads what a unit test left there.
     */
    public static synchronized void restoreCalculatorPrices() {
        if (loaded) {
            loadCalculatorPrices();
        }
    }

    private static void loadCalculatorPrices() {
        PriceCalculatorService.readSpotFileAndUpdateSpotData_60min(FILE_60MIN.toString());
        PriceCalculatorService.readSpotFileAndUpdateSpotData(FILE_15MIN.toString());
    }

    /**
     * Fingrid's production and consumption, moved forward by whole days so that its last day is today, up to now.
     * The wind production estimate for the next 36 hours repeats the wind production of two days before.
     */
    static void loadFingrid() throws Exception {
        final var json = JsonParser.parseString(Files.readString(FINGRID_SOURCE)).getAsJsonObject();
        final var lastDay = LocalDate.of(2022, 10, 9);
        final long shiftDays = ChronoUnit.DAYS.between(lastDay, LocalDate.now(FI));
        final var now = ZonedDateTime.now(FI);

        final var response = new FingridRealtimeResponse();
        response.HydroPower = fingridSeries(json.getAsJsonArray("HydroPower"), shiftDays, now);
        response.NuclearPower = fingridSeries(json.getAsJsonArray("NuclearPower"), shiftDays, now);
        response.WindPower = fingridSeries(json.getAsJsonArray("WindPower"), shiftDays, now);
        response.SolarPower = fingridSeries(json.getAsJsonArray("SolarPower"), shiftDays, now);
        response.Consumption = fingridSeries(json.getAsJsonArray("Consumption"), shiftDays, now);
        response.NetImportExport = fingridSeries(json.getAsJsonArray("NetImportExport"), shiftDays, now);

        final var windEstimate = new ArrayList<FingridLiteResponse>();
        for (var data : fingridSeries(json.getAsJsonArray("WindPower"), shiftDays + 2, now.plusHours(36))) {
            if (data.startTime.isAfter(now)) {
                final var estimate = new FingridLiteResponse();
                estimate.startTime = data.startTime;
                estimate.value = data.value;
                windEstimate.add(estimate);
            }
        }
        setStatic(FingridService.class, "cachedFingridRealtimeResponse", response);
        setStatic(FingridService.class, "cachedWindEstimateResponses", windEstimate);
        FingridService.fingridDataUpdated = now.toLocalDateTime();
    }

    private static List<FingridRealtimeResponse.Data> fingridSeries(Iterable<JsonElement> source, long shiftDays,
                                                                   ZonedDateTime until) {
        final var result = new ArrayList<FingridRealtimeResponse.Data>();
        for (var element : source) {
            final var item = element.getAsJsonObject();
            final var start = ZonedDateTime.parse(item.get("start_time").getAsString())
                    .withZoneSameInstant(FI).plusDays(shiftDays);
            // the service keeps one value per quarter hour
            if (start.isAfter(until) || start.getMinute() % 15 != 1) {
                continue;
            }
            final var data = new FingridRealtimeResponse.Data();
            data.startTime = start.minusMinutes(1);
            data.value = item.get("value").getAsDouble();
            result.add(data);
        }
        return result;
    }

    /** Hourly prices in EUR/MWh, without VAT, ending tomorrow at 23:00 Finnish time. */
    static LinkedHashMap<Instant, Double> shiftedHourlyPrices() throws IOException {
        final var gson = Converters.registerAll(new GsonBuilder()).create();
        final var source = gson.fromJson(Files.readString(SOURCE), PakastinResponse.class).prices;
        final var targetEnd = LocalDate.now(FI).plusDays(1).atTime(23, 0).atZone(FI).toInstant();
        final var sourceEnd = source.getLast().date;
        final long days = ChronoUnit.DAYS.between(sourceEnd, targetEnd);
        final long shiftDays = (days / 7 + 1) * 7;
        final var result = new LinkedHashMap<Instant, Double>();
        for (var price : source) {
            final var date = price.date.plus(shiftDays, ChronoUnit.DAYS);
            if (!date.isAfter(targetEnd)) {
                result.put(date, price.value);
            }
        }
        return result;
    }

    /** The JSON format sahkotin.fi returns and the application stores on disk; values in EUR/MWh. */
    static String toPakastinJson(Map<Instant, Double> hourly, int slotsPerHour) {
        final var sb = new StringBuilder("{\"prices\":[");
        final long minutes = 60 / slotsPerHour;
        boolean first = true;
        for (var e : hourly.entrySet()) {
            for (int i = 0; i < slotsPerHour; i++) {
                sb.append(first ? "" : ",").append("{\"date\":\"")
                        .append(e.getKey().plus(i * minutes, ChronoUnit.MINUTES))
                        .append("\",\"value\":").append(e.getValue()).append('}');
                first = false;
            }
        }
        return sb.append("]}").toString();
    }

    /** Fills a Nord Pool service the way its API response would: prices in c/kWh without VAT. */
    private static void seedNordpool(Class<?> service, List<NordpoolPrice> list, Map<Instant, Double> map,
                                     Map<Instant, Double> hourly, Instant from, int slotsPerHour) throws Exception {
        list.clear();
        map.clear();
        final long minutes = 60 / slotsPerHour;
        final var entries = new ArrayList<Object>();
        for (var e : hourly.entrySet()) {
            if (e.getKey().isBefore(from)) {
                continue;
            }
            for (int i = 0; i < slotsPerHour; i++) {
                final var start = e.getKey().plus(i * minutes, ChronoUnit.MINUTES);
                final double cents = e.getValue() / 10;
                list.add(new NordpoolPrice(cents, start.toEpochMilli()));
                map.put(start, cents);
            }
        }
        // getUpdatedAt() and hasBeenUpdatedSuccessfullyToday() read the last response
        final Object response = service == Nordpool60MinSpotService.class
                ? new Nordpool60MinSpotService.NordpoolResponse("EUR", List.of(), Instant.now().toString())
                : new NordpoolSpotService.NordpoolResponse("EUR", List.of(), Instant.now().toString());
        setStatic(service, "nordpoolResponse", response);
    }

    private static void setStatic(Class<?> type, String name, Object value) throws Exception {
        final Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
