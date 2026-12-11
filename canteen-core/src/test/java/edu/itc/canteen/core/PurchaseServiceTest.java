package edu.itc.canteen.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Lab-02 Task 5: a purchase never charges more than the wallet holds. */
class PurchaseServiceTest {

    static Instant pp(String isoLocal) {
        return LocalDateTime.parse(isoLocal).atZone(SubsidyPolicy.ZONE).toInstant();
    }

    static Card scholarshipStudent() {
        Card c = Card.issue("CP-20270001-9", CardType.STUDENT, true,
            LocalDate.of(2027, 12, 31));
        c.activate("1234");
        return c;
    }

    final DailyLedger ledger = new DailyLedger();
    final PurchaseService service = new PurchaseService(
        new SubsidyPolicy(new AcademicCalendar.Default()), ledger);

    @Test
    void insufficientBalanceIsRejectedAndNothingIsCharged() {
        Card card = scholarshipStudent();
        Wallet w = new Wallet(5_000);
        List<Item> basket = List.of(Menu.KUY_TEAV, Menu.ICED_COFFEE);
        // total 10,000, subsidy 4,000, charged 6,000 > balance 5,000
        assertThatThrownBy(() -> service.purchase(card, w, "S1", basket, pp("2027-03-15T12:30:00")))
            .isInstanceOf(PurchaseRejectedException.class)
            .hasMessage("INSUFFICIENT_BALANCE: balance 5000 < 6000");
        assertThat(w.balance()).isEqualTo(5_000);
        assertThat(ledger.size()).isZero();
    }

    @Test
    void basketWithoutMealGetsNoSubsidy() {
        Card card = scholarshipStudent();
        Wallet w = new Wallet(50_000);
        Receipt r = service.purchase(card, w, "S2", List.of(Menu.ICED_COFFEE, Menu.NUM_ANSOM),
            pp("2027-03-15T12:30:00"));
        assertThat(r.subsidy()).isZero();
        assertThat(r.charged()).isEqualTo(5_000);
        assertThat(w.balance()).isEqualTo(45_000);
    }

    @Test
    void emptyOrMissingBasketIsRejected() {
        Card card = scholarshipStudent();
        Wallet w = new Wallet(50_000);
        Instant at = pp("2027-03-15T12:30:00");
        assertThatThrownBy(() -> service.purchase(card, w, "S1", List.of(), at))
            .isInstanceOf(PurchaseRejectedException.class)
            .hasMessageStartingWith("EMPTY_BASKET");
        assertThatThrownBy(() -> service.purchase(card, w, "S1", null, at))
            .isInstanceOf(PurchaseRejectedException.class)
            .hasMessageStartingWith("EMPTY_BASKET");
        assertThat(w.balance()).isEqualTo(50_000);
    }

    @Test
    void dailyLimitIsCheckedBeforeTheWallet() {
        Card card = scholarshipStudent();
        Wallet w = new Wallet(50_000);
        service.purchase(card, w, "S1", List.of(Menu.KUY_TEAV, Menu.ICED_COFFEE), pp("2027-03-15T12:30:00"));
        service.purchase(card, w, "S1", List.of(Menu.MI_CHAR), pp("2027-03-15T13:00:00"));
        assertThatThrownBy(() -> service.purchase(card, w, "S2",
                List.of(Menu.KUY_TEAV, Menu.KUY_TEAV, Menu.MI_CHAR), pp("2027-03-15T18:00:00")))
            .isInstanceOf(PurchaseRejectedException.class)
            .hasMessage("DAILY_LIMIT: spent 11500 + 19500 > 30000");
        assertThat(w.balance()).isEqualTo(38_500);
    }
}
