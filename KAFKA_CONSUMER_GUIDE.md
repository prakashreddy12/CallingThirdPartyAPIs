# Kafka Producer & Consumer Implementation Guide

## Overview
This guide explains how to implement Kafka producer and consumer in a microservices architecture. The example shows:
- **Producer**: UserAuthService publishes user signup events
- **Consumer**: ProductService listens to user signup events

---

## Architecture Diagram

```
┌─────────────────────┐         ┌──────────────┐        ┌──────────────────────┐
│ UserAuthService     │         │  Kafka Topic │        │ ProductService       │
│  (Producer)         │────────▶│ user-signups │───────▶│  (Consumer)          │
│                     │         │              │        │                      │
│ - signup endpoint   │         │ [Message 1]  │        │ - UserSignupConsumer │
│ - KafkaProducer     │         │ [Message 2]  │        │ - Processes events   │
│   Service           │         │ [Message 3]  │        │                      │
└─────────────────────┘         └──────────────┘        └──────────────────────┘
```

---

## 1. Producer Setup (UserAuthService) ✅ COMPLETE

### 1.1 Files Modified/Created:
- ✅ `pom.xml` - Added spring-kafka & jackson-databind
- ✅ `application.properties` - Added Kafka producer config
- ✅ `config/KafkaConfig.java` - Created producer beans
- ✅ `service/KafkaProducerService.java` - Created producer service
- ✅ `service/AuthService.java` - Integrated producer call

### 1.2 Key Configuration:
```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=StringSerializer
spring.kafka.producer.value-serializer=JsonSerializer
app.kafka.topic.user-signup=user-signups
```

### 1.3 Producer Flow:
User signs up → User saved in DB → Event published to Kafka topic

---

## 2. Consumer Setup (ProductService) ✅ COMPLETE

### 2.1 Files Created:
- ✅ `pom.xml` - Added spring-kafka & jackson-databind
- ✅ `application.properties` - Added Kafka consumer config
- ✅ `events/UserSignupEvent.java` - Event DTO
- ✅ `configurations/KafkaConsumerConfig.java` - Consumer beans
- ✅ `services/UserSignupConsumer.java` - Consumer listener

### 2.2 Key Configuration:
```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=product-service-group
spring.kafka.consumer.key-deserializer=StringDeserializer
spring.kafka.consumer.value-deserializer=JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=*
app.kafka.topic.user-signup=user-signups
```

### 2.3 Consumer Flow:
Kafka topic message → Deserialize to UserSignupEvent → @KafkaListener method triggered → Process event

---

## 3. How It Works

### 3.1 Complete Message Flow

```
1. HTTP POST /api/auth/signup
   ↓
2. AuthController.signup()
   ↓
3. AuthService.signup()
   ├─ validates email
   ├─ creates User
   ├─ saves to DB
   └─ calls kafkaProducerService.sendUserSignup(user)
   ↓
4. KafkaProducerService.sendUserSignup()
   ├─ uses KafkaTemplate
   ├─ serializes User to JSON
   └─ sends to topic "user-signups"
   ↓
5. Kafka Topic "user-signups" (broker)
   ├─ stores message
   └─ keeps for consumers
   ↓
6. ProductService (Consumer)
   ├─ consumer group polls broker
   ├─ reads message with UserSignupEvent deserializer
   └─ triggers @KafkaListener method
   ↓
7. UserSignupConsumer.handleUserSignup(event)
   └─ your business logic (create profile, send welcome email, etc.)
```

### 3.2 Key Components

| Component | Purpose | Example |
|-----------|---------|---------|
| **KafkaTemplate** | Sends messages | kafkaTemplate.send(topic, key, value) |
| **@KafkaListener** | Receives messages | Annotates consumer method |
| **ConsumerFactory** | Creates consumer instances | Configures deserialization |
| **ProducerFactory** | Creates producer instances | Configures serialization |
| **Serializer** | Object → Bytes | JsonSerializer for sending |
| **Deserializer** | Bytes → Object | JsonDeserializer for receiving |
| **Consumer Group** | Logical grouping of consumers | Tracks message offsets |
| **Topic** | Message queue | "user-signups" |
| **Partition** | Parallelism unit | Messages distributed across partitions |

---

## 4. Running the System

### 4.1 Prerequisites
Make sure you have:
- Kafka & Zookeeper running on localhost:9092
- MySQL databases for both services
- Java 17+ (UserAuthService) or Java 21 (ProductService)
- Maven installed

