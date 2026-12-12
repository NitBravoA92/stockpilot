package io.github.nitbravoa92.stockpilot.inventory;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products/{productId}/receipts")
class StockController {

    private final StockService stock;

    StockController(StockService stock) {
        this.stock = stock;
    }

    @PostMapping
    StockReceiptResponse receiveStock(@PathVariable long productId, @Valid @RequestBody ReceiveStockRequest request) {
        return stock.receiveStock(productId, request.quantityReceived());
    }
}
