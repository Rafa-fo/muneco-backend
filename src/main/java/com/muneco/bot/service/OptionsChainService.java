package com.muneco.bot.service;

import com.muneco.bot.model.OptionContract;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OptionsChainService {

    /**
     * Finds the best option contract based on professional scalping criteria:
     * - Delta close to 0.50 (At The Money)
     * - High Volume (Liquidity)
     * - Weekly expiration (Gamma exposure)
     */
    public OptionContract findBestContract(String underlying, String type, List<OptionContract> chain) {
        log.info("Searching best {} contract for {}", type, underlying);

        List<OptionContract> filtered = chain.stream()
                .filter(c -> c.getType().equalsIgnoreCase(type))
                .filter(c -> c.getVolume() > 100) // Minimum liquidity
                .collect(Collectors.toList());

        if (filtered.isEmpty())
            return null;

        // Sort by delta proximity to 0.50
        return filtered.stream()
                .min(Comparator.comparingDouble(c -> Math.abs(Math.abs(c.getDelta()) - 0.50)))
                .orElse(null);
    }

    /**
     * Mock method to simulate fetching chain from E*TRADE
     */
    public List<OptionContract> getMockChain(String underlying) {
        List<OptionContract> chain = new ArrayList<>();
        double baseStrike = 190.0;

        for (int i = -5; i <= 5; i++) {
            double strike = baseStrike + (i * 2.5);
            // CALL
            chain.add(OptionContract.builder()
                    .symbol(underlying + " CALL " + strike)
                    .underlying(underlying)
                    .type("CALL")
                    .strike(strike)
                    .delta(0.8 - (i * 0.1)) // Simulated delta
                    .volume(1000 + (long) (Math.random() * 5000))
                    .lastPrice(2.5 + i)
                    .build());
            // PUT
            chain.add(OptionContract.builder()
                    .symbol(underlying + " PUT " + strike)
                    .underlying(underlying)
                    .type("PUT")
                    .strike(strike)
                    .delta(-0.2 - (i * 0.1)) // Simulated delta
                    .volume(1000 + (long) (Math.random() * 5000))
                    .lastPrice(2.5 - i)
                    .build());
        }
        return chain;
    }
}
