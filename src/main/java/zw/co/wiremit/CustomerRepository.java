package zw.co.wiremit;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data creates the common SQL operations for Customer.
public interface CustomerRepository extends JpaRepository<Customer, Long> { }
