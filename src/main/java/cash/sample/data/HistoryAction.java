package cash.sample.data;

import cash.sample.builders.User;
import cash.sample.data.enums.HistoryActionTypes;
import java.time.LocalDateTime;
import java.util.UUID;

public class HistoryAction {
    private final UUID id;
    private final String message;
    private final HistoryActionTypes type;
    private final User user;

    public HistoryAction(HistoryActionTypes providedType, Product providedProduct, User providedUser) {
        this.id = UUID.randomUUID();
        this.type = providedType;
        this.user = providedUser;

        this.message = switch(providedType) {
            case HistoryActionTypes.Created -> "Product: " + providedProduct.getName() + "was created by "
                    + providedUser.getName() + "at " + providedProduct.getCreationDate();
            case HistoryActionTypes.Edited -> "Product: " + providedProduct.getName() + "was created by "
                    + providedUser.getName() + "at " + providedProduct.getModificationDate();
            case HistoryActionTypes.Deleted -> "Product: " + providedProduct.getName() + "was created by "
                    + providedUser.getName() + "at " + LocalDateTime.now();
            default -> "Logged a message without an acceptable type.";
        };
    }

    public UUID getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public HistoryActionTypes getType() {
        return type;
    }

    public User getUser() {
        return user;
    }
}
