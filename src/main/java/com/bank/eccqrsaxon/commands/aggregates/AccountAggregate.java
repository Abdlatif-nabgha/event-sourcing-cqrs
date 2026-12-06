package com.bank.eccqrsaxon.commands.aggregates;

import com.bank.eccqrsaxon.commands.commands.AddAccountCommand;
import com.bank.eccqrsaxon.commands.commands.CreditAccountCommand;
import com.bank.eccqrsaxon.enums.AccountStatus;
import com.bank.eccqrsaxon.events.AccountActivatedEvent;
import com.bank.eccqrsaxon.events.AccountCreatedEvent;
import com.bank.eccqrsaxon.events.AccountCreditedEvent;
import lombok.extern.slf4j.Slf4j;
import org.axonframework.eventsourcing.annotation.EventSourcingHandler;
import org.axonframework.eventsourcing.annotation.reflection.EntityCreator;
import org.axonframework.extension.spring.stereotype.EventSourced;
import org.axonframework.messaging.commandhandling.annotation.CommandHandler;
import org.axonframework.messaging.eventhandling.gateway.EventAppender;

@Slf4j
@EventSourced(tagKey = "accountId", idType = String.class)
public class AccountAggregate {

    private String accountId;
    private double balance;
    private AccountStatus status;

    @EntityCreator
    public AccountAggregate() {} // for Axon

    // ---------- Decision functions (commands) ----------

    @CommandHandler
    public static void createAccount(AddAccountCommand command, EventAppender eventAppender) {
        log.info("############ AddAccountCommand received ############");
        if (command.initialBalance() < 0) {
            throw new IllegalArgumentException("Initial balance must not be negative");
        }
        eventAppender.append(new AccountCreatedEvent(
                command.accountId(),
                command.initialBalance(),
                AccountStatus.CREATED,
                command.currency()
        ));

        eventAppender.append(new AccountActivatedEvent(
                command.accountId(),
                AccountStatus.ACTIVATED
        ));
    }

    @CommandHandler
    public void creditAccount(CreditAccountCommand command, EventAppender eventAppender) {
        log.info("############ CreditAccountCommand received ############");
        if (status != AccountStatus.ACTIVATED) {
            throw new IllegalArgumentException("The account " + command.accountId() + " is not activated");
        }
        if (command.amount() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        eventAppender.append(new AccountCreditedEvent(
                command.accountId(),
                command.amount(),
                command.currency()
        ));
    }

    // ---------- Evolution functions (events) ----------

    @EventSourcingHandler
    public void onAccountCreated(AccountCreatedEvent event) {
        log.info("############## AccountCreatedEvent occurred ###########");
        this.accountId = event.accountId();
        this.balance = event.initialBalance();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void onAccountCredited(AccountCreditedEvent event) {
        log.info("############## AccountCreditedEvent occurred ###########");
        this.balance += event.amount();
    }
}