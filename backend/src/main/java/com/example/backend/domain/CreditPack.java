package com.example.backend.domain;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum CreditPack {
    PREMIUM(
            "premium",
            "price_1TNSqQLK78AMU5RLl6chPmIw",
            500,
            "jpy",
            100
    ),
    ULTIMATE(
            "ultimate",
            "price_1TNSuHLK78AMU5RLCmMWMyAh",
            2500,
            "jpy",
            1000
    );

    private final String planId;
    private final String priceId;
    private final int amount;
    private final String currency;
    private final int credits;

    public static CreditPack fromPlanId(String planId) {
        return Arrays.stream(values()).filter(pack -> pack.planId.equals(planId)).findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown planId:" + planId));
    }

}
