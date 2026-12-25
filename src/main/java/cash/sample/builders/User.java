package cash.sample.builders;

import cash.sample.builders.enums.UserType;
import cash.sample.utils.MoneyBounds;

import java.io.*;
import java.math.BigDecimal;
import java.util.UUID;

// Is serializable still required here? -Stu
public class User implements Serializable {
    private final UUID id;
    private final String name;
    private final UserType userType;
    private long hoursWorked;
    private BigDecimal grossEarning;

    User(UUID providedId, String username, UserType type, long totalHoursWorked, BigDecimal totalGrossEarning) {
        this.id = UUID.randomUUID();
        name = username;
        userType = type;
        hoursWorked = totalHoursWorked;
        grossEarning = totalGrossEarning;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getHoursWorked() {
        return hoursWorked;
    }

    public BigDecimal getGrossEarning() {
        return grossEarning;
    }

    public UserType getUserType() { return userType; }

    public boolean isAdmin() {
        return this.userType == UserType.ADMIN;
    }

    public void recordEarning(BigDecimal earning) throws IllegalArgumentException, ArithmeticException {
        if(earning.compareTo(new BigDecimal("0")) < 0) {
            throw new IllegalArgumentException("Earning cannot be lower than zero.");
        }

        if (earning.compareTo(MoneyBounds.MIN_BD_THRESHOLD) < 0 || earning.compareTo(MoneyBounds.MAX_BD_THRESHOLD) >= 0) {
            throw new ArithmeticException("Provided earning to add is out of bounds.");
        }

        BigDecimal updatedGrossEarning = this.grossEarning.add(earning);

        if(updatedGrossEarning.compareTo(MoneyBounds.MIN_BD_THRESHOLD) < 0 || updatedGrossEarning.compareTo(MoneyBounds.MAX_BD_THRESHOLD) > 0) {
            throw new ArithmeticException("Updated value of gross earnings is out of bounds.");
        }

        this.grossEarning = updatedGrossEarning;
    }

    public void recordHoursWorked(long workedHours) throws IllegalArgumentException, ArithmeticException {
        if(workedHours == Long.MAX_VALUE || workedHours == Long.MIN_VALUE) {
            throw new ArithmeticException("Provided worked hours cannot be greater than a max long value.");
        }

        if(workedHours < 0) {
            throw new IllegalArgumentException("Worked hours passed cannot be negative.");
        }

        this.hoursWorked = Math.addExact(this.hoursWorked, workedHours);
    }
}