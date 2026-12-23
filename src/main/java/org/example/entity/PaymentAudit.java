package org.example.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "payment_audit_info")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class PaymentAudit
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal amount;

    private Long orderId;

    private Boolean success;

    // This is useful only if you specifically want to create an object without passing the id.
    public PaymentAudit(BigDecimal amount, Long orderId, Boolean success)
    {
        this.amount = amount;
        this.orderId = orderId;
        this.success = success;
    }
}