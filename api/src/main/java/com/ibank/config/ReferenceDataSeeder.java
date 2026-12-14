package com.ibank.config;

import com.ibank.domain.entity.BillInvoice;
import com.ibank.domain.entity.Branch;
import com.ibank.domain.entity.ExchangeRate;
import com.ibank.domain.entity.InterestRate;
import com.ibank.domain.enums.BillType;
import com.ibank.domain.enums.BranchType;
import com.ibank.repository.BillInvoiceRepository;
import com.ibank.repository.BranchRepository;
import com.ibank.repository.ExchangeRateRepository;
import com.ibank.repository.InterestRateRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Dados de referencia: taxas de cambio, juros, agencias e faturas de demonstracao. */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.seed", name = "reference", havingValue = "true")
public class ReferenceDataSeeder implements CommandLineRunner {

    private final ExchangeRateRepository rates;
    private final InterestRateRepository interestRates;
    private final BranchRepository branches;
    private final BillInvoiceRepository invoices;

    @Override
    public void run(String... args) {
        if (rates.count() == 0) seedRates();
        if (interestRates.count() == 0) seedInterest();
        if (branches.count() == 0) seedBranches();
        if (invoices.count() == 0) seedInvoices();
        log.info("Reference data ready: {} currencies, {} branches", rates.count(), branches.count());
    }

    private void seedRates() {
        rates.saveAll(
                List.of(
                        rate("USD", "US Dollar", "🇺🇸", "1"),
                        rate("EUR", "Euro", "🇪🇺", "0.92"),
                        rate("GBP", "British Pound", "🇬🇧", "0.79"),
                        rate("BRL", "Brazilian Real", "🇧🇷", "5.40"),
                        rate("JPY", "Japanese Yen", "🇯🇵", "150.00"),
                        rate("CNY", "Chinese Yuan", "🇨🇳", "7.20"),
                        rate("KRW", "South Korean Won", "🇰🇷", "1350.00"),
                        rate("AUD", "Australian Dollar", "🇦🇺", "1.52"),
                        rate("CAD", "Canadian Dollar", "🇨🇦", "1.36"),
                        rate("CHF", "Swiss Franc", "🇨🇭", "0.88"),
                        rate("SGD", "Singapore Dollar", "🇸🇬", "1.34"),
                        rate("MXN", "Mexican Peso", "🇲🇽", "17.20"),
                        rate("VND", "Vietnamese Dong", "🇻🇳", "25400.00")));
    }

    private ExchangeRate rate(String code, String name, String flag, String usdRate) {
        return ExchangeRate.builder()
                .currencyCode(code)
                .currencyName(name)
                .flag(flag)
                .usdRate(new BigDecimal(usdRate))
                .build();
    }

    private void seedInterest() {
        interestRates.saveAll(
                List.of(
                        interest(1, "3.00", "100"),
                        interest(3, "4.00", "100"),
                        interest(6, "5.00", "500"),
                        interest(12, "6.00", "500"),
                        interest(24, "6.50", "1000")));
    }

    private InterestRate interest(int months, String rate, String min) {
        return InterestRate.builder()
                .termMonths(months)
                .annualRate(new BigDecimal(rate))
                .minAmount(new BigDecimal(min))
                .build();
    }

