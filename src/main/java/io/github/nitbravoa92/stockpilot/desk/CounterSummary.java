package io.github.nitbravoa92.stockpilot.desk;

import io.github.nitbravoa92.stockpilot.shared.CountBucket;

import java.util.List;

public record CounterSummary(
        List<CountBucket> salesByStatus,
        long completedTotalMinor,
        List<CountBucket> stockOnHand,
        long invoiceCount
) {
}
