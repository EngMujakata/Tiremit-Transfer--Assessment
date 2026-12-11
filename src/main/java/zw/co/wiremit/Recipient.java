package zw.co.wiremit;

import jakarta.persistence.*;

// A recipient belongs to the customer who saved that recipient.
@Entity
@Table(name = "recipients")
public class Recipient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 30)
    private String phone;

    protected Recipient() { }

    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
}
