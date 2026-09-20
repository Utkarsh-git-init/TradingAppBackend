package com.utkarsh.tradecurse.controller;

import com.utkarsh.tradecurse.service.CandleStreamService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/stream")
public class CandleStreamController {
    private final CandleStreamService candleStreamService;

    public CandleStreamController(CandleStreamService candleStreamService) {
        this.candleStreamService = candleStreamService;
    }

    @GetMapping("/candles")
    public SseEmitter getCandles(){
        return candleStreamService.subscribe();
    }
}
