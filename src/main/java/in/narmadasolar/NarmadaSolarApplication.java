package in.narmadasolar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class NarmadaSolarApplication {
    public static void main(String[] args) {
        SpringApplication.run(NarmadaSolarApplication.class, args);
    }
}
