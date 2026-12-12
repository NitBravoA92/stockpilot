package io.github.nitbravoa92.stockpilot.inventory;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.error.InsufficientStockException;
import io.github.nitbravoa92.stockpilot.tenant.Tenant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StockItemTest {

    @Test
    void decreaseStockLeavesQuantityUnchangedWhenRequestExceedsOnHand() {
        Tenant tenant = new Tenant("NORTH", "North");
        Product coffee = new Product(tenant, "COF", "Coffee", 100, true);
        StockItem stock = new StockItem(tenant, coffee, 4);
        stock.receiveStock(1);

        assertThatThrownBy(() -> stock.decreaseStock(6)).isInstanceOf(InsufficientStockException.class);
        assertThat(stock.getQuantityOnHand()).isEqualTo(5);
        assertThat(stock.hasEnoughStock(5)).isTrue();
    }
}
