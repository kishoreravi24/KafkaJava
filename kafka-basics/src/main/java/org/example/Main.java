package org.example;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Main{
    private static final Logger log = LoggerFactory.getLogger(Main.class.getSimpleName());
    public static void main(String[] args) throws ExecutionException, InterruptedException, TimeoutException {
        /* Producer */
        log.info("Producer!");
        // Properties
        Properties properties = new Properties();
        properties.setProperty("bootstrap.servers","localhost:9092");
        properties.setProperty("key.serializer", StringSerializer.class.getName()); // Except strings
        properties.setProperty("value.serializer", StringSerializer.class.getName());


        // Create the producer
        KafkaProducer<String,String> producer = new KafkaProducer<>(properties);

        // Create the producer Records
        ProducerRecord<String,String> producerRecord = new ProducerRecord<>("first_topic","0","send_from_java_code_[2]");

        // Send data
        Future<RecordMetadata> metadataFuture = producer.send(producerRecord);
        RecordMetadata recordMetadata = metadataFuture.get(10L, TimeUnit.SECONDS);
        log.info("Kafka Record sent for topic [{}] to partition [{}] in topic [{}] with offset[{}]","first_topic",recordMetadata.partition(),recordMetadata.topic(),recordMetadata.offset());

        // Flush and close the producer
        producer.flush(); // Tell the producer to send all data and block until done -- synchronous
        producer.close();

        /* Consumer */
        log.info("Consumer!");
        // Properties
        properties.setProperty("Key.deserializer", StringDeserializer.class.getName());
        properties.setProperty("value.deserializer", StringDeserializer.class.getName());
        properties.setProperty("group.id", "kafka-java-consumer");
        properties.setProperty("auto.offset.reset", "earliest");

        // Consumer setup
        KafkaConsumer<String,String> consumer = new KafkaConsumer<>(properties);

        // Create subscriber for the consumer
        consumer.subscribe(List.of("first_topic"));
        try{
            while(true){
                log.info("polling..");
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
                for(ConsumerRecord<String, String> record: records){
                    log.info("Key: {}", record.key(), "value: {}" + record.value());
                }
            }
        }catch (Exception e){
            log.error("e: ", e);
        }finally {
            consumer.close();
        }
    }
}