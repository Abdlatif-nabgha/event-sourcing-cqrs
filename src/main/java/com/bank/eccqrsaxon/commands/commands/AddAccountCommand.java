package com.bank.eccqrsaxon.commands.commands;


import org.axonframework.modelling.annotation.TargetEntityId;

public record AddAccountCommand(
        @TargetEntityId String accountId,
        double initialBalance,
        String currency
) {}
