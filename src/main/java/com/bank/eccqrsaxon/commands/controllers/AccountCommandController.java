package com.bank.eccqrsaxon.commands.controllers;

import com.bank.eccqrsaxon.commands.commands.AddAccountCommand;
import com.bank.eccqrsaxon.commands.dtos.AddNewAccountRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.axonframework.messaging.commandhandling.gateway.CommandGateway;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/accounts")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;

    @PostMapping("/add")
    public CompletableFuture<String> addNewAccount(
            @RequestBody AddNewAccountRequestDTO request
    ) {
        String id = UUID.randomUUID().toString();
        AddAccountCommand command = new AddAccountCommand(id, request.initialBalance(), request.currency());

        return commandGateway.send(command)
                .getResultMessage()
                .thenApply(_ -> id);
    }
}
