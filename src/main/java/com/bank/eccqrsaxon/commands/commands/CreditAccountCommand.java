package com.bank.eccqrsaxon.commands.commands;


import org.axonframework.modelling.annotation.TargetEntityId;

public record CreditAccountCommand(
        @TargetEntityId String accountId,
        double amount,
        String currency
) {
}
