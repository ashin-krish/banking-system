package com.projectone.bankingsystem.controller;

import com.projectone.bankingsystem.dto.CreateCustomerDto;
import com.projectone.bankingsystem.dto.CustomerResponseDto;
import com.projectone.bankingsystem.dto.CustomerUpdateDto;
import com.projectone.bankingsystem.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/customer")
public class CustomerController
{
   private final CustomerService customerService;

    CustomerController(CustomerService customerService)
    {
        this.customerService=customerService;
    }


    @PostMapping("/addCustomer")
    public ResponseEntity<CustomerResponseDto> addCustomer(@RequestBody @Valid CreateCustomerDto createCustomerDto)
    {
        CustomerResponseDto responseDto = customerService.addCustomer(createCustomerDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(responseDto);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<CustomerResponseDto> findCustomerById(@PathVariable Long id)
    {
        CustomerResponseDto responseDto = customerService.findCustomerById(id);

        return ResponseEntity.ok(responseDto);
    }

    @GetMapping("/getAll")
    public ResponseEntity<Page<CustomerResponseDto>> getAllCustomer(@PageableDefault(
            page = 0,
            size = 10,
            sort = "id",
            direction = Sort.Direction.ASC
    ) Pageable pageable)
    {
        Page<CustomerResponseDto> responseDtos = customerService.getAllCustomers(pageable);

        return ResponseEntity.ok(responseDtos);
    }

    @PutMapping("/updateCustomer/id/{id}")
    public ResponseEntity<CustomerResponseDto> customerUpdate(@PathVariable Long id,
                                                              @RequestBody  @Valid CustomerUpdateDto updateDto)
    {
        CustomerResponseDto responseDto = customerService.updateCustomer(id, updateDto);

        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/deactivate/id/{id}")
    public ResponseEntity<Void> deActivateCustomer(@PathVariable Long id)
    {
        customerService.deactivateCustomer(id);

        return ResponseEntity.noContent().build();
    }


}
