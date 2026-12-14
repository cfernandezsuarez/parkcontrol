package es.safareyes.parkcontrol;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "es.safareyes.parkcontrol")
public class ParkcontrolApplication {
    public static void main(String[] args) {
        SpringApplication.run(ParkcontrolApplication.class, args);
    }
}
