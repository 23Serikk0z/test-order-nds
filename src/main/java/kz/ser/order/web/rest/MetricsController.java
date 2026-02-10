package kz.ser.order.web.rest;


import kz.ser.order.infastructure.metrics.Metrics;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final Metrics metrics;

    @GetMapping("/simple")
    public Map<String, Object> simple() {
        return Map.of(
                "successOrders", metrics.getSuccessOrders(),
                "stockConflicts", metrics.getStockConflicts(),
                "averageDurationMs", metrics.getAverageDuration(),
                "p95DurationMs", metrics.getP95()
        );
    }
}
