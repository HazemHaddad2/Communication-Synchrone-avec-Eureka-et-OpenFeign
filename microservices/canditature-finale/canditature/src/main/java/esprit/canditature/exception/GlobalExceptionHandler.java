package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<Map<String, Object>> notFound(FeignException.NotFound e) {
        return body(HttpStatus.NOT_FOUND, "Candidat ou job introuvable : " + e.getMessage());
    }

    @ExceptionHandler(DecodeException.class)
    public ResponseEntity<Map<String, Object>> unreadable(DecodeException e) {
        return body(HttpStatus.BAD_GATEWAY, "Réponse illisible du microservice distant : " + e.getMessage());
    }

    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<Map<String, Object>> unreachable(RetryableException e) {
        return body(HttpStatus.SERVICE_UNAVAILABLE, "Microservice CANDIDAT ou JOB injoignable : " + e.getMessage());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<Map<String, Object>> unavailable(FeignException e) {
        return body(HttpStatus.SERVICE_UNAVAILABLE, "Microservice CANDIDAT ou JOB indisponible : " + e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> badBody(HttpMessageNotReadableException e) {
        return body(HttpStatus.BAD_REQUEST, "Corps de requête invalide (JSON ou date au format yyyy-MM-dd)");
    }

    private ResponseEntity<Map<String, Object>> body(HttpStatus status, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("timestamp", Instant.now().toString());
        m.put("status", status.value());
        m.put("error", status.getReasonPhrase());
        m.put("message", message);
        return ResponseEntity.status(status).body(m);
    }
}