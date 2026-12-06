package com.bank.eccqrsaxon.events;


import com.bank.eccqrsaxon.enums.AccountStatus;
import org.axonframework.eventsourcing.annotation.EventTag;

public record AccountActivatedEvent(
        @EventTag(key = "accountId") String accountId,
        AccountStatus status
) {}
