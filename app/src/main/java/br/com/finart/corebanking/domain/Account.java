package br.com.finart.corebanking.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.finart.corebanking.exception.BusinessException;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String number;

    @Column(nullable = false, length = 4)
    private String agency = "0001";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Version
    private Long version;

    protected Account() {}

    public Account(String number, AccountType type, Customer customer) {
        this.number = number;
        this.type = type;
        this.customer = customer;
    }

    public void credit(BigDecimal amount) {
        ensureActive();
        balance = balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        ensureActive();
        if (balance.compareTo(amount) < 0) {
            throw new BusinessException("Saldo insuficiente na conta " + number);
        }
        balance = balance.subtract(amount);
    }

    public void ensureActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new BusinessException("Conta " + number + " não está ativa (status: " + status + ")");
        }
    }

    public void block() {
        if (status == AccountStatus.CLOSED) throw new BusinessException("Conta encerrada não pode ser bloqueada");
        status = AccountStatus.BLOCKED;
    }

    public void unblock() {
        if (status == AccountStatus.CLOSED) throw new BusinessException("Conta encerrada não pode ser reativada");
        status = AccountStatus.ACTIVE;
    }

    public void close() {
        if (balance.signum() != 0) throw new BusinessException("Só é possível encerrar contas com saldo zerado");
        status = AccountStatus.CLOSED;
    }

    public Long getId() { return id; }
    public String getNumber() { return number; }
    public String getAgency() { return agency; }
    public AccountType getType() { return type; }
    public AccountStatus getStatus() { return status; }
    public BigDecimal getBalance() { return balance; }
    public Customer getCustomer() { return customer; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
