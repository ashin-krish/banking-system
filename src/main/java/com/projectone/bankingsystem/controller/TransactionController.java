package com.projectone.bankingsystem.controller;


import com.projectone.bankingsystem.dto.TransactionResponseDto;
import com.projectone.bankingsystem.entity.Transaction;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController
{
    private final TransactionService transactionService;

    TransactionController(TransactionService transactionService)
    {
        this.transactionService=transactionService;
    }

    @PostMapping("/addTransaction")
    public ResponseEntity<TransactionResponseDto> addTransaction(@RequestBody Transaction transaction)
    {
        TransactionResponseDto responseDto = transactionService.addTransaction(transaction);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping("/getTransactionById/id/{id}")
    public ResponseEntity<TransactionResponseDto> getTransactionById(@PathVariable Long id)
    {
        TransactionResponseDto responseDto = transactionService.getTransactionById(id);

        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/getAllTransaction")
    public ResponseEntity<Page<TransactionResponseDto>> getAllTransaction(@PageableDefault(
            page = 0,
            size = 10,
            sort = "id",
            direction = Sort.Direction.ASC
    )Pageable pageable)
    {
        Page<TransactionResponseDto> responseDtos = transactionService.getAllTransactions(pageable);

      return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/getTransactionsByAccountId/{accountId}")
    public ResponseEntity<List<TransactionResponseDto>> getTransactionsByAccountId(@PathVariable Long accountId)
    {
        List<TransactionResponseDto> responseDtos = transactionService.getTransactionsByAccountId(accountId);

        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/getAllByTransactionType")
    public ResponseEntity<Page<TransactionResponseDto>> getAllByTransactionType(
            @RequestParam TransactionType transactionType,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.ASC) Pageable pageable)
    {
        Page<TransactionResponseDto> responseDto = transactionService.getTransactionByType(transactionType, pageable);

        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/getTransactionsByTypeAndAccountId/{accountId}")
    public ResponseEntity<Page<TransactionResponseDto>> getTransactionsByTypeAndAccountId(
            @PathVariable Long accountId,
            @RequestParam TransactionType transactionType,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.ASC) Pageable pageable)
    {
        Page<TransactionResponseDto> responseDtos =
                transactionService.getTransactionByTypeAndAccountId(accountId, transactionType, pageable);

        return ResponseEntity.ok(responseDtos);
    }
}
