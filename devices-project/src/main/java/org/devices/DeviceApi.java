package org.devices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DeviceApi {
    public static void main(String[] args) {
        SpringApplication.run(DeviceApi.class, args);
        System.out.println("Started main application thread");
    }
}