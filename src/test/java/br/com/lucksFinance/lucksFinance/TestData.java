package br.com.lucksFinance.lucksFinance;

import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class TestData {

    private TestData() {
    }

    public static UserEntity user(Integer id) {
        UserEntity user = new UserEntity();
        ReflectionTestUtils.setField(user, "id", id);
        user.setUserName("Lucas Marques");
        user.setUserEmail("lucas@gmail.com");
        user.setUserPassword("$2a$10$hashDaSenhaAtual");
        return user;
    }

    public static InvoiceEntity invoice(String name, String value, LocalDate dueDate, boolean paid) {
        InvoiceEntity invoice = new InvoiceEntity();
        invoice.setName(name);
        invoice.setValue(new BigDecimal(value));
        invoice.setDueDate(dueDate);
        invoice.setNumberInstallments(0);
        invoice.setFixedInvoice(false);
        invoice.setIsPaid(paid);
        return invoice;
    }

    public static BalanceEntity balance(String value, LocalDate dayOfPayment) {
        BalanceEntity balance = new BalanceEntity();
        balance.setValue(new BigDecimal(value));
        balance.setDayOfPayment(dayOfPayment);
        return balance;
    }

    public static BalanceEntity balance(Integer id, String value, LocalDate dayOfPayment) {
        BalanceEntity balance = balance(value, dayOfPayment);
        ReflectionTestUtils.setField(balance, "id", id);
        return balance;
    }

    public static PeriodEntity period(Integer id, int year, int month, int startDay, int endDay) {
        PeriodEntity period = new PeriodEntity();
        ReflectionTestUtils.setField(period, "id", id);
        period.setReferenceYear(year);
        period.setReferenceMonth(month);
        period.setStartDay(startDay);
        period.setEndDay(endDay);
        return period;
    }
}
