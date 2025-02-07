package com.ecobank.integration.fwa.cv.interoperability.payee.controllers;


import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.ResponseCodes;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.entities.IOSTransactions;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.request.PayeeInfoRequest;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.model.response.fcubs.common.HeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.DBService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.payee.PayeeInfoService;
import com.ecobank.integration.fwa.cv.interoperability.payee.services.payee.TransactionInfoService;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.ProducerTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@Slf4j
public class TransInfoController {

    @Autowired
    DBService dbService;

    @Autowired
    private ProducerTemplate producerTemplate;

    @Autowired
    private PayeeInfoService payeeInfoService;

    @Autowired
    private TransactionInfoService transactionInfoService;

    @Autowired
    private TokenService tokenService;

    @Value("${affiliate.code}")
    private String affiliateCode;

    @GetMapping(value = "/api/v1/payee/transactions/{transferId}", headers = {"Authorization"})
    public Mono<ResponseEntity<IOSTransactions>> Transactions(@PathVariable("transferId") String transferId, @RequestHeader(value = "Authorization") String jwtToken) throws Exception {

        if (Strings.isNullOrEmpty(transferId)) {
            return Mono.just(ResponseEntity.status(401).build());
        }

        var res = this.transactionInfoService.getTransactionByTransferId(transferId);
        return res.map(response -> {

            return ResponseEntity.ok().body(response);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            // Handle other exceptions
            return Mono.just(ResponseEntity.status(500).build());
        });
    }

    @GetMapping(value = "/api/v1/payee/transactions/{transferDate}", headers = {"Authorization"})
    public Flux<ResponseEntity<IOSTransactions>> TransactionsByDate(@PathVariable("transferDate") java.time.LocalDate transferDate, @RequestHeader(value = "Authorization") String jwtToken) throws Exception {

        if (transferDate == null) {
            return Flux.just(ResponseEntity.status(401).build());
        }

        var res = this.transactionInfoService.getTransactionsByTransferDate(transferDate);
        return res.map(response -> {

            return ResponseEntity.ok().body(response);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            // Handle other exceptions
            return Flux.just(ResponseEntity.status(500).build());
        });
    }

}
