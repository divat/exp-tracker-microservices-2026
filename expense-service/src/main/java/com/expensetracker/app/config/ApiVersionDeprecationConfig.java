package com.expensetracker.app.config;

import java.net.URI;
import java.time.ZonedDateTime;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.accept.ApiVersionDeprecationHandler;
import org.springframework.web.accept.StandardApiVersionDeprecationHandler;

@Configuration
public class ApiVersionDeprecationConfig {

    @Bean
    public ApiVersionDeprecationHandler apiVersionDeprecationHandler() {

        StandardApiVersionDeprecationHandler handler =
                new StandardApiVersionDeprecationHandler();

        handler.configureVersion("1.0.0")
                .setDeprecationDate(
                        ZonedDateTime.parse("2026-11-04T00:00:00Z"))
                .setSunsetDate(
                        ZonedDateTime.parse("2027-06-30T23:59:59Z"))
                .setDeprecationLink(
                        URI.create("https://dhivakar.api.version.com/expense-api/v2-migration"));

        handler.configureVersion("1.1.0")
                .setDeprecationDate(
                        ZonedDateTime.parse("2026-11-04T00:00:00Z"))
                .setSunsetDate(
                        ZonedDateTime.parse("2027-06-30T23:59:59Z"))
                .setDeprecationLink(
                        URI.create("https://dhivakar.api.version.com/expense-api/v2-migration"));              


        handler.configureVersion("2.0.0")
                .setDeprecationDate(
                        ZonedDateTime.parse("2026-11-21T00:00:00Z"))
                .setSunsetDate(
                        ZonedDateTime.parse("2027-07-30T23:59:59Z"))
                .setDeprecationLink(
                        URI.create("https://dhivakar.api.version.com/expense-api/v3-migration"));
                        
        return handler;
    }
}