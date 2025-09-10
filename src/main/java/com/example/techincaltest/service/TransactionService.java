package com.example.techincaltest.service;

import com.example.techincaltest.pojo.dto.CreateTransactionRequest;
import com.example.techincaltest.pojo.entity.Refund;
import com.example.techincaltest.pojo.entity.Space;
import com.example.techincaltest.pojo.entity.Transaction;
import com.example.techincaltest.repository.MerchantAccountRepository;
import com.example.techincaltest.repository.RefundRepository;
import com.example.techincaltest.repository.SpaceRepository;
import com.example.techincaltest.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionService {

    private final SpaceRepository spaceRepository;

    private final TransactionRepository transactionRepository;

    private final MerchantAccountRepository merchantAccountRepository;

    private final RefundRepository refundRepository;

    @Transactional
    public Transaction saveTransaction(UUID spaceId, BigDecimal amount, String currency) {
        Space space = spaceRepository.findById(spaceId).orElseThrow();

        var transaction = Transaction.builder()
                .amount(amount)
                .space(space)
                .currency(currency)
                .status(Transaction.TransactionStatus.COMPLETED)
                .build();

        return transactionRepository.save(transaction);
    }

    @Transactional(Transactional.TxType.REQUIRED)
    public Refund refund(UUID transactionId, BigDecimal amount) throws Exception {
        var transaction = transactionRepository.findById(transactionId).orElseThrow();

        var me = merchantAccountRepository.findByIdForUpdate(transaction.getSpace().getMerchantAccount().getId()).orElseThrow();

        Thread.sleep(3000);

        if(!transaction.getStatus().equals(Transaction.TransactionStatus.COMPLETED)) {
            throw new Exception("invalid transaction");
        }

        var refunds = refundRepository.findRefundsByTransactionId(transactionId);

        BigDecimal sum = amount;

        for(Refund refundMade : refunds) {
            sum = sum.add(refundMade.getAmount());
        }

        if(sum.compareTo(transaction.getAmount()) > 0) {
            throw new Exception("Value exceeds transaction amount");
        }

        var refund = Refund.builder()
                .amount(amount)
                .transaction(transaction)
                .build();

        if(me.getSettledAmount().compareTo(amount) >= 0) {
            me.setSettledAmount(me.getSettledAmount().subtract(amount));
            refund.setStatus(Refund.RefundStatus.COMPLETED);
        } else {
            refund.setStatus(Refund.RefundStatus.AUTHORISED);
        }

        return refundRepository.save(refund);
    }
}
