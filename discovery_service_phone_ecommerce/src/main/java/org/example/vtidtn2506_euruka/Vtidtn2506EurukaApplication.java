package org.example.vtidtn2506_euruka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@EnableEurekaServer
@SpringBootApplication
public class Vtidtn2506EurukaApplication {

    public static void main(String[] args) {
        SpringApplication.run(Vtidtn2506EurukaApplication.class, args);
    }

}
