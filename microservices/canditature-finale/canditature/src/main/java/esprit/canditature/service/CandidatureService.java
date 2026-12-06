package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Candidature;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.CandidatureRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class CandidatureService {

    private final CandidatureRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureService(CandidatureRepository repository, CandidatClient candidatClient, JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public CandidatureResponse add(CandidatureRequest request) {
        if (request == null || request.candidateId() == null || request.jobId() == null) {
            throw badRequest("candidateId et jobId sont obligatoires");
        }
        requireMotivation(request.motivation());
        checkNotInFuture(request.applicationDate());                          // règle 5 -> 400

        Candidate candidate = candidatClient.findById(request.candidateId()); // règle 1 -> 404
        JobResponse job = jobClient.findById(request.jobId());                // règle 2 -> 404

        if (!job.available()) {                                               // règle 3 -> 409
            throw conflict("Ce job n'est plus disponible");
        }
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) { // règle 4 -> 409
            throw conflict("Ce candidat a déjà postulé à ce job");
        }

        Candidature c = new Candidature();
        c.setCandidateId(request.candidateId());
        c.setJobId(request.jobId());
        c.setMotivation(request.motivation().trim());
        c.setApplicationDate(request.applicationDate() != null ? request.applicationDate() : LocalDate.now());

        Candidature saved;
        try {
            saved = repository.saveAndFlush(c);
        } catch (DataIntegrityViolationException e) {
            throw conflict("Ce candidat a déjà postulé à ce job");
        }
        return new CandidatureResponse(saved.getId(), saved.getMotivation(), saved.getApplicationDate(), candidate, job);
    }

    public List<CandidatureSummary> getAll(Long candidateId, Long jobId) {
        List<Candidature> list;
        if (candidateId != null && jobId != null) list = repository.findByCandidateIdAndJobId(candidateId, jobId);
        else if (candidateId != null) list = repository.findByCandidateId(candidateId);
        else if (jobId != null) list = repository.findByJobId(jobId);
        else list = repository.findAll();
        return list.stream().map(this::toSummary).toList();
    }

    public CandidatureResponse getById(Long id) {
        Candidature c = find(id);
        Candidate candidate = candidatClient.findById(c.getCandidateId());
        JobResponse job = jobClient.findById(c.getJobId());
        return new CandidatureResponse(c.getId(), c.getMotivation(), c.getApplicationDate(), candidate, job);
    }

    public CandidatureSummary update(Long id, CandidatureUpdateRequest request) {
        Candidature c = find(id);
        if (request == null || (request.motivation() == null && request.applicationDate() == null)) {
            throw badRequest("Fournir motivation et/ou applicationDate");
        }
        if (request.motivation() != null) {
            requireMotivation(request.motivation());
            c.setMotivation(request.motivation().trim());
        }
        if (request.applicationDate() != null) {
            checkNotInFuture(request.applicationDate());
            c.setApplicationDate(request.applicationDate());
        }
        return toSummary(repository.save(c));
    }

    public void delete(Long id) {
        repository.delete(find(id));
    }

    // ---------------------------------------------------------------- helpers
    private Candidature find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidature introuvable"));
    }

    private void requireMotivation(String m) {
        if (m == null || m.isBlank()) throw badRequest("La motivation est obligatoire");
    }

    private void checkNotInFuture(LocalDate d) {
        if (d != null && d.isAfter(LocalDate.now()))
            throw badRequest("La date de candidature ne peut pas être dans le futur");
    }

    private ResponseStatusException badRequest(String msg) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg); }
    private ResponseStatusException conflict(String msg) { return new ResponseStatusException(HttpStatus.CONFLICT, msg); }

    private CandidatureSummary toSummary(Candidature c) {
        return new CandidatureSummary(c.getId(), c.getCandidateId(), c.getJobId(), c.getMotivation(), c.getApplicationDate());
    }
}