package com.bank.eccqrsaxon.commands.controllers;

import com.bank.eccqrsaxon.commands.commands.AddAccountCommand;
import com.bank.eccqrsaxon.commands.commands.CreditAccountCommand;
import com.bank.eccqrsaxon.commands.dtos.AddNewAccountRequestDTO;
import com.bank.eccqrsaxon.commands.dtos.CreditAccountRequestDTO;
import lombok.RequiredArgsConstructor;
import org.axonframework.messaging.commandhandling.gateway.CommandGateway;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/accounts")
@RequiredArgsConstructor
public class AccountCommandController {

    private final CommandGateway commandGateway;
    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper;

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

    @PostMapping("/credit")
    public CompletableFuture<String> creditAccount(
            @RequestBody CreditAccountRequestDTO request
    ) {
        CreditAccountCommand command = new CreditAccountCommand(
                request.accountId(), request.amount(), request.currency()
        );

        return commandGateway.send(command)
                .getResultMessage()
                .thenApply(_ -> request.accountId());
    }

    // Debug only: reads the raw rows of the Axon event table and decodes the JSON
    @GetMapping("/events/{accountId}")
    public List<Map<String, Object>> events(@PathVariable String accountId) {
        String sql = """
                select global_index, aggregate_identifier, aggregate_sequence_number, aggregate_type,
                       identifier, "timestamp", "type", version,
                       convert_from(lo_get(payload), 'UTF8')  as payload,
                       convert_from(lo_get(metadata), 'UTF8') as metadata
                from aggregate_event_entry
                where aggregate_identifier = ?
                order by aggregate_sequence_number
                """;

        return jdbcTemplate.query(sql, (rs, _) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("aggregateType", rs.getString("aggregate_type"));
            row.put("aggregateIdentifier", rs.getString("aggregate_identifier"));
            row.put("sequenceNumber", rs.getLong("aggregate_sequence_number"));
            row.put("identifier", rs.getString("identifier"));
            row.put("timestamp", rs.getString("timestamp"));
            row.put("payload", jsonMapper.readValue(rs.getString("payload"), Object.class));
            row.put("metadata", jsonMapper.readValue(rs.getString("metadata"), Object.class));
            row.put("payloadType", rs.getString("type"));
            return row;
        }, accountId);
    }
}