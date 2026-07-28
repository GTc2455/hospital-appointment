package com.hospital.listener;

import com.hospital.service.AppointmentService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RDelayedQueue;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;



@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutListener {

    private final RedissonClient redissonClient;
    private final AppointmentService appointmentService;

    // 队列名称
    public static final String QUEUE_NAME = "appointment_cancel_queue";

    @PostConstruct
    public void startListener() {
        // 开启一个独立线程来监听，避免阻塞主线程
        new Thread(() -> {
            log.info("启动订单超时监听器...");

            // 1. 获取阻塞队列
            RBlockingQueue<String> blockingQueue = redissonClient.getBlockingQueue(QUEUE_NAME);

            // 2. 获取延时队列 (这一步是关键，它会把到期的元素移动到 blockingQueue)
            // 注意：必须调用一下 getDelayedQueue，Redisson 才会开始后台任务
            RDelayedQueue<String> delayedQueue = redissonClient.getDelayedQueue(blockingQueue);

            while (true) {
                try {
                    // 3. take() 方法会阻塞，直到队列里有元素
                    // 这里拿到的元素就是已经过期的 appointNo
                    String appointNo = blockingQueue.take();

                    log.info("接收到超时订单，准备处理: {}", appointNo);

                    // 4. 调用业务方法处理取消逻辑
                    appointmentService.cancelTimeoutOrder(appointNo);

                } catch (InterruptedException e) {
                    log.error("监听被中断", e);
                    break;
                } catch (Exception e) {
                    log.error("处理超时订单失败", e);
                }
            }
        }).start();
    }
}