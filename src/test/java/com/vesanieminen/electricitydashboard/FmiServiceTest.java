package com.vesanieminen.electricitydashboard;

import com.vesanieminen.froniusvisualizer.services.FmiService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Calls the live FMI web service: excluded by default, run with {@code -Dgroups=network}.
 */
@Slf4j
@Tag("network")
public class FmiServiceTest {
    @Test
    public void testFmi() {
        var observations = FmiService.getObservations().getObservations();

        for (var observation : observations) {
            System.out.println(observation.getName());
            System.out.println(FmiService.parseFmiTimestamp(observation.getLocaltime(), observation.getLocaltz()));
        }
    }
}