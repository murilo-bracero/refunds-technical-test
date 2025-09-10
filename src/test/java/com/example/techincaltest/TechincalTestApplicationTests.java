package com.example.techincaltest;

import com.example.techincaltest.pojo.dto.CreateRefundRequest;
import com.example.techincaltest.pojo.dto.CreateRefundResponse;
import com.example.techincaltest.pojo.dto.CreateTransactionRequest;
import com.example.techincaltest.repository.MerchantAccountRepository;
import com.example.techincaltest.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TechincalTestApplicationTests {

    @Test
    void contextLoads() throws InterruptedException {
        var restTemplate = new RestTemplate();

        //given
        var req = CreateRefundRequest.builder()
                .amount(3.9)
                .transactionId("1f8e9ee3-c80b-4206-a786-24be4d7b8380")
                .build();

        // when
        int t = 14;
        try (ExecutorService executorService = Executors.newFixedThreadPool(t)) {

            for (int i = 1; i <= t; i++) {
                executorService.submit(() -> {
                    try {
                        restTemplate.postForEntity("http://localhost:8080/refunds", req, CreateRefundResponse.class);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
            }

            executorService.shutdown();
            var executionRes = executorService.awaitTermination(30, TimeUnit.SECONDS);
            assertTrue(executionRes);
        }
    }

}
