package com.jpmc.midas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Midas Core – JPMC Advanced Software Engineering Forage Simulation.
 *
 * <p>This service simulates the back-end of a banking transaction-processing
 * platform. Key capabilities:
 * <ul>
 *   <li>Real-time event streaming via Apache Kafka</li>
 *   <li>Persistent storage with an H2 in-memory database (JPA / Hibernate)</li>
 *   <li>RESTful API surface for upstream and downstream systems</li>
 * </ul>
 */
@SpringBootApplication
@EnableScheduling
public class MidasApplication {

    public static void main(String[] args) {
        SpringApplication.run(MidasApplication.class, args);
    }
}
