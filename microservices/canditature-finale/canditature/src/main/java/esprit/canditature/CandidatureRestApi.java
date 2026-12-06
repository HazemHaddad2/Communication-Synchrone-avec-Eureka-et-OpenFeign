package esprit.canditature;

import esprit.canditature.dto.*;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.service.CandidatureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mic3/candidature")
public class CandidatureRestApi {

    private final CandidatClient candidatClient;
    private final JobClient jobClient;
    private final CandidatureService candidatureService;

    public CandidatureRestApi(CandidatClient candidatClient, JobClient jobClient, CandidatureService candidatureService) {
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
        this.candidatureService = candidatureService;
    }

    @GetMapping("/hello")
    public String sayHello() { return "Hello Im microservice 3!"; }

    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") Long id) { return candidatClient.findById(id); }

    @GetMapping("/job/{id}")
    public JobResponse getJob(@PathVariable("id") Long id) { return jobClient.findById(id); }

    @GetMapping("/applications")
    public List<CandidatureSummary> list(@RequestParam(required = false) Long candidateId,
                                         @RequestParam(required = false) Long jobId) {
        return candidatureService.getAll(candidateId, jobId);
    }

    @GetMapping("/applications/{id}")
    public CandidatureResponse getOne(@PathVariable("id") Long id) { return candidatureService.getById(id); }

    @PostMapping("/applications")
    public ResponseEntity<CandidatureResponse> create(@RequestBody CandidatureRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidatureService.add(request));
    }

    @PutMapping("/applications/{id}")
    public CandidatureSummary update(@PathVariable("id") Long id, @RequestBody CandidatureUpdateRequest request) {
        return candidatureService.update(id, request);
    }

    @DeleteMapping("/applications/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        candidatureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}