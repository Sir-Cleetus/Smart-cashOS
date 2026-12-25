package cash.sample.data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Product {
    private final UUID id;
    private final String name;
    private final BigDecimal price;
    private final int salesAmount;
    private final LocalDateTime creationDate;
    private final LocalDateTime modificationDate;

    public Product(UUID providedId, String providedName, BigDecimal providedPrice,
                   int providedSalesAmount, LocalDateTime providedDate,
                   LocalDateTime providedModificationDate) {
        this.id = providedId;
        this.name = providedName;
        this.price = providedPrice;
        this.salesAmount = providedSalesAmount;
        this.creationDate = providedDate;
        this.modificationDate = providedModificationDate;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getSalesAmount() {
        return salesAmount;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public LocalDateTime getModificationDate() {
        return modificationDate;
    }
}
