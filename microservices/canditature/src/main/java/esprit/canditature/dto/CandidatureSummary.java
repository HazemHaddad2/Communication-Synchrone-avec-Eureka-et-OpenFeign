package esprit.canditature.dto;

import java.time.LocalDate;

public record CandidatureSummary(Long id, Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {}