package com.bank.eccqrsaxon.commands.aggregates;

import com.bank.eccqrsaxon.commands.commands.AddAccountCommand;
import com.bank.eccqrsaxon.enums.AccountStatus;
import com.bank.eccqrsaxon.events.AccountCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventsourcing.annotation.EventSourcingHandler;
import org.axonframework.eventsourcing.annotation.reflection.EntityCreator;
import org.axonframework.extension.spring.stereotype.EventSourced;
import org.axonframework.messaging.commandhandling.annotation.CommandHandler;
import org.axonframework.messaging.eventhandling.gateway.EventAppender;

@Slf4j
@EventSourced(tagKey = "accountId", idType = String.class) //axon
public class AccountAggregate {

    private String accountId;
    private double balance;
    private AccountStatus status;

    @EntityCreator
    public AccountAggregate() {} // for axon

    @CommandHandler
    public static void handler(AddAccountCommand command, EventAppender eventAppender) {
        log.info("############ AddAccountCommand received ############");
        if (command.initialBalance() < 0) throw new IllegalArgumentException("Balance must be positive");

        eventAppender.append(
                new AccountCreatedEvent(
                        command.accountId(),
                        command.initialBalance(),
                        AccountStatus.CREATED,
                        command.currency()
                )
        );
    } // decision function


    @EventSourcingHandler
    public void on(AccountCreatedEvent event) { // evolution function
        log.info("############## AccountCreatedEvent occurred ###########");
        this.accountId = event.accountId();
        this.balance = event.initialBalance();
        this.status = event.status();
    }

}
