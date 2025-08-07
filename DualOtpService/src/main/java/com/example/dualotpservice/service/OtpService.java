package com.example.dualotpservice.service;

import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class OtpService {

    private static final Logger logger = LogManager.getLogger(OtpService.class);

    @Value("${twilio.phone.number}")
    private String twilioPhoneNumber;

    @Autowired
    private JavaMailSender mailSender;

    public String generateAndSendOtpEmailSms(String email, String mobile) {
        logger.info("Starting OTP generation and sending process for email: {} and mobile: {}", email, mobile);
        
        // Generate 6-digit OTP
        String otp = generateOtp();
        logger.info("Generated OTP: {} for email: {} and mobile: {}", otp, email, mobile);
        
        boolean emailSent = false;
        boolean smsSent = false;
        
        // Send Email to provided email
        try {
            sendEmail(email, otp);
            emailSent = true;
            logger.info("Email sent successfully to: {}", email);
        } catch (Exception e) {
            logger.error("Error sending email to {}: {}", email, e.getMessage(), e);
        }
        
        // Send SMS to provided mobile
        try {
            sendSms(mobile, otp);
            smsSent = true;
            logger.info("SMS sent successfully to: {}", mobile);
        } catch (Exception e) {
            logger.error("Error sending SMS to {}: {}", mobile, e.getMessage(), e);
        }
        
        String response;
        if (emailSent && smsSent) {
            response = "OTP successfully sent to your mail id: " + email + ", mobile: " + mobile + ", OTP: " + otp;
            logger.info("OTP sent successfully to both email and mobile. Response: {}", response);
        } else if (emailSent) {
            response = "OTP successfully sent to your mail id: " + email + ", mobile: " + mobile + ", OTP: " + otp + " (SMS failed)";
            logger.warn("OTP sent to email only. SMS failed. Response: {}", response);
        } else if (smsSent) {
            response = "OTP successfully sent to your mail id: " + email + ", mobile: " + mobile + ", OTP: " + otp + " (Email failed)";
            logger.warn("OTP sent to mobile only. Email failed. Response: {}", response);
        } else {
            response = "Failed to send OTP to both email and mobile";
            logger.error("Failed to send OTP to both email and mobile");
        }
        
        return response;
    }

    private String generateOtp() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // Generates 6-digit number
        String otpString = String.valueOf(otp);
        logger.debug("Generated OTP: {}", otpString);
        return otpString;
    }

    private void sendEmail(String toEmail, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Your OTP Code");
            message.setText("Your OTP is: " + otp + ". Valid for 5 minutes.");
            
            mailSender.send(message);
            logger.info("Email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            logger.error("Error sending email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    private void sendSms(String toMobile, String otp) {
        try {
            String messageBody = "Your OTP is: " + otp + ". Valid for 5 minutes.";
            
            Message message = Message.creator(
                new PhoneNumber(toMobile),
                new PhoneNumber(twilioPhoneNumber),
                messageBody
            ).create();
            
            logger.info("SMS sent successfully. SID: {} to mobile: {}", message.getSid(), toMobile);
        } catch (Exception e) {
            logger.error("Error sending SMS to {}: {}", toMobile, e.getMessage(), e);
            throw new RuntimeException("Failed to send SMS", e);
        }
    }
} 