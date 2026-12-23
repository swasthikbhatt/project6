package org.example.service;

import org.example.entity.Order;
import org.example.entity.PaymentAudit;
import org.example.repository.PaymentAuditRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentAuditService
{
    private final PaymentAuditRepository paymentAuditRepository;

    @Autowired
    public PaymentAuditService(PaymentAuditRepository paymentAuditRepository)
    {
        this.paymentAuditRepository = paymentAuditRepository;
    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.SERIALIZABLE, timeout = 5)
    public void audit(Order order)
    {
        PaymentAudit paymentAudit = new PaymentAudit(order.getAmount(), order.getId(), true);
        paymentAuditRepository.save(paymentAudit);
    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.SERIALIZABLE, timeout = 5)
    public void auditNew(Order order)
    {
        PaymentAudit paymentAudit = new PaymentAudit(order.getAmount(), order.getId(), true);
        paymentAuditRepository.save(paymentAudit);
        throw new RuntimeException("Something went wrong...");
    }

    // If caller transaction is not there then create own transaction/ consider your own transaction. (Till now same like REQUIRES)
    // If caller transaction is there then suspend/reject it create your own physical transaction.
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void auditRequiresNew(Order order)
    {
        PaymentAudit paymentAudit = new PaymentAudit(order.getAmount(), order.getId(), true);
        paymentAuditRepository.save(paymentAudit);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void auditRequiresNew1(Order order)
    {
        PaymentAudit paymentAudit = new PaymentAudit(order.getAmount(), order.getId(), true);
        paymentAuditRepository.save(paymentAudit);
        throw new RuntimeException("Some error occured..."); // auditRequiresNew1 transaction fails.
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    public void auditRequiresSupports(Order order)
    {
        PaymentAudit paymentAudit = new PaymentAudit(order.getAmount(), order.getId(), true);
        paymentAuditRepository.save(paymentAudit);
        throw new RuntimeException("Some error occured..."); // auditRequiresNew1 transaction fails.
    }

    /* MANDATORY
       If transaction of caller exists join the same physical transaction, just like REQUIRED & SUPPORTS
       If caller has no transaction then throw an exception.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void auditMandatory(Order order)
    {
        // throws exception as auditRequiresMandatory has MANDATORY and caller placeOrder9 has no transaction.
        PaymentAudit paymentAudit = new PaymentAudit(order.getAmount(), order.getId(), true);
        paymentAuditRepository.save(paymentAudit);
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void auditNotSupported(Order order)
    {
        PaymentAudit paymentAudit = new PaymentAudit(order.getAmount(), order.getId(), true);
        paymentAuditRepository.save(paymentAudit);
    }
}