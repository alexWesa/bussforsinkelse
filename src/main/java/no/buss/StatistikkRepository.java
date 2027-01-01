package no.buss;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StatistikkRepository {

    private final String url;
    private final String user;
    private final String password;

    public StatistikkRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }


    public List<Stoppested> getStoppesteder() throws SQLException {
        String sql = "SELECT stop_id, name FROM stop_place ORDER BY name";

        List<Stoppested> resultat = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(new Stoppested(rs.getString("stop_id"), rs.getString("name")));
            }
        }



        return  resultat;
    }

    public List<Forsinkelse> getForsinkelse(int grense, LocalDate fraDato, LocalDate tilDato, String stopp) throws SQLException {

        String sql = """ 
           SELECT s.name AS stopp,
           q.description AS retning,
           count(*) AS antall,
           round(avg(extract(epoch FROM d.expected_time - d.aimed_time))) AS snitt_sekunder,
           round(avg(CASE WHEN d.expected_time - d.aimed_time < interval '-30 seconds'
                          THEN 1.0 ELSE 0 END), 3) AS andel_for_tidlig,
           round(avg(CASE WHEN d.expected_time - d.aimed_time > make_interval(mins => ?)
                          THEN 1.0 ELSE 0 END), 3) AS andel_over_grense
            FROM departure d
            JOIN quay q ON q.quay_id = d.quay_id
            JOIN stop_place s ON s.stop_id = q.stop_id
            WHERE d.realtime AND NOT d.cancelled
              AND d.last_seen >= d.expected_time - interval '2 minutes'
              AND (?::date IS NULL OR d.service_date >= ?::date)
              AND (?::date IS NULL OR d.service_date <= ?::date)
              AND (?::text IS NULL OR s.stop_id = ?::text)
            GROUP BY s.name, q.description
            ORDER BY s.name, q.description;
                """;

        List<Forsinkelse> resultat = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, grense);
            ps.setObject(2, fraDato);
            ps.setObject(3, fraDato);
            ps.setObject(4, tilDato);
            ps.setObject(5, tilDato);
            ps.setString(6, stopp);
            ps.setString(7, stopp);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new Forsinkelse(rs.getString("stopp"), rs.getString("retning"),
                            rs.getInt("antall"), rs.getInt("snitt_sekunder"),rs.getDouble("andel_for_tidlig"),
                            rs.getDouble("andel_over_grense")));
                }
            }


            return resultat;
        }
    }


    public List<LinjeForsinkelse> getLinje(int grense, LocalDate fraDato, LocalDate tilDato, String stopp) throws SQLException {
        String sql = """ 
           SELECT s.name AS stopp,
           d.line_code AS linje,
           q.description AS retning,
           count(*) AS antall,
           round(avg(extract(epoch FROM d.expected_time - d.aimed_time))) AS snitt_sekunder,
           round(avg(CASE WHEN d.expected_time - d.aimed_time < interval '-30 seconds'
                          THEN 1.0 ELSE 0 END), 3) AS andel_for_tidlig,
           round(avg(CASE WHEN d.expected_time - d.aimed_time > make_interval(mins => ?)
                          THEN 1.0 ELSE 0 END), 3) AS andel_over_grense
            FROM departure d
            JOIN quay q ON q.quay_id = d.quay_id
            JOIN stop_place s ON s.stop_id = q.stop_id
            WHERE d.realtime AND NOT d.cancelled
              AND d.last_seen >= d.expected_time - interval '2 minutes'
              AND (?::date IS NULL OR d.service_date >= ?::date)
              AND (?::date IS NULL OR d.service_date <= ?::date)
              AND (?::text IS NULL OR s.stop_id = ?::text)
            GROUP BY s.name, d.line_code, q.description
            ORDER BY s.name, d.line_code, q.description;
                """;


        List<LinjeForsinkelse> resultat = new ArrayList<>();


        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, grense);
            ps.setObject(2, fraDato);
            ps.setObject(3, fraDato);
            ps.setObject(4, tilDato);
            ps.setObject(5, tilDato);
            ps.setString(6, stopp);
            ps.setString(7, stopp);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new LinjeForsinkelse(rs.getString("linje"), rs.getString("stopp"), rs.getString("retning"),
                            rs.getInt("antall"), rs.getInt("snitt_sekunder"),rs.getDouble("andel_for_tidlig"),
                            rs.getDouble("andel_over_grense")));
                }
            }


            return resultat;
        }
    }

    public List<TimeForsinkelse> getTimer(int grense, LocalDate fraDato, LocalDate tilDato, String stopp) throws SQLException {

        String sql = """ 
           SELECT s.name AS stopp,
           extract(hour FROM d.aimed_time AT TIME ZONE 'Europe/Oslo')::int AS time,
           q.description AS retning,
           count(*) AS antall,
           round(avg(extract(epoch FROM d.expected_time - d.aimed_time))) AS snitt_sekunder,
           round(avg(CASE WHEN d.expected_time - d.aimed_time < interval '-30 seconds'
                          THEN 1.0 ELSE 0 END), 3) AS andel_for_tidlig,
           round(avg(CASE WHEN d.expected_time - d.aimed_time > make_interval(mins => ?)
                          THEN 1.0 ELSE 0 END), 3) AS andel_over_grense
            FROM departure d
            JOIN quay q ON q.quay_id = d.quay_id
            JOIN stop_place s ON s.stop_id = q.stop_id
            WHERE d.realtime AND NOT d.cancelled
              AND d.last_seen >= d.expected_time - interval '2 minutes'
              AND (?::date IS NULL OR d.service_date >= ?::date)
              AND (?::date IS NULL OR d.service_date <= ?::date)
              AND (?::text IS NULL OR s.stop_id = ?::text)
            GROUP BY s.name, time, q.description
            ORDER BY s.name, time, q.description;
                """;

        List<TimeForsinkelse> resultat = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, grense);
            ps.setObject(2, fraDato);
            ps.setObject(3, fraDato);
            ps.setObject(4, tilDato);
            ps.setObject(5, tilDato);
            ps.setString(6, stopp);
            ps.setString(7, stopp);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(new TimeForsinkelse(rs.getInt("time"), rs.getString("stopp"), rs.getString("retning"),
                            rs.getInt("antall"), rs.getInt("snitt_sekunder"), rs.getDouble("andel_for_tidlig"),
                            rs.getDouble("andel_over_grense")));
                }
            }


            return resultat;
        }
    }

}
