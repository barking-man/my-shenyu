package com.mark.demo.publish;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.YieldingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.mark.demo.entity.SimpleDisruptorEvent;
import com.mark.demo.entity.SimpleRegisterData;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Executors;

/**
 * @author mk
 * @data 2026/1/4 22:59
 * @description
 */
@Slf4j
public class SimpleDisruptorPublisher {
    private RingBuffer<SimpleDisruptorEvent> ringBuffer;

    public SimpleDisruptorPublisher() {
        // 1 初始化Disruptor
        Disruptor<SimpleDisruptorEvent> disruptor = new Disruptor<>(
                SimpleDisruptorEvent.FACTORY,
                1024,
                Executors.defaultThreadFactory(),
                ProducerType.MULTI, new YieldingWaitStrategy());
        // 2 绑定消费者
        disruptor.handleEventsWith((event, sequence, endOfBatch) -> {
            SimpleRegisterData registerData = event.getSimpleRegisterData();
            log.info("异步消费注册事件:{}, 接口路径:{}, http方法:{}", registerData.getServiceName(), registerData.getApiPath(), registerData.getHttpMethod());
        });
        // 3 启动Disruptor
        disruptor.start();
        // 4 获得环形缓冲区
        this.ringBuffer = disruptor.getRingBuffer();


    }

    /**
     * 预占机制：先获取序列号，再填充数据，避免消费者读取到未完成的数据
     * 内存屏障：publish() 方法会插入内存屏障，确保数据对消费者可见
     * 异常安全：finally 块保证即使填充数据时抛出异常，序列也会被正确发布
     * @param registerData
     */
    public void publish(SimpleRegisterData registerData) {
        // 确保生产者独占槽位，避免其他生产者同时写入
        long sequence = ringBuffer.next();
        try {
            SimpleDisruptorEvent event = ringBuffer.get(sequence);
            event.setSimpleRegisterData(registerData);
        } finally {
            // 在ringBuffer.next()和ringBuffer.publish之间提供内存屏障，保证消费者只有在写入操作完成后才可看到数据
            ringBuffer.publish(sequence);
        }

    }
}
