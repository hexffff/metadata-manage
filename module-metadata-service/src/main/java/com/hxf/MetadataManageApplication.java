package com.hxf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.hxf.service",
    "com.hxf.service.controller",
    "com.hxf.api"
})
public class MetadataManageApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetadataManageApplication.class, args);
    }

}
