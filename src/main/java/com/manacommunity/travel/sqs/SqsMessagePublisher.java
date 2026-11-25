package com.manacommunity.travel.sqs;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Service
public class SqsMessagePublisher {

    public void publishAfterCommit(String queueName, String eventType, Object payload, Runnable localFallback) {
        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    if (localFallback != null) localFallback.run();
                }
            });
        } else {
            if (localFallback != null) localFallback.run();
        }
    }

    public boolean publish(String queueName, String eventType, Object payload, Runnable localFallback) {
        if (localFallback != null) {
            localFallback.run();
            return true;
        }
        return false;
    }
}
