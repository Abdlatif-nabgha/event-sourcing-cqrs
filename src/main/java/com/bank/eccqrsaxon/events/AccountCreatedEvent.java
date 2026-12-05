package com.bank.eccqrsaxon.events;


import com.bank.eccqrsaxon.enums.AccountStatus;
import org.axonframework.eventsourcing.annotation.EventTag;

public record AccountCreatedEvent(
        @EventTag(key = "accountId") String accountId,
        double initialBalance,
        AccountStatus status,
        String currency
) {}
