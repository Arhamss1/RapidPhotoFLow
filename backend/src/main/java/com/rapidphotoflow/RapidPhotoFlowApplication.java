package com.rapidphotoflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application entry point for RapidPhotoFlow backend service.
 * 
 * This application demonstrates:
 * - Clean layered architecture (Controller -> Service -> Repository)
 * - Event-driven workflow simulation
 * - RESTful API design
 * - Scheduled background processing
 * 
 * @author AI-Generated (Cursor + Claude)
 */
@SpringBootApplication
@EnableScheduling
public class RapidPhotoFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(RapidPhotoFlowApplication.class, args);
    }
}

