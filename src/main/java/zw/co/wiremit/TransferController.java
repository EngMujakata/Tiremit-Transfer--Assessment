package zw.co.wiremit;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// REST endpoints: these URLs are what Postman and the demo page call.
@RestController
public class TransferController {
    private final TransferService service;

    public TransferController(TransferService service) { this.service = service; }

    @GetMapping("/health")
    public HealthResponse health() { return new HealthResponse("ok"); }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse create(@Valid @RequestBody TransferRequest request) {
        return service.create(request);
    }

    @GetMapping("/transfers/{id}")
    public TransferResponse get(@PathVariable Long id) { return service.get(id); }

    @PatchMapping("/transfers/{id}/cancel")
    public TransferResponse cancel(@PathVariable Long id) { return service.cancel(id); }

    @GetMapping("/customers/{id}/transfers")
    public List<TransferResponse> list(
            @PathVariable Long id,
            @RequestParam(required = false) TransferStatus status) {
        return service.listForCustomer(id, status);
    }

    public record HealthResponse(String status) { }
}
