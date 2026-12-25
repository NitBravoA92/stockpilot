package io.github.nitbravoa92.stockpilot.sale;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/sales")
class SaleController {

    private final SaleService sales;

    SaleController(SaleService sales) {
        this.sales = sales;
    }

    @GetMapping
    List<SaleResponse> listSales() {
        return sales.listSales();
    }

    @PostMapping
    ResponseEntity<SaleResponse> openSale() {
        SaleResponse created = sales.openSale();
        return ResponseEntity.created(URI.create("/api/v1/sales/" + created.id())).body(created);
    }

    @PostMapping("/{saleId}/lines")
    SaleResponse addLine(@PathVariable long saleId, @Valid @RequestBody AddLineRequest request) {
        return sales.addLine(saleId, request.productId(), request.quantity());
    }

    @PostMapping("/{saleId}/completion")
    SaleResponse completeSale(@PathVariable long saleId, @Valid @RequestBody CompleteSaleRequest request) {
        return sales.completeSale(saleId, request.paymentMethod());
    }

    @PostMapping("/{saleId}/cancellation")
    SaleResponse cancelDraft(@PathVariable long saleId) {
        return sales.cancelDraft(saleId);
    }
}
