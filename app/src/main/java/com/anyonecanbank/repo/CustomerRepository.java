package com.anyonecanbank.repo;
import com.anyonecanbank.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CustomerRepository extends JpaRepository<Customer,Long>{boolean existsByEmailIgnoreCase(String email);}
