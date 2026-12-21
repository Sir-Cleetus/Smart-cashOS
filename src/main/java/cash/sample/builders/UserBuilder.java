package cash.sample.builders;

import cash.sample.builders.enums.UserType;
import cash.sample.utils.MoneyBounds;

import java.math.BigDecimal;

public class UserBuilder implements cash.sample.builders.interfaces.UserBuilder {
    private String name;
    private UserType userType;
    private long hoursWorked;
    private BigDecimal grossEarning;

    @Override
    public void setName(String username) throws IllegalArgumentException {
        if(username.isBlank()) {
            throw new IllegalArgumentException("username cannot be resolved from an empty string.");
        }

        this.name = username;
    }

    @Override
    public void setUserType(String type) /*throws IllegalArgumentException*/ {
        /* In the database we should be waiting to expect an "employee" or "worker" akin string.
         * This means we can have a fail state and user right applied if something is incorrect with the data.
         * I'll keep this example here, the default is the same as a conditional path which will warn flag.
         * But in theory we should update that.
         *                              -Stu
         */

        /*if(type.isBlank()) {
            throw new IllegalArgumentException("User type cannot be resolved from an empty string.");
        }*/

        this.userType = type.equalsIgnoreCase("Admin") ? UserType.ADMIN
                : type.isBlank() ? UserType.USER
                : UserType.USER;
    }

    @Override
    public void setHoursWorked(long totalHoursWorked) throws IllegalArgumentException, ArithmeticException {
        if(totalHoursWorked == Long.MAX_VALUE || totalHoursWorked == Long.MIN_VALUE) {
            throw new ArithmeticException("Provided worked hours cannot be greater than a max long value.");
        }

        if(totalHoursWorked < 0) {
            throw new IllegalArgumentException("Worked hours passed cannot be negative.");
        }

        this.hoursWorked = totalHoursWorked;
    }

    @Override
    public void setGrossEarning(BigDecimal totalGrossEarning) throws IllegalArgumentException, ArithmeticException {
        if(totalGrossEarning.compareTo(new BigDecimal("0")) < 0) {
            throw new IllegalArgumentException("Earning cannot be lower than zero.");
        }

        if (totalGrossEarning.compareTo(MoneyBounds.MIN_BD_THRESHOLD) < 0 || totalGrossEarning.compareTo(MoneyBounds.MAX_BD_THRESHOLD) >= 0) {
            throw new ArithmeticException("Provided earning to add is out of bounds.");
        }

        this.grossEarning = totalGrossEarning;
    }

    public User createUser() {
        return new User(this.name, this.userType, this.hoursWorked, this.grossEarning);
    }
}