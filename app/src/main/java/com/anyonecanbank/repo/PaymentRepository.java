package com.anyonecanbank.repo;
import com.anyonecanbank.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PaymentRepository extends JpaRepository<Payment,Long>{
 List<Payment> findAllByOrderByCreatedAtDesc();
 List<Payment> findBySourceAccountCustomerIdOrDestinationAccountCustomerIdOrderByCreatedAtDesc(Long sourceCustomerId,Long destinationCustomerId);
}
