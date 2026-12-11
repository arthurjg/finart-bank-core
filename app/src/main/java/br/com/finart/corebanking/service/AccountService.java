package br.com.finart.corebanking.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.finart.corebanking.controller.dto.AccountResponse;
import br.com.finart.corebanking.controller.dto.AmountRequest;
import br.com.finart.corebanking.controller.dto.BalanceResponse;
import br.com.finart.corebanking.controller.dto.CreateAccountRequest;
import br.com.finart.corebanking.controller.dto.TransactionResponse;
import br.com.finart.corebanking.controller.dto.TransferRequest;
import br.com.finart.corebanking.domain.Account;
import br.com.finart.corebanking.domain.Customer;
import br.com.finart.corebanking.domain.Transaction;
import br.com.finart.corebanking.domain.TransactionType;
import br.com.finart.corebanking.exception.BusinessException;
import br.com.finart.corebanking.exception.NotFoundException;
import br.com.finart.corebanking.repository.AccountRepository;
import br.com.finart.corebanking.repository.CustomerRepository;
import br.com.finart.corebanking.repository.TransactionRepository;

@Service
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accounts;
    private final CustomerRepository customers;
    private final TransactionRepository transactions;

    public AccountService(AccountRepository accounts, CustomerRepository customers,
                          TransactionRepository transactions) {
        this.accounts = accounts;
        this.customers = customers;
        this.transactions = transactions;
    }

    @Transactional
    public AccountResponse open(CreateAccountRequest req) {
        Customer customer = customers.findById(req.customerId())
                .orElseThrow(() -> new NotFoundException("Cliente " + req.customerId() + " não encontrado"));
        Account account = new Account(generateNumber(), req.type(), customer);
        return AccountResponse.from(accounts.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse get(Long id) {
        return AccountResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listByCustomer(Long customerId) {
        if (!customers.existsById(customerId)) throw new NotFoundException("Cliente " + customerId + " não encontrado");
        return accounts.findByCustomerIdOrderByCreatedAtAsc(customerId).stream().map(AccountResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BalanceResponse balance(Long id) {
        Account a = find(id);
        return new BalanceResponse(a.getNumber(), a.getBalance());
    }

    @Transactional
    public TransactionResponse deposit(Long id, AmountRequest req) {
        Account a = lock(id);
        a.credit(req.amount());
        return record(a, TransactionType.DEPOSIT, req.amount(), req.description(), null);
    }

    @Transactional
    public TransactionResponse withdraw(Long id, AmountRequest req) {
        Account a = lock(id);
        a.debit(req.amount());
        return record(a, TransactionType.WITHDRAWAL, req.amount(), req.description(), null);
    }

    @Transactional
    public TransactionResponse transfer(Long sourceId, TransferRequest req) {
        Account target = accounts.findByNumber(req.targetAccountNumber())
                .orElseThrow(() -> new NotFoundException("Conta destino " + req.targetAccountNumber() + " não encontrada"));
        if (target.getId().equals(sourceId)) throw new BusinessException("Origem e destino não podem ser a mesma conta");

        // Trava sempre na mesma ordem de id para evitar deadlock entre transferências cruzadas.
        Account source, dest;
        if (sourceId < target.getId()) {
            source = lock(sourceId);
            dest = lock(target.getId());
        } else {
            dest = lock(target.getId());
            source = lock(sourceId);
        }

        source.debit(req.amount());
        dest.credit(req.amount());
        record(dest, TransactionType.TRANSFER_IN, req.amount(), req.description(), source.getNumber());
        return record(source, TransactionType.TRANSFER_OUT, req.amount(), req.description(), dest.getNumber());
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> statement(Long id, LocalDate from, LocalDate to,
                                               TransactionType type, Pageable pageable) {
        find(id);
        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate start = from != null ? from : end.minusDays(30);
        if (start.isAfter(end)) throw new BusinessException("Data inicial maior que a data final");
        return transactions.findStatement(id, start.atStartOfDay(), end.plusDays(1).atStartOfDay(), type, pageable)
                .map(TransactionResponse::from);
    }

    @Transactional
    public AccountResponse block(Long id) { Account a = lock(id); a.block(); return AccountResponse.from(a); }

    @Transactional
    public AccountResponse unblock(Long id) { Account a = lock(id); a.unblock(); return AccountResponse.from(a); }

    @Transactional
    public AccountResponse close(Long id) { Account a = lock(id); a.close(); return AccountResponse.from(a); }

    // ---- helpers ----
    private TransactionResponse record(Account a, TransactionType type, BigDecimal amount,
                                       String description, String counterpart) {
        return TransactionResponse.from(transactions.save(new Transaction(a, type, amount, description, counterpart)));
    }

    private Account find(Long id) {
        return accounts.findById(id).orElseThrow(() -> new NotFoundException("Conta " + id + " não encontrada"));
    }

    private Account lock(Long id) {
        return accounts.findByIdForUpdate(id).orElseThrow(() -> new NotFoundException("Conta " + id + " não encontrada"));
    }

    private String generateNumber() {
        String number;
        do {
            number = String.format("%08d", RANDOM.nextInt(100_000_000));
        } while (accounts.existsByNumber(number));
        return number;
    }
}
