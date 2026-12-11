package edu.itc.canteen.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Lab-02 Task 5: the third wrong PIN in a row blocks the card. */
class CardTest {
    static final LocalDate TODAY = LocalDate.of(2027, 3, 15);

    static Card activeCard() {
        Card c = Card.issue("CP-20270001-9", CardType.STUDENT, true,
            LocalDate.of(2027, 12, 31));
        c.activate("1234");
        return c;
    }

    @Test
    void thirdWrongPinInARowBlocksTheCard() {
        Card c = activeCard();
        assertThat(c.verifyPin("0000", TODAY)).isFalse();
        assertThat(c.verifyPin("1111", TODAY)).isFalse();
        assertThat(c.state()).isEqualTo(CardState.ACTIVE);
        assertThat(c.verifyPin("2222", TODAY)).isFalse();
        assertThat(c.state()).isEqualTo(CardState.BLOCKED);
        assertThat(c.failedAttempts()).isEqualTo(Card.MAX_PIN_ATTEMPTS);
    }

    @Test
    void correctPinResetsTheCounter() {
        Card c = activeCard();
        c.verifyPin("0000", TODAY);
        c.verifyPin("1111", TODAY);
        assertThat(c.verifyPin("1234", TODAY)).isTrue();
        assertThat(c.failedAttempts()).isZero();
        c.verifyPin("0000", TODAY);
        c.verifyPin("1111", TODAY);
        assertThat(c.state()).isEqualTo(CardState.ACTIVE);
        assertThat(c.failedAttempts()).isEqualTo(2);
    }

    @Test
    void blockedCardRejectsEvenTheCorrectPin() {
        Card c = activeCard();
        for (int i = 0; i < Card.MAX_PIN_ATTEMPTS; i++) c.verifyPin("0000", TODAY);
        assertThat(c.state()).isEqualTo(CardState.BLOCKED);
        assertThatThrownBy(() -> c.verifyPin("1234", TODAY)).isInstanceOf(IllegalStateException.class);
        c.unblock("5678");
        assertThat(c.state()).isEqualTo(CardState.ACTIVE);
        assertThat(c.verifyPin("5678", TODAY)).isTrue();
    }

    @Test
    void expiredCardIsRejectedWithoutCountingAnAttempt() {
        Card c = activeCard();
        assertThat(c.verifyPin("1234", LocalDate.of(2027, 12, 31))).isTrue();
        assertThat(c.verifyPin("1234", LocalDate.of(2028, 1, 1))).isFalse();
        assertThat(c.state()).isEqualTo(CardState.EXPIRED);
        assertThat(c.failedAttempts()).isZero();
    }
}
