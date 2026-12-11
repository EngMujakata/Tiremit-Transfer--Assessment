package zw.co.wiremit;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;

// The service contains the business rules; the controller stays focused on HTTP.
@Service
public class TransferService {
    private final CustomerRepository customers;
    private final RecipientRepository recipients;
    private final TransferRepository transfers;
    private final FeeCalculator feeCalculator;

    public TransferService(CustomerRepository customers, RecipientRepository recipients,
                           TransferRepository transfers, FeeCalculator feeCalculator) {
        this.customers = customers;
        this.recipients = recipients;
        this.transfers = transfers;
        this.feeCalculator = feeCalculator;
    }

    @Transactional
    public TransferResponse create(TransferRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer does not exist"));

        // The recipient must belong to the customer sending the transfer.
        Recipient recipient = recipients.findByIdAndCustomerId(request.recipientId(), request.customerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Recipient does not belong to this customer"));

        BigDecimal fee = feeCalculator.calculate(request.amount());
        BigDecimal total = request.amount().add(fee);

        // New transfers start as PENDING.
        Transfer saved = transfers.save(new Transfer(customer, recipient, request.amount(), fee, total));
        return TransferResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public TransferResponse get(Long id) {
        return TransferResponse.from(transfers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found")));
    }

    @Transactional
    public TransferResponse cancel(Long id) {
        Transfer transfer = transfers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found"));

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only PENDING transfers can be cancelled");
        }

        transfer.cancel();
        return TransferResponse.from(transfer);
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> listForCustomer(Long customerId, TransferStatus status) {
        if (!customers.existsById(customerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found");
        }

        List<Transfer> found = status == null
                ? transfers.findByCustomerIdOrderByCreatedAtDesc(customerId)
                : transfers.findByCustomerIdAndStatusOrderByCreatedAtDesc(customerId, status);

        return found.stream().map(TransferResponse::from).toList();
    }
}
