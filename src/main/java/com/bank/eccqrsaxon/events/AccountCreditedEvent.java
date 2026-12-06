package com.bank.eccqrsaxon.events;



public record AccountCreditedEvent(
        String accountId, double amount, String currency)  {
}
