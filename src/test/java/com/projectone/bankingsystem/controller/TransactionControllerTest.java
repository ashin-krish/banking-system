package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.TransactionResponseDto;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
public class TransactionControllerTest
{
    @MockitoBean
    TransactionService transactionService;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void getTransactionById_WhenSuccess_Returns_isOk() throws Exception
    {
        TransactionResponseDto responseDto = new TransactionResponseDto();
        responseDto.setTransactionType(TransactionType.WITHDRAWAL);

        when(transactionService.getTransactionById(eq(1L))).thenReturn(responseDto);

        mockMvc.perform(get("/api/transaction/getTransactionById/id/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactionType").value("WITHDRAWAL"));

    }

    @Test
    void getAllTransaction_WhenSuccess_return_isOk() throws Exception
        {
            TransactionResponseDto transactionResponseDto = new TransactionResponseDto();
            transactionResponseDto.setAccountId(1L);
            TransactionResponseDto transactionResponseDto1 = new TransactionResponseDto();
            transactionResponseDto1.setAccountId(2L);
            TransactionResponseDto transactionResponseDto2 = new TransactionResponseDto();
            transactionResponseDto2.setAccountId(3L);

            Pageable pageable = PageRequest.of(0,5);

            Page<TransactionResponseDto> page = new PageImpl<>(List.of(transactionResponseDto1,transactionResponseDto2,transactionResponseDto),pageable,3);

            when(transactionService.getAllTransactions(any(Pageable.class))).thenReturn(page);

            mockMvc.perform(get("/api/transaction/getAllTransaction"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(3))
                    .andExpect(jsonPath("$.totalPages").value(1))
                    .andExpect(jsonPath("$.size").value(5));


        }




}
