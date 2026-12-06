package com.bank.eccqrsaxon.events;


import org.axonframework.eventsourcing.annotation.EventTag;

public record AccountCreditedEvent(
        @EventTag(key = "accountId") String accountId,
        double amount,
        String currency
) {}
