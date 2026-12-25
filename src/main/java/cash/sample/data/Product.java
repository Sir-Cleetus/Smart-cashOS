package cash.sample.data;

import java.math.BigDecimal;
import java.util.UUID;

public class Product {
    private final UUID id;
    private final String name;
    private final BigDecimal price;
    private final int salesAmount;

    public Product(UUID providedId, String providedName, BigDecimal providedPrice,
                   int providedSalesAmount) {
        this.id = providedId;
        this.name = providedName;
        this.price = providedPrice;
        this.salesAmount = providedSalesAmount;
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
}
