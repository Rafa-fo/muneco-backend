package com.muneco.bot.service;

import com.muneco.bot.model.Position;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RiskManagementService {
    private final ETradeService eTradeService;
    private double buyingPower = 0.0; // Se sincroniza con el broker
    private double dailyProfitLoss = 0.0;
    private double maxDailyLossPct = 0.15;
    private double entryPct = 0.20;

    // Mijael Medina Strategy Constants - ELITE
    private final double TAKE_PROFIT_TRIGGER_PCT = 11.0; // Mínimo 11% para activar trailing
    private final double TRAILING_PCT = 0.02; // 2% de retroceso desde el pico para vender
    private final double STOP_LOSS_PCT = -15.0;

    private List<Position> openPositions = new ArrayList<>();

    public void openPosition(Position pos) {
        pos.setMaxPriceReached(pos.getEntryPrice()); // Inicializar con el precio de entrada
        log.info("[RISK] Opening position: {} at ${}", pos.getSymbol(), pos.getEntryPrice());
        openPositions.add(pos);
    }

    public boolean canOpenPosition() {
        return dailyProfitLoss > -(getBuyingPower() * maxDailyLossPct);
    }

    public double calculatePositionSize() {
        return getBuyingPower() * entryPct;
    }

    public void updatePL(double pl) {
        this.dailyProfitLoss += pl;
    }

    public void setEntryPct(double pct) {
        this.entryPct = pct;
    }

    public void setMaxDailyLossPct(double pct) {
        this.maxDailyLossPct = pct;
    }

    public List<Position> getOpenPositions() {
        return openPositions;
    }

    public double getBuyingPower() {
        // En cada consulta de estatus, sincronizamos con el broker
        this.buyingPower = eTradeService.getAccountBalance();
        return buyingPower;
    }

    public double getDailyPL() {
        return dailyProfitLoss;
    }

    /**
     * Monitors open positions and triggers sell orders if TP or SL is hit.
     * Implementing Trailing Take Profit: If > 11%, follow the price. If price drops
     * 2% from peak, sell.
     */
    public void monitorPositions(String symbol, double currentPrice) {
        openPositions.removeIf(pos -> {
            if (pos.getSymbol().equals(symbol)) {
                // Actualizar pico de precio si es mayor
                if (currentPrice > pos.getMaxPriceReached()) {
                    pos.setMaxPriceReached(currentPrice);
                }

                double profitPct = pos.calculateProfitPercentage(currentPrice);

                // 1. Lógica de Trailing Stop: Solo se activa si profit >= 11%
                if (profitPct >= TAKE_PROFIT_TRIGGER_PCT) {
                    double dropFromPeak = (pos.getMaxPriceReached() - currentPrice) / pos.getMaxPriceReached();

                    if (dropFromPeak >= TRAILING_PCT) {
                        log.info(
                                "💎 [TRAILING TP] {} reached peak profit. Selling at ${} after 2% drop from top (Profit: {}%)",
                                symbol, currentPrice, String.format("%.2f", profitPct));
                        updatePL((currentPrice - pos.getEntryPrice()) * pos.getQuantity());
                        return true;
                    }
                    // Si sigue subiendo o el drop es < 2%, mantenemos la posición para "lograr un
                    // poco más"
                    return false;
                }

                // 2. Lógica de Stop Loss (-15%)
                if (profitPct <= STOP_LOSS_PCT) {
                    log.info("🛑 [STOP LOSS] {} reached -15%! Selling at ${}", symbol, currentPrice);
                    updatePL((currentPrice - pos.getEntryPrice()) * pos.getQuantity());
                    return true;
                }
            }
            return false;
        });
    }
}
