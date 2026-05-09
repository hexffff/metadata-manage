package com.hxf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.hxf.service",
    "com.hxf.api",
    "com.hxf.chat.controller",
    "com.hxf.chat.service",
    "com.hxf.chat.store",
    "com.hxf.chat.rag",
    "com.hxf.chat.memory"
})
public class MetadataManageApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetadataManageApplication.class, args);
    }

}
