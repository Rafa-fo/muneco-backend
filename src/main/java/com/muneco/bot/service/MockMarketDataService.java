package com.muneco.bot.service;

import com.muneco.bot.model.Bar;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class MockMarketDataService implements MarketDataService {
    private final Random random = new Random();

    @Override
    public List<Bar> getHistoricalData(String ticker, String timeframe, int limit) {
        List<Bar> bars = new ArrayList<>();
        LocalDateTime time = LocalDateTime.now().minusHours(limit);
        double price = 150.0 + random.nextDouble() * 50;

        for (int i = 0; i < limit; i++) {
            double open = price;
            double close = open + (random.nextDouble() - 0.5) * 2;
            double high = Math.max(open, close) + random.nextDouble();
            double low = Math.min(open, close) - random.nextDouble();

            bars.add(Bar.builder()
                    .ticker(ticker)
                    .timestamp(time)
                    .open(open)
                    .high(high)
                    .low(low)
                    .close(close)
                    .volume(1000 + random.nextInt(5000))
                    .build());

            time = time.plusMinutes(timeframe.equals("1H") ? 60 : 15);
            price = close;
        }
        return bars;
    }

    @Override
    public Bar getLatestBar(String ticker, String timeframe) {
        return getHistoricalData(ticker, timeframe, 1).get(0);
    }
}
