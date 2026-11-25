package com.manacommunity.travel.sqs;

public interface SqsMessageHandler {
    String queueName();
    void handle(SqsEventEnvelope envelope) throws Exception;
}
