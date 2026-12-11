package edu.itc.canteen.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * Lab-01 Task 4: the wallet, correctness and robustness.
 * Lab-02 Task 5: the balance never goes negative, never above MAX (the four starter tests at the end).
 */
class WalletTest {

    @Test
    void chargeTakesTheAmountWhenTheBalanceCoversIt() {
        Wallet wallet = new Wallet(50_000);
        assertThat(wallet.charge(6_000)).isTrue();
        assertThat(wallet.balance()).isEqualTo(44_000);
    }

    @Test
    void chargeRefusesAndChangesNothingWhenTheBalanceIsShort() {
        Wallet wallet = new Wallet(5_000);
        assertThat(wallet.charge(5_500)).isFalse();
        assertThat(wallet.balance()).isEqualTo(5_000);
    }

    @Test
    void chargeOfTheExactBalanceLeavesZero() {
        Wallet wallet = new Wallet(5_500);

        assertThat(wallet.charge(5_500)).isTrue();
        assertThat(wallet.balance()).isZero();
    }

    @Test
    void invalidAmountsAreRejectedWithoutChangingTheBalance() {
        Wallet wallet = new Wallet(1_000);

        assertThatThrownBy(() -> wallet.charge(-100))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wallet.credit(0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> wallet.credit(1_000_000))
                .isInstanceOf(IllegalStateException.class);
        assertThat(wallet.balance()).isEqualTo(1_000);
    }

    @Test
    void transferMovesTheWholeBalanceToTheReplacementCard() {
        Wallet oldWallet = new Wallet(12_300);
        Wallet newWallet = new Wallet();

        oldWallet.transferTo(newWallet);

        assertThat(oldWallet.balance()).isZero();
        assertThat(newWallet.balance()).isEqualTo(12_300);
    }

    @Test
    void chargeBeyondBalanceIsRefusedAndChangesNothing() {
        Wallet w = new Wallet(5_000);
        assertThat(w.charge(6_000)).isFalse();
        assertThat(w.balance()).isEqualTo(5_000);
    }

    @Test
    void chargeOfTheWholeBalanceLeavesZero() {
        Wallet w = new Wallet(5_000);
        assertThat(w.charge(5_000)).isTrue();
        assertThat(w.balance()).isZero();
    }

    @Test
    void creditAboveMaxBalanceIsRefusedAndChangesNothing() {
        Wallet w = new Wallet(990_000);
        assertThatThrownBy(() -> w.credit(10_100)).isInstanceOf(IllegalStateException.class);
        assertThat(w.balance()).isEqualTo(990_000);
        w.credit(10_000);
        assertThat(w.balance()).isEqualTo(Wallet.MAX_BALANCE);
    }

    @Test
    void negativeAmountsAreRejected() {
        Wallet w = new Wallet(1_000);
        assertThatThrownBy(() -> w.charge(-100)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> w.credit(0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Wallet(-1)).isInstanceOf(IllegalArgumentException.class);
        assertThat(w.balance()).isEqualTo(1_000);
    }
}