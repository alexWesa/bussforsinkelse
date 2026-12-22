package no.buss;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static java.time.LocalDate.now;


public class Main {

    public static void main(String[] args) throws Exception {
        EnturClient entur = new EnturClient();
        List<String> stopIDs = List.of("NSR:StopPlace:31821", "NSR:StopPlace:31806");
        collectOne(entur, stopIDs);

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(
                () -> {
                    try {
                        collectOne(entur, stopIDs);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }, 0, 30, TimeUnit.SECONDS);

        }

    private static void collectOne(EnturClient entur, List<String> stopIDs) throws SQLException {
        String url = "jdbc:postgresql://localhost:5432/bussforsinkelse";
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            DepartureRepository repo = new DepartureRepository(conn);
            Set<String> knownQuays = repo.knownQuayIDs();

            int saved = 0;
            for (String stopID : stopIDs) {
                try {
                    for (Departure dep : entur.getDepartures(stopID)) {
                        if (knownQuays.contains(dep.quayID())) {
                            repo.save(dep);
                            saved ++;
                        }

                    }
                } catch (Exception e) {
                    System.err.println(OffsetDateTime.now() + " Error for " + stopID + ": " + e.getMessage());
                }
            }
            System.out.println(OffsetDateTime.now() + "Saved " + saved + " departures");

        } catch (Exception e) {
            System.err.println(OffsetDateTime.now() + "Error: " + e.getMessage());
        }
    }
}

