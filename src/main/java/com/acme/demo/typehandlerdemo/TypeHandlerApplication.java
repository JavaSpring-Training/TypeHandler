package com.acme.demo.typehandlerdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class TypeHandlerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TypeHandlerApplication.class, args);
    }

}
