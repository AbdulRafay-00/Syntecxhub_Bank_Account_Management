package bank.model;

/** Supported account types. */
public enum AccountType {
    SAVINGS,
    CURRENT,
    FIXED_DEPOSIT;

    @Override
    public String toString() {
        return name().replace('_', ' ');
    }
}
