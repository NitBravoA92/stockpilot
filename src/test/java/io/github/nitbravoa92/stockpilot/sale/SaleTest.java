package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.error.InsufficientStockException;
import io.github.nitbravoa92.stockpilot.error.ProductInactiveException;
import io.github.nitbravoa92.stockpilot.error.SaleNotDraftException;
import io.github.nitbravoa92.stockpilot.tenant.Tenant;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SaleTest {

    @Test
    void sumsCopiedLinePrices() {
        Tenant tenant = new Tenant("NORTH", "North");
        Product coffee = new Product(tenant, "COF", "Coffee", 250, true);
        Product tea = new Product(tenant, "TEA", "Tea", 125, true);
        Sale sale = Sale.open(tenant);
        sale.addLine(coffee, 2);
        sale.addLine(tea, 4);

        assertThat(sale.getTotalMinor()).isEqualTo(1_000);
        assertThat(sale.getLines()).extracting(SaleLine::getUnitPriceMinor).containsExactly(250L, 125L);
    }

    @Test
    void leavesQuantityUnchangedWhenStockIsShort() {
        Tenant tenant = new Tenant("NORTH", "North");
        Product coffee = new Product(tenant, "COF", "Coffee", 100, true);
        Sale sale = Sale.open(tenant);
        sale.addLine(coffee, 2);
        sale.addLine(coffee, 2);
        int[] quantityOnHand = {3};
        int[] decreases = {0};
        StockAdjuster stock = new StockAdjuster() {
            @Override
            public boolean hasEnoughStock(Product product, int requestedQuantity) {
                return quantityOnHand[0] >= requestedQuantity;
            }

            @Override
            public void decreaseStock(Product product, int quantity) {
                decreases[0]++;
                quantityOnHand[0] -= quantity;
            }
        };

        assertThatThrownBy(() -> sale.completeSale(PaymentMethod.CASH, stock))
                .isInstanceOf(InsufficientStockException.class);
        assertThat(quantityOnHand[0]).isEqualTo(3);
        assertThat(decreases[0]).isZero();
        assertThat(sale.isDraft()).isTrue();
    }

    @Test
    void rejectsASecondCompletion() {
        Tenant tenant = new Tenant("NORTH", "North");
        Product coffee = new Product(tenant, "COF", "Coffee", 100, true);
        Sale sale = Sale.open(tenant);
        sale.addLine(coffee, 1);
        int[] quantityOnHand = {5};
        StockAdjuster stock = new StockAdjuster() {
            @Override
            public boolean hasEnoughStock(Product product, int requestedQuantity) {
                return quantityOnHand[0] >= requestedQuantity;
            }

            @Override
            public void decreaseStock(Product product, int quantity) {
                quantityOnHand[0] -= quantity;
            }
        };

        sale.completeSale(PaymentMethod.CARD, stock);
        assertThatThrownBy(() -> sale.completeSale(PaymentMethod.CASH, stock))
                .isInstanceOf(SaleNotDraftException.class);
        assertThat(quantityOnHand[0]).isEqualTo(4);
        assertThat(sale.getPaymentMethod()).isEqualTo(PaymentMethod.CARD);
        assertThat(sale.isDraft()).isFalse();
    }

    @Test
    void rejectsAnInactiveProduct() {
        Tenant tenant = new Tenant("NORTH", "North");
        Product coffee = new Product(tenant, "COF", "Coffee", 100, false);
        Sale sale = Sale.open(tenant);

        assertThatThrownBy(() -> sale.addLine(coffee, 1)).isInstanceOf(ProductInactiveException.class);
        assertThat(sale.getLines()).isEmpty();
        assertThat(sale.getTotalMinor()).isZero();
    }
}
