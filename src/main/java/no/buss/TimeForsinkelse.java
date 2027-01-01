package no.buss;

public record TimeForsinkelse(int time, String stopp, String retning, int antall,
                    int snittSekund, double andelForTidlig, double andelOverGrense) {
}
