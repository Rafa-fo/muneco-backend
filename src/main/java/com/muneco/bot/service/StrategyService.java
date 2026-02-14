package com.muneco.bot.service;

import com.muneco.bot.model.Bar;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StrategyService {

    public String analyze(List<Bar> bars1H, List<Bar> bars15M) {
        if (bars1H.isEmpty() || bars15M.isEmpty())
            return "WAIT";

        double ma20_1H = calculateMA(bars1H, 20);
        double ma20_15M = calculateMA(bars15M, 20);

        Bar latest1H = bars1H.get(bars1H.size() - 1);
        Bar latest15M = bars15M.get(bars15M.size() - 1);

        // 1. Salida de MM 20 (1H) expuesto en 15M
        if (latest1H.getClose() > ma20_1H && latest15M.getClose() > ma20_15M) {
            return "CALL - Salida MM20 1H con confirmación 15M";
        }

        if (latest1H.getClose() < ma20_1H && latest15M.getClose() < ma20_15M) {
            return "PUT - Salida MM20 1H con confirmación 15M";
        }

        return "NEUTRAL";
    }

    private double calculateMA(List<Bar> bars, int period) {
        if (bars.size() < period)
            return 0.0;
        return bars.stream()
                .skip(bars.size() - period)
                .mapToDouble(Bar::getClose)
                .average()
                .orElse(0.0);
    }
}
