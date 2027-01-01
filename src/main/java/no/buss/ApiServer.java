package no.buss;

import io.javalin.Javalin;
import io.javalin.http.*;

import java.sql.SQLException;
import java.time.DateTimeException;
import java.time.LocalDate;

public class ApiServer {

    public static void main(String[] args) {

        String url = System.getenv().getOrDefault("DB_URL",
                "jdbc:postgresql://localhost:5432/bussforsinkelse");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        StatistikkRepository repo = new StatistikkRepository(url, user, password);


        Javalin app = Javalin.create( config -> {
            config.http.defaultContentType = "text/plain; charset=utf-8";

            config.routes.get("/", ctx -> ctx.result("REST API for bussprosjekt"));

            config.routes.get("/stoppesteder", ctx -> {
                ctx.json(repo.getStoppesteder());
            }
            );

            config.routes.get("/forsinkelser", ctx -> {
                int grense = ctx.queryParamAsClass("grense", Integer.class)
                        .check(g -> g >= 0 && g <= 60, "grense må være mellom 0 og 60 minutter")
                        .getOrDefault(3);

                LocalDate fraDato = lesDato(ctx, "fraDato");
                LocalDate tilDato = lesDato(ctx, "tilDato");

                if (fraDato != null && tilDato != null && fraDato.isAfter(tilDato)) {
                    throw new BadRequestResponse("fraDato kan ikke være etter tilDato, " +
                            "dato som dukker opp først i kalenderen, skal være først her");
                }
                String stopp = lesStopp(ctx, repo);

                ctx.json(repo.getForsinkelse(grense, fraDato, tilDato, stopp));
            });

            config.routes.get("/forsinkelser/linjer", ctx -> {
                int grense = ctx.queryParamAsClass("grense", Integer.class)
                        .check(g -> g >= 0 && g <= 60, "grense må være mellom 0 og 60 minutter")
                        .getOrDefault(3);

                LocalDate fraDato = lesDato(ctx, "fraDato");
                LocalDate tilDato = lesDato(ctx, "tilDato");

                if (fraDato != null && tilDato != null && fraDato.isAfter(tilDato)) {
                    throw new BadRequestResponse("fraDato kan ikke være etter tilDato, " +
                            "dato som dukker opp først i kalenderen, skal være først her");
                }
                String stopp = lesStopp(ctx, repo);

                ctx.json(repo.getLinje(grense, fraDato, tilDato, stopp));
            });

            config.routes.get("/forsinkelser/timer", ctx -> {
                int grense = ctx.queryParamAsClass("grense", Integer.class)
                        .check(g -> g >= 0 && g <= 60, "grense må være mellom 0 og 60 minutter")
                        .getOrDefault(3);

                LocalDate fraDato = lesDato(ctx, "fraDato");
                LocalDate tilDato = lesDato(ctx, "tilDato");

                if (fraDato != null && tilDato != null && fraDato.isAfter(tilDato)) {
                    throw new BadRequestResponse("fraDato kan ikke være etter tilDato, " +
                            "dato som dukker opp først i kalenderen, skal være først her");
                }
                String stopp = lesStopp(ctx, repo);

                ctx.json(repo.getTimer(grense, fraDato, tilDato, stopp));
            });

        }).start("127.0.0.1", 7070);
    }


    private static LocalDate lesDato(Context ctx, String navn) {
        String verdi = ctx.queryParam(navn);
        if (verdi == null) {
            return null;
        }
        try {
            return LocalDate.parse(verdi);
        } catch (DateTimeException e) {
            throw new BadRequestResponse(navn + " må være en dato på format: år-mnd-dag");
        }
    }

    private static String lesStopp(Context ctx, StatistikkRepository repo) throws SQLException {
        String verdi = ctx.queryParam("stopp");
        if (verdi == null) {
            return null;
        }
        for (Stoppested s : repo.getStoppesteder()) {
            if (s.id().equals(verdi)) {
                return verdi;
            }
        }
        throw new BadRequestResponse(verdi + " finnes ikke i databasen. Se /stoppesteder for gyldige stopp");
    }
}
