package ma.enset.eventdriven.query.entities;

import ma.enset.eventdriven.common.enums.OperationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor
public class AccountOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private OperationType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    private Instant date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Account account;

    public AccountOperation(OperationType type, BigDecimal amount, Instant date, Account account) {
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.account = account;
    }
}
