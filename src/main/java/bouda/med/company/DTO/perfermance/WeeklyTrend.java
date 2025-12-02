package bouda.med.company.DTO.perfermance;

import java.time.LocalDateTime;

public record WeeklyTrend(LocalDateTime semaineDebut, int nombreTaches) {}