package no.buss;

public record Forsinkelse(String stopp, String retning, int antall,
                          int snittSekund, double andelOverGrense) {
}
