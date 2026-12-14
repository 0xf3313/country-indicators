package project.model;

public record Country(String name, String region, int rank, double score, double error,
                      double economy, double family, double health, double freedom,
                      double trust, double generosity, double residual) {
}