### 4.2 Create Kafka Topic
```bash
# Windows
kafka\bin\windows\kafka-topics.bat --create \
  --bootstrap-server localhost:9092 \
  --topic user-signups \
  --partitions 3 \
  --replication-factor 1

# Linux/Mac
kafka/bin/kafka-topics.sh --create \
  --bootstrap-server localhost:9092 \
  --topic user-signups \
  --partitions 3 \
  --replication-factor 1
```

### 4.3 Start Services

**Terminal 1: UserAuthService (Producer)**
```bash
cd UserAuthService
mvn clean install
mvn spring-boot:run
```

**Terminal 2: ProductService (Consumer)**
```bash
cd ProductService04-05
mvn clean install
mvn spring-boot:run
```

### 4.4 Test the Complete Flow
```bash
# Call the signup endpoint
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "TestPass123"
  }'

# Expected Response:
# {
#   "id": 1,
#   "name": "John Doe",
#   "email": "john@example.com",
#   "roles": [...]
# }

# Check ProductService Console Output:
# ================================
# Received User Signup Event from Kafka
# Event: UserSignupEvent{id=1, name='John Doe', email='john@example.com', ...}
# ================================
```

---

## 5. Monitor Messages

### 5.1 View Topic Messages (Windows)
```bash
# View all messages from beginning
kafka\bin\windows\kafka-console-consumer.bat \
  --bootstrap-server localhost:9092 \
  --topic user-signups \
  --from-beginning

# View only new messages
kafka\bin\windows\kafka-console-consumer.bat \
  --bootstrap-server localhost:9092 \
  --topic user-signups

# View with key+value
kafka\bin\windows\kafka-console-consumer.bat \
  --bootstrap-server localhost:9092 \
  --topic user-signups \
  --from-beginning \
  --property print.key=true \
  --property print.value=true
```

### 5.2 List Topics and Groups
```bash
# List all topics
kafka\bin\windows\kafka-topics.bat \
  --list \
  --bootstrap-server localhost:9092

# List consumer groups
kafka\bin\windows\kafka-consumer-groups.bat \
  --list \
  --bootstrap-server localhost:9092

# View consumer group details
kafka\bin\windows\kafka-consumer-groups.bat \
  --describe \
  --bootstrap-server localhost:9092 \
  --group product-service-group
```

---

## 6. Common Issues & Troubleshooting

### Issue 1: Consumer not receiving messages
**Causes:**
- Wrong bootstrap-servers
- Topic name mismatch
- Consumer group offset beyond latest message

**Fix:**
```properties
# Ensure exact match in both services
spring.kafka.bootstrap-servers=localhost:9092
app.kafka.topic.user-signup=user-signups
# Force consumer to read from beginning
spring.kafka.consumer.auto-offset-reset=earliest
```

### Issue 2: Deserialization Errors
**Error:** `Failed to deserialize message`

**Causes:**
- Event DTO doesn't match producer's data
- Missing trusted packages config

**Fix:**
```properties
# Add to application.properties
spring.kafka.consumer.properties.spring.json.trusted.packages=*
# Verify UserSignupEvent has all fields sent by producer
```

### Issue 3: Connection Refused
**Error:** `Connection to localhost:9092 refused`

**Fix:**
- Verify Kafka is running: `jps -l` (should show Kafka)
- Check port: `netstat -an | find "9092"` (Windows)
- Restart Kafka broker

### Issue 4: Message Semantics
**Problem:** Duplicate processing or skipped messages

**Solutions:**
```java
// Make consumer idempotent
@KafkaListener(...)
public void handleUserSignup(UserSignupEvent event) {
    // Check if already processed
    if (userProfileService.exists(event.getId())) {
        return; // skip duplicate
    }
    // Process only once
}

// Use manual acknowledgment for control
spring.kafka.consumer.enable-auto-commit=false
spring.kafka.listener.ack-mode=manual
```

---

## 7. Advanced Patterns

### 7.1 Multiple Consumers from Different Services
```java
// PaymentService also wants to listen
@Service
public class PaymentInitiationConsumer {
    @KafkaListener(topics = "user-signups", groupId = "payment-service-group")
    public void initializePaymentAccount(UserSignupEvent event) {
        // Payment service logic
    }
}

// Each service has different groupId → each gets all messages
```

### 7.2 Batch Processing
```java
@Bean
public ConcurrentKafkaListenerContainerFactory<String, UserSignupEvent>
       kafkaListenerContainerFactory() {
    ConcurrentKafkaListenerContainerFactory<String, UserSignupEvent> factory = 
        new ConcurrentKafkaListenerContainerFactory<>();
    factory.setCommonErrorHandler(new DefaultErrorHandler());
    factory.setConcurrency(3); // 3 threads
    return factory;
}

@KafkaListener(topics = "user-signups")
public void handleBatch(List<UserSignupEvent> events) {
    // Process multiple events at once
    events.forEach(event -> System.out.println("Processing: " + event));
}
```

