package io.github.gwsheridan.afterlaw.foundation;

public final class EnergyStorage {
    public static final int CAPACITY = 256;
    public static final int TRANSFER_LIMIT = 8;

    private int charge;
    private long receivedTick = Long.MIN_VALUE;
    private int received;

    public int charge() {
        return charge;
    }

    public void restore(int savedCharge) {
        charge = Math.clamp(savedCharge, 0, CAPACITY);
        receivedTick = Long.MIN_VALUE;
        received = 0;
    }

    public void generate(int amount) {
        charge += Math.clamp(amount, 0, CAPACITY - charge);
    }

    public int transferTo(EnergyStorage receiver, long tick) {
        if (receiver == this) {
            return 0;
        }
        // A link may forward previously stored charge, but fresh receipts advance only one hop per pulse.
        int available = charge - (receivedTick == tick ? received : 0);
        int amount = Math.min(TRANSFER_LIMIT, Math.min(available, CAPACITY - receiver.charge));
        if (amount > 0) {
            charge -= amount;
            receiver.charge += amount;
            receiver.received = (receiver.receivedTick == tick ? receiver.received : 0) + amount;
            receiver.receivedTick = tick;
        }
        return amount;
    }

    public int comparatorSignal() {
        return charge == 0 ? 0 : 1 + 14 * charge / CAPACITY;
    }
}
