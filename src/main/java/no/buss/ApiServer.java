package no.buss;

import io.javalin.Javalin;

public class ApiServer {

    public static void main(String[] args) {

        String url = System.getenv().getOrDefault("DB_URL",
                "jdbc:postgresql://localhost:5432/bussforsinkelse");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        StatistikkRepository repo = new StatistikkRepository(url, user, password);


        Javalin app = Javalin.create( config -> {

            config.routes.get("/", ctx -> ctx.result("REST API for bussprosjekt"));

            config.routes.get("/stoppesteder", ctx -> {
                ctx.json(repo.getStoppesteder());
            }
            );

        }).start("127.0.0.1", 7070);
    }
}
