package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import mn.edu.must.sqat.GumballMachine.State;

class ExplorerTest {
    static final String[] EVENTS = { "insertCoin", "ejectCoin", "turnCrank", "refill(2)" };
    static final int[] INITIAL_GUMBALLS = { 0, 1, 3 };
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, int event) {
        switch (event) {
            case 0 -> m.insertCoin();
            case 1 -> m.ejectCoin();
            case 2 -> m.turnCrank();
            default -> m.refill(2);
        }
    }

    static List<String> violatedInvariants(GumballMachine m) {
        List<String> v = new ArrayList<>();
        if (!(m.getGumballs() >= 0))
            v.add("I1");
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0))
            v.add("I2");
        if (m.hasCoin() != (m.getState() == State.READY))
            v.add("I3");
        return v;
    }

    /**
     * code-ийг 4-тын тооллын depth оронтой тоо гэж үзээд event-ийн дараалал
     * болгоно.
     */
    static int[] decode(int code, int depth) {
        int[] seq = new int[depth];
        for (int i = depth - 1; i >= 0; i--) {
            seq[i] = code % EVENTS.length;
            code /= EVENTS.length;
        }
        return seq;
    }

    static String describe(int initial, int[] seq, List<String> violated, GumballMachine m) {
        String events = Arrays.stream(seq).mapToObj(e -> EVENTS[e]).collect(Collectors.joining(", "));
        return "эхний бохь=" + initial + ", дараалал=[" + events + "], зөрчсөн инвариант=" + violated
                + " (төгсгөлийн төлөв: state=" + m.getState() + ", gumballs=" + m.getGumballs()
                + ", hasCoin=" + m.hasCoin() + ")";
    }

    @Test
    void allSequencesUpToDepth5_satisfyInvariants() {
        long total = 0;
        long violations = 0;
        String shortest = null;

        System.out.println("=== Bounded model checker: гүн 0.." + MAX_DEPTH
                + ", эхний бохь " + Arrays.toString(INITIAL_GUMBALLS) + " ===");
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            long depthChecked = 0;
            long depthViolations = 0;
            int sequences = 1 << (2 * depth); // 4^depth
            for (int initial : INITIAL_GUMBALLS) {
                for (int code = 0; code < sequences; code++) {
                    int[] seq = decode(code, depth);
                    GumballMachine m = new GumballMachine(initial);
                    for (int e : seq)
                        apply(m, e);
                    depthChecked++;
                    List<String> violated = violatedInvariants(m);
                    if (!violated.isEmpty()) {
                        depthViolations++;
                        if (shortest == null)
                            shortest = describe(initial, seq, violated, m);
                    }
                }
            }
            total += depthChecked;
            violations += depthViolations;
            System.out.println("Гүн " + depth + ": шалгасан " + depthChecked
                    + ", зөрчилтэй " + depthViolations);
        }
        System.out.println("Нийт шалгасан дараалал: " + total);
        System.out.println("Зөрчилтэй дараалал: " + violations);
        System.out.println(shortest == null
                ? "Зөрчил олдсонгүй (гүн " + MAX_DEPTH + " хүртэл)"
                : "Хамгийн богино сөрөг жишээ: " + shortest);

        assertEquals(4095, total, "Бүх дарааллыг шалгаагүй (3 x (4^0 + ... + 4^5) = 4095)");
        assertEquals(0, violations, "Инвариант зөрчигдлөө. Хамгийн богино сөрөг жишээ: " + shortest);
    }
}
