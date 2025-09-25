package com.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class App {
    public static void main(String[] args) {
        long begin = System.currentTimeMillis();
        SpringApplication.run(App.class, args);
        log.info("项目启动完成,耗时:{}ms",System.currentTimeMillis()-begin);
    }
}
