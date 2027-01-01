package no.buss;

public record LinjeForsinkelse(String linje, String stopp, String retning, int antall,
                    int snittSekund, double andelForTidlig, double andelOverGrense) {
}
