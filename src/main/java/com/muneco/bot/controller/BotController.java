package com.muneco.bot.controller;

import com.muneco.bot.model.OptionContract;
import com.muneco.bot.model.Position;
import com.muneco.bot.service.MarketDataService;
import com.muneco.bot.service.OptionsChainService;
import com.muneco.bot.service.RiskManagementService;
import com.muneco.bot.service.StrategyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bot")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BotController {
    private final StrategyService strategyService;
    private final RiskManagementService riskService;
    private final MarketDataService marketDataService;
    private final OptionsChainService optionsService;
    private boolean autoTrading = false;

    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("buyingPower", riskService.getBuyingPower());
        status.put("dailyPL", riskService.getDailyPL());
        status.put("active", riskService.canOpenPosition());
        status.put("autoTrading", autoTrading);
        return status;
    }

    @PostMapping("/auto-trading")
    public void setAutoTrading(@RequestParam boolean enabled) {
        this.autoTrading = enabled;
    }

    @PostMapping("/risk")
    public void setRisk(@RequestParam double entryPct, @RequestParam double stopLoss) {
        riskService.setEntryPct(entryPct / 100.0);
        riskService.setMaxDailyLossPct(stopLoss / 100.0);
    }

    @PostMapping("/trade")
    public String executeTrade(@RequestParam String ticker, @RequestParam String type) {
        if (!riskService.canOpenPosition()) {
            return "Risk Limit Reached: Daily loss limit or buying power constraint.";
        }

        // Find the best contract
        List<OptionContract> chain = optionsService.getMockChain(ticker);
        OptionContract best = optionsService.findBestContract(ticker, type, chain);

        if (best == null)
            return "No suitable option contract found for " + ticker;

        // Register position for TP/SL monitoring
        Position newPos = Position.builder()
                .symbol(best.getSymbol())
                .underlying(ticker)
                .type(type)
                .entryPrice(best.getAsk()) // Buying at the ask price
                .quantity(10) // Fixed quantity for simulation
                .openTime(LocalDateTime.now())
                .build();

        riskService.openPosition(newPos);

        return "ORDER PLACED: Buy " + best.getType() + " " + ticker + " Strike " + best.getStrike() +
                " (Delta: " + String.format("%.2f", best.getDelta()) + ") - Symbol: " + best.getSymbol();
    }

    @GetMapping("/signal/{ticker}")
    public String getSignal(@PathVariable String ticker) {
        var bars1H = marketDataService.getHistoricalData(ticker, "1H", 30);
        var bars15M = marketDataService.getHistoricalData(ticker, "15M", 30);
        return strategyService.analyze(bars1H, bars15M);
    }
}
