package com.muneco.bot.controller;

import com.muneco.bot.model.Bar;
import com.muneco.bot.service.MarketDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/market-data")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MarketDataController {

    private final MarketDataService marketDataService;

    @GetMapping("/historical")
    public List<Bar> getHistoricalData(
            @RequestParam String ticker,
            @RequestParam(defaultValue = "15M") String timeframe,
            @RequestParam(defaultValue = "100") int limit) {
        return marketDataService.getHistoricalData(ticker, timeframe, limit);
    }

    @GetMapping("/latest")
    public Bar getLatestBar(
            @RequestParam String ticker,
            @RequestParam(defaultValue = "15M") String timeframe) {
        return marketDataService.getLatestBar(ticker, timeframe);
    }
}
