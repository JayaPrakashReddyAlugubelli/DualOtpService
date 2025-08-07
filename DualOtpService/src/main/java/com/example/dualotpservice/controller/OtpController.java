package com.example.dualotpservice.controller;

import com.example.dualotpservice.dto.OtpRequest;
import com.example.dualotpservice.service.OtpService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/otp")
@CrossOrigin(origins = "*")
public class OtpController {

    private static final Logger logger = LogManager.getLogger(OtpController.class);

    @Autowired
    private OtpService otpService;

    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    // Phone number validation pattern for Indian numbers (+91 followed by 10 digits)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^\\+91[6-9]\\d{9}$"
    );

    @PostMapping("/send-email-sms")
    public ResponseEntity<String> sendOtpEmailSms(@RequestBody OtpRequest request) {
        logger.info("Received OTP request for email: {} and mobile: {}", 
                   request.getEmail(), request.getMobile());
        
        try {
            boolean emailValid = true;
            boolean phoneValid = true;
            
            // Validate email
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                logger.warn("Email validation failed: email is null or empty");
                emailValid = false;
            } else if (!EMAIL_PATTERN.matcher(request.getEmail().trim()).matches()) {
                logger.warn("Email validation failed: invalid email format - {}", request.getEmail());
                emailValid = false;
            }

            // Validate mobile
            if (request.getMobile() == null || request.getMobile().trim().isEmpty()) {
                logger.warn("Mobile validation failed: mobile is null or empty");
                phoneValid = false;
            } else if (!PHONE_PATTERN.matcher(request.getMobile().trim()).matches()) {
                logger.warn("Mobile validation failed: invalid mobile format - {}. Expected format: +91XXXXXXXXXX (10 digits after +91)", request.getMobile());
                phoneValid = false;
            }

            // Return appropriate error message based on validation results
            if (!emailValid && !phoneValid) {
                return ResponseEntity.badRequest().body("Please provide correct email id or phone number");
            } else if (!emailValid) {
                return ResponseEntity.badRequest().body("Please provide correct email id");
            } else if (!phoneValid) {
                return ResponseEntity.badRequest().body("Please provide correct phone number");
            }

            logger.info("Validation passed for email: {} and mobile: {}", 
                       request.getEmail().trim(), request.getMobile().trim());

            // If validation passes, proceed with OTP generation and sending
            String response = otpService.generateAndSendOtpEmailSms(
                request.getEmail().trim(), 
                request.getMobile().trim()
            );
            
            logger.info("OTP request processed successfully. Response: {}", response);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error processing OTP request for email: {} and mobile: {}. Error: {}", 
                        request.getEmail(), request.getMobile(), e.getMessage(), e);
            return ResponseEntity.internalServerError()
                .body("Failed to send OTP: " + e.getMessage());
        }
    }
} 