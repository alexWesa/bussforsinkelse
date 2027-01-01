package no.buss;

import java.time.LocalDate;

public record Filter(int grense, LocalDate fraDato, LocalDate tilDato, String stopp) {
}
