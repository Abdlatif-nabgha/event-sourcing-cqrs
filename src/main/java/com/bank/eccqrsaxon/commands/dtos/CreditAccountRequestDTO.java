package com.bank.eccqrsaxon.commands.dtos;


public record CreditAccountRequestDTO(
        String accountId,
        double amount,
        String currency
) {
}