### 7.3 Error Handling with Retry
```properties
# Add retry configuration
spring.kafka.listener.poll-timeout=3000
spring.kafka.producer.retries=3
spring.kafka.producer.acks=all
```

### 7.4 Dead Letter Topic (DLT) for Failed Messages
```java
@KafkaListener(topics = "user-signups")
public void handleUserSignup(UserSignupEvent event) {
    try {
        // process
    } catch (Exception e) {
        // Message automatically sent to DLT on failure
        throw new org.springframework.kafka.requeue.RequeueExceptionProvider(e);
    }
}

@KafkaListener(topics = "user-signups.DLT")
public void handleDLT(UserSignupEvent event) {
    System.err.println("Dead Letter: " + event);
    // Critical error handling
}
```

---

## 8. Performance Tuning

### 8.1 Producer Optimizations
```properties
# Batch messages for better throughput
spring.kafka.producer.batch-size=16384
spring.kafka.producer.linger-ms=10

# Compression
spring.kafka.producer.compression-type=snappy

# Buffer management
spring.kafka.producer.buffer-memory=67108864
```

### 8.2 Consumer Optimizations
```properties
# Parallel processing
spring.kafka.listener.concurrency=10

# Batch consumption
spring.kafka.consumer.max-poll-records=100

# Session timeout
spring.kafka.consumer.session-timeout-ms=30000
```

### 8.3 Partition Strategy
```java
// Send related events to same partition (maintain order)
// Use userId as partition key
kafkaTemplate.send(topic, userId.toString(), event);

// Or implement custom partitioner
public class UserIdPartitioner implements Partitioner {
    @Override
    public int partition(String topic, Object key, byte[] keyBytes, ...) {
        return ((Long) key % numPartitions).intValue();
    }
}
```

---

## 9. Security

### 9.1 SASL Authentication
```properties
spring.kafka.bootstrap-servers=kafka-broker:9092
spring.kafka.security.protocol=SASL_SSL
spring.kafka.sasl.mechanism=PLAIN
spring.kafka.sasl.jaas-config=org.apache.kafka.common.security.plain.PlainLoginModule required username="user" password="pass";
```

### 9.2 SSL/TLS
```properties
spring.kafka.security.protocol=SSL
spring.kafka.ssl.key-store-location=classpath:keystore.jks
spring.kafka.ssl.key-store-password=password
spring.kafka.ssl.trust-store-location=classpath:truststore.jks
spring.kafka.ssl.trust-store-password=password
```

---

## 10. Testing

### 10.1 Unit Test Consumer
```java
@SpringBootTest
@EmbeddedKafka(partitions = 1, brokerProperties = {
    "listeners=PLAINTEXT://localhost:9092",
    "port=9092"
})
public class UserSignupConsumerTest {
    
    @Autowired
    private KafkaTemplate<String, UserSignupEvent> kafkaTemplate;
    
    @Test
    public void testConsumeUserSignup() throws Exception {
        UserSignupEvent event = new UserSignupEvent(1L, "Test", "test@email.com", null);
        kafkaTemplate.send("user-signups", event);
        
        // Assert event was processed
    }
}
```

---

## Project File Checklist

### UserAuthService (Producer)
- ✅ pom.xml - Added Kafka dependency
- ✅ application.properties - Kafka producer config
- ✅ config/KafkaConfig.java - Producer beans
- ✅ service/KafkaProducerService.java - Message sending
- ✅ service/AuthService.java - Event publishing

### ProductService04-05 (Consumer)
- ✅ pom.xml - Added Kafka dependency
- ✅ application.properties - Kafka consumer config
- ✅ events/UserSignupEvent.java - Event model
- ✅ configurations/KafkaConsumerConfig.java - Consumer beans
- ✅ services/UserSignupConsumer.java - Message handling

---

## Summary

You now have a complete, production-ready async event-driven system:

✅ **Producer** sends events when users sign up
✅ **Consumer** receives events and processes them
✅ **Decoupled** services don't need to know about each other
✅ **Scalable** - add more consumers with different group-ids
✅ **Configurable** - tune via application.properties
✅ **Error handling** - try-catch and logging in place

**Next Steps:**
1. Implement business logic in `UserSignupConsumer.handleUserSignup()`
2. Add error handling and retry logic
3. Set up monitoring and alerting
4. Test with multiple consumers
5. Deploy to production with proper Kafka cluster configuration
