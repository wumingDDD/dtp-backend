package com.dtp.backend;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DtyBackendApplicationTests {

    @Test
    void contextLoads() throws JsonProcessingException {
        String config= """
                {
                  "orderPool": {
                    "corePoolSize": 11,
                    "maximumPoolSize": 21,
                    "queueCapacity": 111
                  },
                  "paymentPool": {
                    "corePoolSize": 10,
                    "maximumPoolSize": 20,
                    "queueCapacity": 100
                  },
                  "userPool": {
                    "corePoolSize": 1,
                    "maximumPoolSize": 11,
                    "queueCapacity": 111
                  }
                }""";
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode jsonNode = objectMapper.readTree(config);
        JsonNode orderPool = jsonNode.get("orderPool");
        System.out.println(orderPool);
        //{"corePoolSize":11,"maximumPoolSize":21,"queueCapacity":111}

    }



}
