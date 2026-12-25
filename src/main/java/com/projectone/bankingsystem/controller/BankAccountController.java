package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.*;
import com.projectone.bankingsystem.entity.BankAccount;
import com.projectone.bankingsystem.service.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/bankAccount")
public class BankAccountController
{
    BankAccountService bankAccountService;

    BankAccountController(BankAccountService bankAccountService)
    {
        this.bankAccountService=bankAccountService;

    }

    @PostMapping("/addAccount/id/{customerId}")
    public ResponseEntity<BankAccountResponseDto> addBankAccount(@PathVariable Long customerId,
                                         @RequestBody @Valid BankAccount bankAccount)
    {
        BankAccountResponseDto responseDto = bankAccountService.addBankAccount(customerId,bankAccount);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);

    }

    @GetMapping("/getAccountById/{accountId}")
    public ResponseEntity<BankAccountResponseDto> getBankAccountById(@PathVariable Long accountId)
    {
        BankAccountResponseDto responseDto = bankAccountService.getBankAccountById(accountId);

        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/getAllAccountwithCustomerId/id/{customerId}")
    public ResponseEntity<Page<BankAccountResponseDto>> getBankAccountWithCustomerId(@PageableDefault(
            page = 0,
            size = 10,
            sort = "customer.id",
            direction = Sort.Direction.ASC
    )Pageable pageable, @PathVariable Long customerId)
    {
        Page<BankAccountResponseDto> responseDtos = bankAccountService.getAccountsByCustomerId(customerId,
                pageable);

        return ResponseEntity.ok(responseDtos);
    }

    @PostMapping("/depositMoney")
    public ResponseEntity<BankAccountResponseDto> depositMoney(@RequestBody @Valid DepositRequestDto depositRequestDto)
    {
        BankAccountResponseDto responseDto = bankAccountService.deposit(depositRequestDto);

        return ResponseEntity.ok(responseDto);
    }


    @PostMapping("/withDrawMoney")
    public ResponseEntity<BankAccountResponseDto> withdrawMoney(@RequestBody @Valid WithdrawalRequestDto withdrawalRequestDto)
    {
        BankAccountResponseDto responseDto = bankAccountService.withdraw(withdrawalRequestDto);

        return ResponseEntity.ok(responseDto);
    }


    @PostMapping("/transferMoney")
    public ResponseEntity<TransferResponseDto> transferMoney(@RequestBody @Valid TransferDtoRequest transferDtoRequest)
    {
        TransferResponseDto responseDto = bankAccountService.transferMoney(transferDtoRequest);

        return ResponseEntity.ok(responseDto);
    }




}