    private void seedBranches() {
        branches.saveAll(
                List.of(
                        branch(
                                "iBank Paulista",
                                BranchType.BRANCH,
                                "Av. Paulista, 1578",
                                "Sao Paulo",
                                -23.5614,
                                -46.6559,
                                "+55 11 3000-1000",
                                "Mon-Fri 10:00-16:00"),
                        branch(
                                "iBank Faria Lima",
                                BranchType.BRANCH,
                                "Av. Brig. Faria Lima, 3477",
                                "Sao Paulo",
                                -23.5869,
                                -46.6821,
                                "+55 11 3000-2000",
                                "Mon-Fri 10:00-16:00"),
                        branch(
                                "ATM Shopping Ibirapuera",
                                BranchType.ATM,
                                "Av. Ibirapuera, 3103",
                                "Sao Paulo",
                                -23.6106,
                                -46.6672,
                                null,
                                "24h"),
                        branch(
                                "iBank Centro Curitiba",
                                BranchType.BRANCH,
                                "Rua XV de Novembro, 700",
                                "Curitiba",
                                -25.4301,
                                -49.2710,
                                "+55 41 3000-3000",
                                "Mon-Fri 10:00-16:00"),
                        branch(
                                "ATM Rodoferroviaria",
                                BranchType.ATM,
                                "Av. Presidente Affonso Camargo, 330",
                                "Curitiba",
                                -25.4343,
                                -49.2604,
                                null,
                                "24h"),
                        branch(
                                "iBank Copacabana",
                                BranchType.BRANCH,
                                "Av. Nossa Sra. de Copacabana, 600",
                                "Rio de Janeiro",
                                -22.9711,
                                -43.1822,
                                "+55 21 3000-4000",
                                "Mon-Fri 10:00-16:00"),
                        branch(
                                "ATM Aeroporto Galeao",
                                BranchType.ATM,
                                "Av. Vinte de Janeiro, s/n",
                                "Rio de Janeiro",
                                -22.8100,
                                -43.2505,
                                null,
                                "24h"),
                        branch(
                                "iBank Savassi",
                                BranchType.BRANCH,
                                "Praca Diogo de Vasconcelos, 100",
                                "Belo Horizonte",
                                -19.9395,
                                -43.9338,
                                "+55 31 3000-5000",
                                "Mon-Fri 10:00-16:00")));
    }

    private Branch branch(
            String name,
            BranchType type,
            String address,
            String city,
            double lat,
            double lng,
            String phone,
            String hours) {
        return Branch.builder()
                .name(name)
                .type(type)
                .address(address)
                .city(city)
                .latitude(lat)
                .longitude(lng)
                .phone(phone)
                .openingHours(hours)
                .build();
    }

    private void seedInvoices() {
        String period = YearMonth.now().toString();
        LocalDate today = LocalDate.now();
        invoices.saveAll(
                List.of(
                        invoice(
                                BillType.ELECTRIC,
                                "PE04000123",
                                "John Smith",
                                "25 Main Street, Apt 4B",
                                "City Power Co.",
                                period,
                                "124.80",
                                "0.00",
                                today.plusDays(7)),
                        invoice(
                                BillType.ELECTRIC,
                                "PE04000456",
                                "Mary Johnson",
                                "88 Oak Avenue",
                                "City Power Co.",
                                period,
                                "210.35",
                                "0.00",
                                today.plusDays(5)),
                        invoice(
                                BillType.WATER,
                                "WT88001",
                                "John Smith",
                                "25 Main Street, Apt 4B",
                                "AquaServ Water",
                                period,
                                "46.20",
                                "0.00",
                                today.plusDays(10)),
                        invoice(
                                BillType.INTERNET,
                                "NET550021",
                                "John Smith",
                                "25 Main Street, Apt 4B",
                                "FiberNet",
                                period,
                                "59.90",
                                "1.00",
                                today.plusDays(3)),
                        invoice(
                                BillType.GAS,
                                "GS77120",
                                "John Smith",
                                "25 Main Street, Apt 4B",
                                "MetroGas",
                                period,
                                "38.75",
                                "0.00",
                                today.plusDays(12)),
                        invoice(
                                BillType.TV,
                                "TV33009",
                                "John Smith",
                                "25 Main Street, Apt 4B",
                                "CableMax TV",
                                period,
                                "79.00",
                                "0.00",
                                today.plusDays(9))));
    }

    private BillInvoice invoice(
            BillType type,
            String code,
            String customer,
            String address,
            String provider,
            String period,
            String amount,
            String fee,
            LocalDate due) {
        return BillInvoice.builder()
                .type(type)
                .customerCode(code)
                .customerName(customer)
                .address(address)
                .provider(provider)
                .period(period)
                .amount(new BigDecimal(amount))
                .fee(new BigDecimal(fee))
                .currency("USD")
                .dueDate(due)
                .build();
    }
}