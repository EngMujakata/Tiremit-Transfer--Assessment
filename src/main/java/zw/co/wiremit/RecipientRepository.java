package zw.co.wiremit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    // This checks both the recipient ID and its owner, preventing cross-customer use.
    Optional<Recipient> findByIdAndCustomerId(Long id, Long customerId);
}
