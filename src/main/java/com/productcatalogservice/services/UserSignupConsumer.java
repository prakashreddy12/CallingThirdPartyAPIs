package com.productcatalogservice.services;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.productcatalogservice.events.UserSignupEvent;

/**
 * Kafka Consumer Service for listening to user signup events
 * This service will be triggered whenever a message arrives on the user-signups topic
 */
@Service
public class UserSignupConsumer {

    /**
     * Listens to user-signups topic and processes new user signup events
     * 
     * @param userSignupEvent The event containing user information
     */
    @KafkaListener(
        topics = "${app.kafka.topic.user-signup}",
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleUserSignup(UserSignupEvent userSignupEvent) {
        try {
            System.out.println("================================");
            System.out.println("Received User Signup Event from Kafka");
            System.out.println("Event: " + userSignupEvent);
            System.out.println("================================");

            // TODO: Process the user signup event in your business logic
            // Examples:
            // 1. Create a user profile in ProductService database
            // 2. Initialize product preferences for the user
            // 3. Send a welcome email
            // 4. Add user to analytics/logging system
            // 5. Update inventory based on user preferences

            processUserSignupEvent(userSignupEvent);

        } catch (Exception e) {
            System.err.println("Error processing user signup event: " + e.getMessage());
            e.printStackTrace();
            // You can add error handling, retry logic, or Dead Letter Queue (DLQ) here
        }
    }

    /**
     * Business logic to process the user signup event
     * 
     * @param event User signup event
     */
    private void processUserSignupEvent(UserSignupEvent event) {
        // Example processing logic
        // In production, you would:
        // 1. Save user info to database
        // 2. Create user profile
        // 3. Initialize user settings

        Long userId = event.getId();
        String userName = event.getName();
        String userEmail = event.getEmail();

        System.out.println("Processing new user: " + userName + " (" + userEmail + ")");
        
        // Your business logic here
        // Example: userProfileService.createProfile(event);
        // Example: userPreferencesService.initializeDefaults(userId);
    }

    /**
     * Alternative listener for handling errors in consumed messages
     * You can add this method for error handling scenarios
     */
    @KafkaListener(
        topics = "${app.kafka.topic.user-signup}-dlt", // Dead Letter Topic
        groupId = "${spring.kafka.consumer.group-id}",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleUserSignupError(UserSignupEvent userSignupEvent) {
        System.err.println("Received message in DLT (Dead Letter Topic): " + userSignupEvent);
        // Handle error scenarios - could log to database or send alert
    }
}
