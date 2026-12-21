package dev.erickmurakami.openfinance;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
public class BootTest {

    @Test
    void applicationStartWithFlywayMigrations(){
        assertTrue(true);
    }
}
