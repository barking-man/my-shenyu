package com.mark.demo.entity;

import com.lmax.disruptor.EventFactory;
import lombok.Data;

/**
 * @author mk
 * @data 2026/1/4 22:10
 * @description
 */
@Data
public class SimpleDisruptorEvent {
    private SimpleRegisterData simpleRegisterData;

    public static final EventFactory<SimpleDisruptorEvent> FACTORY = SimpleDisruptorEvent::new;
}
