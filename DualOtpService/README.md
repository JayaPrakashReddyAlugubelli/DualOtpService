# Dual OTP Service

A Spring Boot REST API that generates 6-digit OTPs and sends them via both Email and SMS to specified addresses.

## Features

- Generate 6-digit numeric OTP
- Send OTP via Email using Gmail SMTP
- Send OTP via SMS using Twilio
- Send OTP via both Email and SMS in a single request
- Email and Indian phone number validation with specific error messages
- Comprehensive logging with Log4j2
- Single log file (`dualotpservice_log.log`) created when application starts
- Minimal setup with no database required

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Twilio account with SMS capabilities
- Gmail account with App Password for SMTP

## Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd DualOtpService
   ```

2. **Configure credentials**
   
   The `application.properties` file is already configured with your credentials:
   ```properties
   # Email Configuration (Gmail SMTP)
   spring.mail.host=smtp.gmail.com
   spring.mail.port=587
   spring.mail.username=jayaprakashreddy.java.1991@gmail.com
   spring.mail.password=tigkehibgztuxxfa
   spring.mail.properties.mail.smtp.auth=true
   spring.mail.properties.mail.smtp.starttls.enable=true

   # Twilio Configuration
   twilio.account.sid=AC4eab171032d739f3330842c74e1b0732
   twilio.auth.token=6183a8490adaef484c7b147c474601c1
   twilio.phone.number=+16592127158

   # Logging Configuration
   logging.config=classpath:log4j2.xml
   spring.main.banner-mode=off
   ```

3. **Build and run the application**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   The application will start on `http://localhost:8080`

## API Endpoints

### Send OTP via Email and SMS

**Endpoint:** `POST /api/otp/send-email-sms`

**Request Body:**
```json
{
    "email": "jayaprakashreddy.ittechie@gmail.com",
    "mobile": "+919876543210"
}
```

**Response (Success):**
```
OTP successfully sent to your mail id: jayaprakashreddy.ittechie@gmail.com, mobile: +919876543210, OTP: 123456
```

**Response (Validation Errors):**
- **Email only invalid:** `Please provide correct email id`
- **Phone only invalid:** `Please provide correct phone number`
- **Both invalid:** `Please provide correct email id or phone number`

## Validation Rules

### Email Validation:
- Must be a valid email format (e.g., `user@domain.com`)
- Cannot be null or empty
- Must contain `@` symbol and valid domain

### Indian Phone Number Validation:
- Must start with `+91` (India country code)
- Must be followed by exactly 10 digits
- First digit after +91 must be 6, 7, 8, or 9 (valid Indian mobile prefixes)
- Cannot be null or empty
- Examples: `+919876543210`, `+919603049994`

## Logging

The application uses Log4j2 for comprehensive logging. A single log file is created when the application starts:

### Log File:
- **`dualotpservice_log.log`** - Contains all log levels (INFO, WARN, ERROR, DEBUG)

### Log Features:
- **Single File**: One log file created when application starts
- **All Levels**: Contains INFO, WARN, ERROR, and DEBUG logs
- **Size-based Rotation**: Files rotate when they reach 10MB
- **Compression**: Old log files are compressed (.gz format)
- **Retention**: Keeps up to 10 log files
- **Structured Format**: `yyyy-MM-dd HH:mm:ss [thread] LEVEL LoggerName - Message`

### Log Levels:
- **INFO**: Application startup, OTP generation, successful email/SMS sending
- **WARN**: Validation failures, partial failures (email or SMS only)
- **ERROR**: Exception details, complete failures
- **DEBUG**: Detailed OTP generation information

## Testing

You can test the API using curl:

```bash
# Valid request with Indian phone number
curl -X POST http://localhost:8080/api/otp/send-email-sms \
  -H "Content-Type: application/json" \
  -d '{"email": "jayaprakashreddy.ittechie@gmail.com", "mobile": "+919876543210"}'

# Invalid email (will return: "Please provide correct email id")
curl -X POST http://localhost:8080/api/otp/send-email-sms \
  -H "Content-Type: application/json" \
  -d '{"email": "invalid-email", "mobile": "+919876543210"}'

# Invalid phone (will return: "Please provide correct phone number")
curl -X POST http://localhost:8080/api/otp/send-email-sms \
  -H "Content-Type: application/json" \
  -d '{"email": "jayaprakashreddy.ittechie@gmail.com", "mobile": "9876543210"}'

# Both invalid (will return: "Please provide correct email id or phone number")
curl -X POST http://localhost:8080/api/otp/send-email-sms \
  -H "Content-Type: application/json" \
  -d '{"email": "invalid-email", "mobile": "9876543210"}'
```

## Project Structure

```
src/main/java/com/example/dualotpservice/
├── DualOtpServiceApplication.java    # Main Spring Boot application
├── config/
│   └── TwilioConfig.java            # Twilio configuration
├── controller/
│   └── OtpController.java           # REST controller with validation and logging
├── dto/
│   └── OtpRequest.java              # Request DTO with email and mobile
└── service/
    └── OtpService.java              # OTP generation and sending service with logging

src/main/resources/
├── application.properties           # Application configuration
└── log4j2.xml                     # Log4j2 configuration

application_logs/                   # Log files directory (created at runtime)
└── dualotpservice_log.log         # Single log file with all log levels
```

## Notes

- The API returns a simple string message with the OTP
- Email and Indian phone number validation is implemented with specific error messages
- Comprehensive logging with Log4j2 in a single file
- CORS is enabled for all origins
- Email and SMS are sent independently - if one fails, the other will still be attempted
- Uses the email and mobile provided in the request body
- Single log file (`dualotpservice_log.log`) created when application starts

## Credentials Setup

### Twilio Setup
1. Sign up for a Twilio account at https://www.twilio.com
2. Get your Account SID and Auth Token from the Twilio Console
3. Purchase a phone number for sending SMS
4. For trial accounts, verify recipient phone numbers at twilio.com/user/account/phone-numbers/verified

### Gmail SMTP Setup
1. Enable 2-factor authentication on your Gmail account
2. Generate an App Password for the application
3. Use the App Password in the configuration (not your regular password) 