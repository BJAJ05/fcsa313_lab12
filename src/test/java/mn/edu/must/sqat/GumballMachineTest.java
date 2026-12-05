package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import mn.edu.must.sqat.GumballMachine.State;

class GumballMachineTest {
    private static void assertMachine(GumballMachine m, State state, int gumballs,
            int dispensed, boolean hasCoin) {
        assertAll(
                () -> assertEquals(state, m.getState(), "төлөв"),
                () -> assertEquals(gumballs, m.getGumballs(), "үлдэгдэл (gumballs)"),
                () -> assertEquals(dispensed, m.getDispensed(), "гаргасан (dispensed)"),
                () -> assertEquals(hasCoin, m.hasCoin(), "hasCoin"));
    }

    private static GumballMachine ready(int gumballs) {
        GumballMachine m = new GumballMachine(gumballs);
        m.insertCoin();
        return m;
    }

    // Эхлэлийн шилжилтүүд

    @Test
    void init_positive_goesToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertMachine(m, State.IDLE, 3, 0, false);
    }

    @Test
    void init_zero_goesToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertMachine(m, State.SOLD_OUT, 0, 0, false);
    }

    // IDLE

    @Test
    void idle_insertCoin_goesToReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertMachine(m, State.READY, 3, 0, true);
    }

    @Test
    void idle_ejectCoin_isIgnored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertMachine(m, State.IDLE, 3, 0, false);
    }

    @Test
    void idle_turnCrank_isIgnored() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertMachine(m, State.IDLE, 3, 0, false);
    }

    @Test
    void idle_refill_staysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertMachine(m, State.IDLE, 5, 0, false);
    }

    // READY

    @Test
    void ready_insertCoin_isRejected() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertMachine(m, State.READY, 3, 0, true);
    }

    @Test
    void ready_ejectCoin_goesToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertMachine(m, State.IDLE, 3, 0, false);
    }

    @Test
    void ready_turnCrank_manyLeft_goesToIdle() {
        GumballMachine m = ready(3); // [gumballs > 1]
        assertTrue(m.turnCrank());
        assertMachine(m, State.IDLE, 2, 1, false);
    }

    @Test
    void ready_turnCrank_lastOne_goesToSoldOut() {
        GumballMachine m = ready(1); // [gumballs == 1]
        assertTrue(m.turnCrank());
        assertMachine(m, State.SOLD_OUT, 0, 1, false);
    }

    @Test
    void ready_refill_staysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertMachine(m, State.READY, 5, 0, true);
    }

    // SOLD_OUT

    @Test
    void soldOut_insertCoin_isRejected() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertMachine(m, State.SOLD_OUT, 0, 0, false);
    }

    @Test
    void soldOut_ejectCoin_isIgnored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertMachine(m, State.SOLD_OUT, 0, 0, false);
    }

    @Test
    void soldOut_turnCrank_isIgnored() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertMachine(m, State.SOLD_OUT, 0, 0, false);
    }

    @Test
    void soldOut_refill_goesToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertMachine(m, State.IDLE, 2, 0, false);
    }

    // refill(n <= 0): аль ч төлөвт false, өөрчлөлтгүй

    @Test
    void refill_nonPositive_isIgnored() {
        GumballMachine idle = new GumballMachine(3);
        assertFalse(idle.refill(0));
        assertFalse(idle.refill(-1));
        assertMachine(idle, State.IDLE, 3, 0, false);

        GumballMachine readyM = ready(3);
        assertFalse(readyM.refill(0));
        assertFalse(readyM.refill(-1));
        assertMachine(readyM, State.READY, 3, 0, true);

        GumballMachine soldOut = new GumballMachine(0);
        assertFalse(soldOut.refill(0));
        assertFalse(soldOut.refill(-1));
        assertMachine(soldOut, State.SOLD_OUT, 0, 0, false);
    }

    // Регресс
    // эхний бохь=1, [insertCoin, turnCrank] -> I3 зөрчигдсөн

    @Test
    void regression_counterexample_n1_insertCoin_turnCrank() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        m.turnCrank();
        assertAll(
                () -> assertTrue(m.getGumballs() >= 0, "I1: gumballs >= 0"),
                () -> assertEquals(m.getState() == State.SOLD_OUT, m.getGumballs() == 0,
                        "I2: state == SOLD_OUT <=> gumballs == 0"),
                () -> assertEquals(m.getState() == State.READY, m.hasCoin(),
                        "I3: hasCoin == true <=> state == READY"));
    }
}
