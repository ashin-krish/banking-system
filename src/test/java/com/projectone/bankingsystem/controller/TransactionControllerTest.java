package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.TransactionResponseDto;
import com.projectone.bankingsystem.enums.TransactionType;
import com.projectone.bankingsystem.exception.BankAccountNotFoundException;
import com.projectone.bankingsystem.exception.TransactionNotFoundException;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.eq;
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
    void getTransactionById_WhenTransactionDoesNotExist_ReturnsConflict() throws Exception
    {
        when(transactionService.getTransactionById(1L))
                .thenThrow(new TransactionNotFoundException("Transaction Not Found"));

        mockMvc.perform(get("/api/transaction/getTransactionById/id/1"))
                .andExpect(status().isConflict());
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


    @Test
     void getTransactionByAccountId_WhenSuccess_Returns_isOk() throws Exception
     {
         TransactionResponseDto responseDto = new TransactionResponseDto();
         TransactionResponseDto transactionResponseDto = new TransactionResponseDto();
         TransactionResponseDto transactionResponseDto1 = new TransactionResponseDto();

         List<TransactionResponseDto> responseDtos = List.of(responseDto,transactionResponseDto,transactionResponseDto1);

         when(transactionService.getTransactionsByAccountId(1L)).thenReturn(responseDtos);

         mockMvc.perform(get("/api/transaction/getTransactionsByAccountId/1"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$",hasSize(3)));

         verify(transactionService, times(1))
                 .getTransactionsByAccountId(1L);

     }

    @Test
    void getTransactionByAccountId_WhenAccountDoesNotExist_ReturnsNotFound() throws Exception
    {
        when(transactionService.getTransactionsByAccountId(1L))
                .thenThrow(new BankAccountNotFoundException("Bank Account Not Found"));

        mockMvc.perform(get("/api/transaction/getTransactionsByAccountId/1"))
                .andExpect(status().isNotFound());
    }

     @Test
    void getTransactionByType_WhenSuccess_Returns_IsOk() throws Exception
     {
         Pageable pageable = PageRequest.of(0,5);

         TransactionResponseDto responseDto = new TransactionResponseDto();
         responseDto.setTransactionType(TransactionType.WITHDRAWAL);
         TransactionResponseDto responseDto1 =  new TransactionResponseDto();
         TransactionResponseDto responseDto2 = new TransactionResponseDto();

         Page<TransactionResponseDto> responseDtos = new PageImpl<>(List.of(responseDto,responseDto1,responseDto2),pageable,3);

         when(transactionService.getTransactionByType(eq(TransactionType.WITHDRAWAL),any(Pageable.class))).thenReturn(responseDtos);

         mockMvc.perform(get("/api/transaction/getAllByTransactionType")
                         .param("transactionType","WITHDRAWAL"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.totalElements").value(3))
                 .andExpect(jsonPath("$.content[0].transactionType").value("WITHDRAWAL"));

     }

     @Test
     void getTransactionByType_WhenTypeIsInvalid_ReturnsBadRequest() throws Exception
     {
         mockMvc.perform(get("/api/transaction/getAllByTransactionType")
                         .param("transactionType", "NOT_A_TRANSACTION_TYPE"))
                 .andExpect(status().isBadRequest());

         verify(transactionService, never())
                 .getTransactionByType(any(TransactionType.class), any(Pageable.class));
     }

     @Test
     void getTransactionByType_WhenTypeIsMissing_ReturnsBadRequest() throws Exception
     {
         mockMvc.perform(get("/api/transaction/getAllByTransactionType"))
                 .andExpect(status().isBadRequest());

         verify(transactionService, never())
                 .getTransactionByType(any(TransactionType.class), any(Pageable.class));
     }


     @Test
    void getTransactionByTypeAndAccountId_WhenSuccess_Returns_IsOk() throws Exception
     {
         TransactionResponseDto responseDto = new TransactionResponseDto();
         TransactionResponseDto responseDto1 = new TransactionResponseDto();
         TransactionResponseDto responseDto2 = new TransactionResponseDto();

         Pageable pageable = PageRequest.of(0,5);

         Page<TransactionResponseDto> responseDtos = new PageImpl<>(List.of(responseDto,
                 responseDto1,responseDto2),pageable,3);


         when(transactionService.getTransactionByTypeAndAccountId(eq(1L), eq(TransactionType.DEPOSIT), any(Pageable.class))).thenReturn(responseDtos);

         mockMvc.perform(get("/api/transaction/getTransactionsByTypeAndAccountId/1")
                 .param("transactionType","DEPOSIT"))
                 .andExpect(status().isOk())
                 .andExpect(jsonPath("$.totalElements").value(3));



     }

     @Test
     void getTransactionByTypeAndAccountId_WhenAccountDoesNotExist_ReturnsNotFound() throws Exception
     {
         when(transactionService.getTransactionByTypeAndAccountId(
                 eq(1L), eq(TransactionType.DEPOSIT), any(Pageable.class)))
                 .thenThrow(new BankAccountNotFoundException("Bank Account Not Found"));

         mockMvc.perform(get("/api/transaction/getTransactionsByTypeAndAccountId/1")
                         .param("transactionType", "DEPOSIT"))
                 .andExpect(status().isNotFound());
     }

     @Test
     void getTransactionByTypeAndAccountId_WhenTypeIsInvalid_ReturnsBadRequest() throws Exception
     {
         mockMvc.perform(get("/api/transaction/getTransactionsByTypeAndAccountId/1")
                         .param("transactionType", "NOT_A_TRANSACTION_TYPE"))
                 .andExpect(status().isBadRequest());

         verify(transactionService, never())
                 .getTransactionByTypeAndAccountId(
                         eq(1L), any(TransactionType.class), any(Pageable.class));
     }

     @Test
     void getTransactionByTypeAndAccountId_WhenTypeIsMissing_ReturnsBadRequest() throws Exception
     {
         mockMvc.perform(get("/api/transaction/getTransactionsByTypeAndAccountId/1"))
                 .andExpect(status().isBadRequest());

         verify(transactionService, never())
                 .getTransactionByTypeAndAccountId(
                         eq(1L), any(TransactionType.class), any(Pageable.class));
     }




}
