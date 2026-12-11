package edu.itc.canteen.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.RepeatedTest;

/** Lab-02 challenge: kiosk, app and a reader on one wallet. Green runs sample schedules; they prove nothing. */
class WalletVisibilityTest {
    static final int ROUNDS = 1_000;

    @RepeatedTest(200)
    void readerNeverSeesAnOutOfRangeBalance() throws InterruptedException {
        Wallet w = new Wallet(100_000);
        AtomicLong bad = new AtomicLong();
        Thread kiosk = new Thread(() -> {
            for (int i = 0; i < ROUNDS; i++) if (!w.charge(100)) bad.incrementAndGet();
        });
        Thread app = new Thread(() -> {
            for (int i = 0; i < ROUNDS; i++) w.credit(100);
        });
        Thread reader = new Thread(() -> {
            for (int i = 0; i < ROUNDS; i++) {
                long b = w.balance();
                if (b < 0 || b > Wallet.MAX_BALANCE) bad.incrementAndGet();
            }
        });
        kiosk.start(); app.start(); reader.start();
        kiosk.join(); app.join(); reader.join();
        assertThat(bad.get()).isZero();
        assertThat(w.balance()).isEqualTo(100_000);
    }
}
