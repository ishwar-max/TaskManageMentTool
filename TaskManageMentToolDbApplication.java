package com.TaskManageMentTool_DB;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
    "com.TaskManageMentTool_DB",
    "com.TaskmanageMent_DB"
})
public class TaskManageMentToolDbApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskManageMentToolDbApplication.class, args);
    }
}