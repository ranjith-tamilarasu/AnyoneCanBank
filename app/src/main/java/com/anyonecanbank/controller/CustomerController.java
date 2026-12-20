package com.anyonecanbank.controller;
import com.anyonecanbank.dto.ApiDtos.*;
import com.anyonecanbank.model.Customer;
import com.anyonecanbank.repo.CustomerRepository;
import com.anyonecanbank.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/customers")
public class CustomerController {
 private final CustomerRepository repo;private final BankingService service;
 public CustomerController(CustomerRepository r,BankingService s){repo=r;service=s;}
 @GetMapping public List<Customer> all(){return repo.findAll();}
 @GetMapping("/{id}") public Customer one(@PathVariable Long id){return repo.findById(id).orElseThrow();}
 @PostMapping public Customer create(@Valid @RequestBody CustomerRequest r,Authentication a){return service.createCustomer(r,a.getName());}
 @PutMapping("/{id}") public Customer update(@PathVariable Long id,@Valid @RequestBody CustomerUpdate r,Authentication a){return service.updateCustomer(id,r,a.getName());}
 @DeleteMapping("/{id}") public void delete(@PathVariable Long id,Authentication a){service.deleteCustomer(id,a.getName());}
}
