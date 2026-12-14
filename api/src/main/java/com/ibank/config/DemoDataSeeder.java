package com.ibank.config;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.Beneficiary;
import com.ibank.domain.entity.Card;
import com.ibank.domain.entity.Message;
import com.ibank.domain.entity.SavingsDeposit;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.AccountType;
import com.ibank.domain.enums.CardBrand;
import com.ibank.domain.enums.CardType;
import com.ibank.domain.enums.Direction;
import com.ibank.domain.enums.MessageSender;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionStatus;
import com.ibank.domain.enums.TransactionType;
import com.ibank.repository.AccountRepository;
import com.ibank.repository.BankTransactionRepository;
import com.ibank.repository.BeneficiaryRepository;
import com.ibank.repository.CardRepository;
import com.ibank.repository.MessageRepository;
import com.ibank.repository.SavingsDepositRepository;
import com.ibank.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import com.ibank.utils.CardNumberGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Usuarios de demonstracao: john@ibank.com e mary@ibank.com (senha: Password@123). */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.seed", name = "demo", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private static final String PASSWORD = "Password@123";

    private final UserRepository users;
    private final AccountRepository accounts;
    private final CardRepository cards;
    private final BankTransactionRepository transactions;
    private final BeneficiaryRepository beneficiaries;
    private final SavingsDepositRepository savings;
    private final MessageRepository messages;
    private final PasswordEncoder encoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (users.existsByEmailIgnoreCase("john@ibank.com")) return;

        User john = users.save(
                User.builder()
                        .fullName("John Smith")
                        .email("john@ibank.com")
                        .phone("5511999990001")
                        .passwordHash(encoder.encode(PASSWORD))
                        .build());

        User mary = users.save(
                User.builder()
                        .fullName("Mary Johnson")
                        .email("mary@ibank.com")
                        .phone("5511999990002")
                        .passwordHash(encoder.encode(PASSWORD))
                        .build());

        Account johnUsd = account(john, "1000000001", AccountType.CHECKING, "USD", "8450.50");
        account(john, "1000000003", AccountType.CHECKING, "EUR", "1200.00");
        account(john, "1000000004", AccountType.SAVINGS, "USD", "2500.00");
        Account maryUsd = account(mary, "1000000002", AccountType.CHECKING, "USD", "3200.00");

        card(john, johnUsd, CardBrand.VISA, CardType.DEBIT, "0", "0");
        card(john, johnUsd, CardBrand.MASTERCARD, CardType.CREDIT, "5000.00", "1250.75");
        card(mary, maryUsd, CardBrand.VISA, CardType.DEBIT, "0", "0");

        seedHistory(johnUsd);

        savings.save(
                SavingsDeposit.builder()
                        .owner(john)
                        .sourceAccount(johnUsd)
                        .name("Holiday fund")
                        .principal(new BigDecimal("5000.00"))
                        .currency("USD")
                        .termMonths(6)
                        .annualRate(new BigDecimal("5.00"))
                        .openedAt(LocalDate.now().minusMonths(2))
                        .maturityDate(LocalDate.now().plusMonths(4))
                        .build());

        beneficiaries.save(
                Beneficiary.builder()
                        .owner(john)
                        .name("Mary Johnson")
                        .accountNumber("1000000002")
                        .bankName("iBank")
                        .phone("5511999990002")
                        .favorite(true)
                        .build());

        beneficiaries.save(
                Beneficiary.builder()
                        .owner(john)
                        .name("David Lee")
                        .accountNumber("5521009988")
                        .bankName("Bank of America")
                        .favorite(true)
                        .build());

        beneficiaries.save(
                Beneficiary.builder()
                        .owner(john)
                        .name("Sarah Connor")
                        .accountNumber("7788990011")
                        .bankName("Chase")
                        .build());

        message(john, MessageSender.BANK, "Welcome to iBank", "Welcome, John! Your accounts and cards are ready to use.");
        message(john, MessageSender.BANK, "Security tip", "iBank will never ask for your password or OTP by phone or e-mail.");
        message(john, MessageSender.USER, null, "Hi, how do I increase my card limit?");
        message(john, MessageSender.BANK, "iBank Support", "Hello John! You can request a higher limit at any branch or here in the chat. Which card is it?");
        message(mary, MessageSender.BANK, "Welcome to iBank", "Welcome, Mary! Your account is ready.");

        log.info("Demo data ready. Login: john@ibank.com / {}", PASSWORD);
    }

    private Account account(User owner, String number, AccountType type, String currency, String balance) {
        return accounts.save(
                Account.builder()
                        .owner(owner)
                        .accountNumber(number)
                        .type(type)
                        .currency(currency)
                        .balance(new BigDecimal(balance))
                        .build());
    }

    private void card(User owner, Account account, CardBrand brand, CardType type, String limit, String outstanding) {
        cards.save(
                Card.builder()
                        .owner(owner)
                        .account(account)
                        .maskedNumber(CardNumberGenerator.mask(CardNumberGenerator.generate(brand)))
                        .holderName(owner.getFullName().toUpperCase())
                        .expiry(YearMonth.now().plusYears(4).format(DateTimeFormatter.ofPattern("MM/yy")))
                        .brand(brand)
                        .type(type)
                        .creditLimit(new BigDecimal(limit))
                        .outstandingBalance(new BigDecimal(outstanding))
                        .build());
    }

    private void message(User user, MessageSender sender, String title, String body) {
        messages.save(
                Message.builder()
                        .user(user)
                        .sender(sender)
                        .title(title)
                        .body(body)
                        .read(sender == MessageSender.USER)
                        .build());
    }

    /** 6 meses de historico: salario + despesas variadas. Os saldos "apos" sao calculados de tras para frente. */
    private void seedHistory(Account account) {
        Random rnd = new Random(7);
        Instant now = Instant.now();
        List<BankTransaction> list = new ArrayList<>();

        for (int back = 5; back >= 0; back--) {
            YearMonth ym = YearMonth.now(ZoneOffset.UTC).minusMonths(back);
            add(list, account, ym, 5, TransactionType.DEPOSIT, Direction.CREDIT, TransactionCategory.SALARY,
                    "3500.00", "Salary - Acme Corp", "Acme Corp", now);
            add(list, account, ym, 8, TransactionType.BILL_PAYMENT, Direction.DEBIT, TransactionCategory.BILLS,
                    money(rnd, 90, 130), "Electricity bill", "City Power Co.", now);
            add(list, account, ym, 10, TransactionType.BILL_PAYMENT, Direction.DEBIT, TransactionCategory.BILLS,
                    "59.90", "Internet bill", "FiberNet", now);
            add(list, account, ym, 12, TransactionType.CARD_PURCHASE, Direction.DEBIT, TransactionCategory.SHOPPING,
                    money(rnd, 80, 260), "Online shopping", "Amazon", now);
            add(list, account, ym, 14, TransactionType.CARD_PURCHASE, Direction.DEBIT, TransactionCategory.FOOD,
                    money(rnd, 25, 70), "Dinner", "Olive Garden", now);
            add(list, account, ym, 16, TransactionType.CARD_PURCHASE, Direction.DEBIT, TransactionCategory.TRANSPORT,
                    money(rnd, 18, 55), "Ride", "Uber", now);
            add(list, account, ym, 18, TransactionType.CARD_PURCHASE, Direction.DEBIT, TransactionCategory.ENTERTAINMENT,
                    "15.99", "Streaming subscription", "Netflix", now);
            add(list, account, ym, 20, TransactionType.CARD_PURCHASE, Direction.DEBIT, TransactionCategory.FOOD,
                    money(rnd, 120, 240), "Groceries", "Whole Foods", now);
            add(list, account, ym, 22, TransactionType.CARD_PURCHASE, Direction.DEBIT, TransactionCategory.HEALTH,
                    money(rnd, 20, 80), "Pharmacy", "CVS", now);
            add(list, account, ym, 24, TransactionType.TRANSFER_OUT, Direction.DEBIT, TransactionCategory.TRANSFER,
                    money(rnd, 100, 300), "Rent share", "Mary Johnson", now);
        }

        // deposito a prazo aberto ha 2 meses (movimento interno, nao entra nos relatorios)
        Instant opened = Instant.now().minusSeconds(60L * 24 * 3600);
        list.add(tx(account, TransactionType.SAVINGS_DEPOSIT, Direction.DEBIT, TransactionCategory.SAVINGS,
                "5000.00", "Savings: Holiday fund", "iBank Savings", opened));

        list.sort(Comparator.comparing(BankTransaction::getCreatedAt));

        BigDecimal net = list.stream()
                .map(t -> t.getDirection() == Direction.CREDIT ? t.getAmount() : t.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal running = account.getBalance().subtract(net);
        for (BankTransaction t : list) {
            running = t.getDirection() == Direction.CREDIT
                    ? running.add(t.getAmount())
                    : running.subtract(t.getAmount());
            t.setBalanceAfter(running);
        }

        transactions.saveAll(list);
    }

    private void add(
            List<BankTransaction> list,
            Account account,
            YearMonth ym,
            int day,
            TransactionType type,
            Direction dir,
            TransactionCategory cat,
            String amount,
            String desc,
            String counterpart,
            Instant now) {
        Instant at = ym.atDay(Math.min(day, ym.lengthOfMonth())).atTime(12, 0).toInstant(ZoneOffset.UTC);
        if (at.isAfter(now)) return;
        list.add(tx(account, type, dir, cat, amount, desc, counterpart, at));
    }

    private BankTransaction tx(
            Account account,
            TransactionType type,
            Direction dir,
            TransactionCategory cat,
            String amount,
            String desc,
            String counterpart,
            Instant at) {
        return BankTransaction.builder()
                .reference("TX" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase())
                .account(account)
                .type(type)
                .direction(dir)
                .category(cat)
                .amount(new BigDecimal(amount))
                .description(desc)
                .counterpartName(counterpart)
                .status(TransactionStatus.COMPLETED)
                .createdAt(at)
                .build();
    }

    private String money(Random rnd, int min, int max) {
        return BigDecimal.valueOf(min + rnd.nextDouble() * (max - min))
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }
}
