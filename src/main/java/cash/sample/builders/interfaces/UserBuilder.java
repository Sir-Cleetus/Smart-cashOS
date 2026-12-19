package cash.sample.builders.interfaces;

import cash.sample.builders.enums.UserType;

import java.math.BigDecimal;

public interface UserBuilder {
    void setName(String username);
    void setHoursWorked(long hoursWorked);
    void setGrossEarning(BigDecimal grossEarning);
    void setUserType(String type);
}
