package pl.derleta.chess;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveUserDetailsServiceAutoConfiguration;


@SpringBootApplication(exclude = ReactiveUserDetailsServiceAutoConfiguration.class)
public class ChessRestApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChessRestApiApplication.class, args);
    }

}
