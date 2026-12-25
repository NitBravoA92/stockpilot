package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.shared.CodedLabel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payment-methods")
class PaymentMethodController {

    @GetMapping
    List<CodedLabel> list() {
        return CodedLabel.all(PaymentMethod.values());
    }
}
