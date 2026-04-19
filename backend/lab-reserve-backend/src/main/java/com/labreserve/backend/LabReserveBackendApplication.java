package com.labreserve.backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.labreserve.backend.mapper")
@EnableScheduling
public class LabReserveBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(LabReserveBackendApplication.class, args);
    }

}
