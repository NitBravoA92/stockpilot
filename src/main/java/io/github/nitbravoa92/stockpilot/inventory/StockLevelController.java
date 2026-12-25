package io.github.nitbravoa92.stockpilot.inventory;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stock")
class StockLevelController {

    private final StockService stock;

    StockLevelController(StockService stock) {
        this.stock = stock;
    }

    @GetMapping
    List<StockLevelResponse> listLevels() {
        return stock.listLevels();
    }
}
