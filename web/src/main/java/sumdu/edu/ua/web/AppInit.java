package sumdu.edu.ua.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.web.servlet.ServletComponentScan;

/** Точка входу. Біни шукаються в усіх модулях: core, persistence, web. */
@SpringBootApplication(scanBasePackages = "sumdu.edu.ua")
@ConfigurationPropertiesScan
@ServletComponentScan
public class AppInit {

    public static void main(String[] args) {
        SpringApplication.run(AppInit.class, args);
    }
}
