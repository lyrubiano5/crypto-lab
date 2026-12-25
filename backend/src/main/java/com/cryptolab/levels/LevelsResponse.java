package com.cryptolab.levels;

import java.util.List;

public record LevelsResponse(List<Candle> candles, List<Level> supports, List<Level> resistances) {}
