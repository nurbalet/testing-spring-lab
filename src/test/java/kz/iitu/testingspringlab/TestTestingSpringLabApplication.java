package kz.iitu.testingspringlab;

import org.springframework.boot.SpringApplication;

public class TestTestingSpringLabApplication {

    public static void main(String[] args) {
        SpringApplication.from(TestingSpringLabApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
