package com.bank.eccqrsaxon.commands.dtos;


public record AddNewAccountRequestDTO (
        double initialBalance,
        String currency
) {
}
