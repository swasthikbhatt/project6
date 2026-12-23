package org.example.service;

import org.example.entity.Order;
import org.example.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService
{
    private final OrderRepository orderRepository;
    private final PaymentAuditService paymentAuditService;

    @Autowired
    public OrderService(OrderRepository orderRepository, PaymentAuditService paymentAuditService)
    {
        this.orderRepository = orderRepository;
        this.paymentAuditService = paymentAuditService;
    }

    // propagation = Propagation.REQUIRED is the default
    // If Caller has a transaction --> Joins it
    // If Caller has none --> Creates new
    // REQUIRED: one shared transaction. If audit() fails, the order rolls back too.
    @Transactional(propagation = Propagation.REQUIRED)
    public void placeOrder1(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.audit(order);
    }

    // Both placeOrder2 and audit will get Rollbacked.
    @Transactional(propagation = Propagation.REQUIRED)
    public void placeOrder2(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.audit(order);
        throw new RuntimeException("Some error occured...");
    }

    // Both placeOrder3 and auditNew will get Rollbacked.
    @Transactional(propagation = Propagation.REQUIRED)
    public void placeOrder3(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.auditNew(order);
    }

    /*
    Result: Order ✅ Audit ✅. Both are committed, and the client gets 200 OK with DONE.
    Why no rollback? The exception is thrown and caught inside placeOrder4(). It never leaves the method, so Spring's proxy never sees it and commits as usual.
    Flow
    The controller (no transaction) calls placeOrder4().
    REQUIRED creates a new transaction.
    The order is saved.
    audit() joins the same transaction, so its SERIALIZABLE and timeout = 5 are ignored.
    The exception is thrown and swallowed.
    placeOrder4() returns normally, so Spring commits.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public void placeOrder4(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.audit(order);
        try
        {
            throw new RuntimeException("Some error occured...");
        }
        catch (RuntimeException ex) {}
    }

    // Here in auditNew Exception comes, so Transaction of auditNew will rollback auditnew bcoz as we learn any runtime exception comes inside a transaction it wil roll back i.e. UnexpectedRollbackException so placeOrder will also get rollbacked.
    @Transactional(propagation = Propagation.REQUIRED)
    public void placeOrder5(Order order)
    {
        orderRepository.save(order);
        try
        {
            paymentAuditService.auditNew(order);
        }
        catch (RuntimeException ex) {}
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void placeOrder6(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.auditRequiresNew(order); // suspends placeOrder6 transaction, creates a own transaction and commit it.
        throw new RuntimeException("Some error occured..."); // placeOrder6 transaction fails.
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void placeOrder7(Order order)
    {
        orderRepository.save(order);
        try
        {
            paymentAuditService.auditRequiresNew1(order); // suspends placeOrder7 transaction, creates a own transaction and commit it. but inside it exception occurs but since caller handles it and caller transaction is independent, caller transaction commit passes.
        }
        catch (RuntimeException ex) {}
    }

    /* SUPPORTS
       If transaction of caller exists join the same physical transaction, just like REQUIRED
       If caller has no transaction then proceed without creating any transaction. then it will be like a normal method call.

       SUPPORTS is useful when a method works fine without a transaction, but should join the caller's if there is one.
       That usually means read-only methods.
     */
    public void placeOrder8(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.auditRequiresSupports(order);
    }

    /* MANDATORY
       If transaction of caller exists join the same physical transaction, just like REQUIRED & SUPPORTS
       If caller has no transaction then throw an exception.
     */
    public void placeOrder9(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.auditMandatory(order);
    }

    /* NOT_SUPPORTED ( I want to execute without exception )
       If caller has no transaction simply run it.
       If caller/parent has transaction it will throw exception.
     */
    public void placeOrder10(Order order)
    {
        orderRepository.save(order);
        paymentAuditService.auditNotSupported(order);
    }

    /* NESTED
    Parent has transaction, it will join it but create one safe point.
    Not exists -> Create own transaction (same as REQUIRED)

    Safe point is a DB concept,
    BEGIN
     operation1
     operation2
     SAVEPOINT sp1
       operation3
       operation4      <- fails
     ROLLBACK TO sp1   <- undoes only 3 and 4
   COMMIT              <- 1 and 2 are saved
     */
}