package com.example.techincaltest.controller;

import com.example.techincaltest.pojo.dto.CreateRefundRequest;
import com.example.techincaltest.pojo.dto.CreateRefundResponse;
import com.example.techincaltest.pojo.dto.CreateTransactionRequest;
import com.example.techincaltest.pojo.dto.CreateTransactionResponse;
import com.example.techincaltest.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.annotation.RequestScope;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public CreateTransactionResponse createTransaction(@RequestBody CreateTransactionRequest request) {
        UUID spaceId = UUID.fromString(request.getSpaceId());
        var amount = BigDecimal.valueOf(request.getAmount());

        var entity = transactionService.saveTransaction(spaceId, amount, request.getCurrency());

        return CreateTransactionResponse.builder()
                .transactionId(entity.getId().toString())
                .transactionStatus(entity.getStatus().name())
                .build();
    }

    @PostMapping("/refunds")
    public CreateRefundResponse createRefund(@RequestBody CreateRefundRequest createRefundRequest) throws Exception {
        UUID transactionId = UUID.fromString(createRefundRequest.getTransactionId());
        var amount = BigDecimal.valueOf(createRefundRequest.getAmount());

        var entity = transactionService.refund(transactionId, amount);

        return CreateRefundResponse.builder()
                .refundId(entity.getId().toString())
                .status(entity.getStatus().name())
                .build();
    }
}
