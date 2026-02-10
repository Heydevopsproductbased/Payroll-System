package payroll;

public record Money(double amount, String currency) {
    public Money {
        if (amount < 0) throw new IllegalArgumentException("Amount cannot be negative");
    }

    public Money defensiveCopy() {
        return new Money(amount, currency); // defensive copying
    }
}
