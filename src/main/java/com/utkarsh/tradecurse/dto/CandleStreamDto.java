package com.utkarsh.tradecurse.dto;


import com.utkarsh.tradecurse.entity.*;
import lombok.Data;

import java.util.List;

@Data
public class CandleStreamDto {
    List<MinuteCandle> minuteCandles;
    List<FiveMinuteCandle> fiveMinuteCandles;
    List<FifteenMinuteCandle> fifteenMinuteCandles;
    List<HourCandle> hourCandles;
    List<SixHourCandle> sixHourCandles;
    List<DayCandle> dayCandles;
}
