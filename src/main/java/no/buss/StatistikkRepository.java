package no.buss;

import java.sql.*;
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
}
