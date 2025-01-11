package com.ecobank.integration.fwa.cv.interoperability.payer.services.payer;

import com.ecobank.integration.fwa.cv.interoperability.payer.clients.MojaloopClient;
import com.ecobank.integration.fwa.cv.interoperability.payer.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.FieldData;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSDfsp;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransMapping;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.entities.IOSTransactions;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.fcubs.FCCUBSTransferRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.Entity;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyTransferIdAcceptRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.mjl.MJLSendMoneyTransferIdRequest;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.FCUBSTransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLErrorResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.common.FCUBSHeaderResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLSendMoneyResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLSendMoneyTransferIdAcceptResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.mjl.MJLSendMoneyTransferIdResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.repository.DsfpRepository;
import com.ecobank.integration.fwa.cv.interoperability.payer.repository.TransactionMapRepository;
import com.ecobank.integration.fwa.cv.interoperability.payer.repository.TransactionRepository;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.TokenService;
import com.ecobank.integration.fwa.cv.interoperability.payer.utilities.Utilities;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class MJLSendMoneyService {

    @Autowired
    MojaloopClient client;

    @Autowired
    private TokenService tokenService;

    @Value("${affiliate.code}")
    private String affiliateCode;

    @Value("${affiliate.ccy}")
    private String affiliateCcy;

    @Value("${affiliate.tran.type}")
    private String transType;



    @Value("${affiliate.code")
    private String affiliate;

    @Autowired
    TransactionRepository transactionRepository;
    @Autowired
    TransactionMapRepository transactionMapRepository;

    @Autowired
    DsfpRepository dsfpRepository;

    public Mono<FCUBSTransferResponse> confirmTransaction( FCCUBSTransferRequest request, String transId, boolean acceptStatus) throws Exception {
        log.info(request.toString());

        Optional<FieldData> homeTranId;
        Optional<FieldData> toEntity;
        Optional<FieldData> fromEntity;
        Optional<FieldData> transactionType;

        if (request.getAccount().isEmpty()) {
            throw new BadRequestException("Receiver account is required");
        }
        if (request.getCcy().isEmpty()) {
            throw new BadRequestException("currency is required");
        }

        if (request.getAmount() == null || request.getAmount().intValue() <= 0) {
            throw new BadRequestException("Transfer amount is required");
        }

        homeTranId = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "homeTransactionId")).findFirst();
        transactionType = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "transactionType")).findFirst();

        toEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "to")).findFirst();
        fromEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "from")).findFirst();


        BigDecimal amount = request.getAmount();

        String refNo = Utilities.genRefNumber();


        assert homeTranId.orElse(null) != null;
        String homeTransactionId = homeTranId.orElse(null).getFieldValue();
        assert toEntity.orElse(null) != null;
        String strToEntity = toEntity.orElse(null).getFieldValue();
        assert fromEntity.orElse(null) != null;
        String strFromEntity = fromEntity.orElse(null).getFieldValue();

        assert transactionType.orElse(null) != null;
        String transType = transactionType.orElse(null).getFieldValue();

        Entity from = new Gson().fromJson(strFromEntity, Entity.class);
        Entity to = new Gson().fromJson(strToEntity, Entity.class);
        AtomicReference<IOSTransactions> trans = null;

        MJLSendMoneyTransferIdAcceptRequest mjlSendMoneyTransferIdAcceptRequest = new MJLSendMoneyTransferIdAcceptRequest(acceptStatus); //FCCUBSTransferRequest.transformTransaction(request.getAccountID(), refNo, affiliateCode, amount, affiliateCcy, transType);
        transactionRepository.findTransactionByTransIdAndStatus(transId, "WAITING_FOR_QUOTE_ACCEPTANCE").subscribe(trans::set);
        //new IOSTransactions(null, transType, String.valueOf(amount.doubleValue()), from.getFspId(), to.getFspId(), narration, LocalDateTime.now(), homeTransactionId, "", "", "", "", "");
        IOSTransMapping transMapping = new IOSTransMapping(null, homeTransactionId, "incoming", null, refNo, 1, LocalDateTime.now());


        return client.confirmTransaction(mjlSendMoneyTransferIdAcceptRequest, transId).map( response -> {
            if (response.getValue0() != null){
                trans.get().setCorrTransId(response.getValue0().getTransferId());
                trans.get().setMjlCurrentState(response.getValue0().getCurrentState());
                trans.get().setHomeTransactionId(response.getValue0().getHomeTransactionId());
                trans.get().setMjlCurrentState(response.getValue0().getCurrentState());
                transMapping.setFlexId(response.getValue0().getTransferId());

                //trans.setErrorMsg(response.getValue0().getHeaderResponse().getResponseMessage());
                //trans.setRespCode(response.getValue0().getHeaderResponse().getResponseCode());
                transactionRepository.save(trans.get()).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildSuccessResponse(response.getValue0(), request);
            }
            if(response.getValue1() != null){
                trans.get().setErrorMsg(response.getValue1().getDetailedDescription());
                transactionRepository.save(trans.get()).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildErrorResponse(response.getValue1(), request);
            }
            return buildErrorResponse(null, request);
        }).flatMap(resp->{
            //trans.setCorrTransId(resp.getTransactionId());
            transactionRepository.save(trans.get());
            return Mono.just(resp);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }



    public Mono<FCUBSTransferResponse> sendTransaction( FCCUBSTransferRequest request, String transId) throws Exception {
        log.info(request.toString());

        Optional<FieldData> homeTranId;
        Optional<FieldData> toEntity;
        Optional<FieldData> fromEntity;
        Optional<FieldData> transactionType;

        if (request.getAccount().isEmpty()) {
            throw new BadRequestException("Receiver account is required");
        }
        if (request.getCcy().isEmpty()) {
            throw new BadRequestException("currency is required");
        }

        if (request.getAmount() == null || request.getAmount().intValue() <= 0) {
            throw new BadRequestException("Transfer amount is required");
        }

        homeTranId = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "homeTransactionId")).findFirst();
        transactionType = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "transactionType")).findFirst();

        toEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "to")).findFirst();
        fromEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "from")).findFirst();


        BigDecimal amount = request.getAmount();

        String refNo = Utilities.genRefNumber();


        assert homeTranId.orElse(null) != null;
        String homeTransactionId = homeTranId.orElse(null).getFieldValue();
        assert toEntity.orElse(null) != null;
        String strToEntity = toEntity.orElse(null).getFieldValue();
        assert fromEntity.orElse(null) != null;
        String strFromEntity = fromEntity.orElse(null).getFieldValue();

        assert transactionType.orElse(null) != null;
        String transType = transactionType.orElse(null).getFieldValue();

        Entity from = new Gson().fromJson(strFromEntity, Entity.class);
        Entity to = new Gson().fromJson(strToEntity, Entity.class);
        AtomicReference<IOSTransactions> trans = null;

        MJLSendMoneyTransferIdRequest mjlSendMoneyTransferIdRequest = new MJLSendMoneyTransferIdRequest(true, amount, null); //FCCUBSTransferRequest.transformTransaction(request.getAccountID(), refNo, affiliateCode, amount, affiliateCcy, transType);
        transactionRepository.findTransactionByTransIdAndStatus(transId, "WAITING_FOR_PARTY_ACCEPTANCE").subscribe(trans::set);
                //new IOSTransactions(null, transType, String.valueOf(amount.doubleValue()), from.getFspId(), to.getFspId(), narration, LocalDateTime.now(), homeTransactionId, "", "", "", "", "");
        IOSTransMapping transMapping = new IOSTransMapping(null, homeTransactionId, "incoming", null, refNo, 1, LocalDateTime.now());


        return client.sendTransaction(mjlSendMoneyTransferIdRequest, transId).map( response -> {
            if (response.getValue0() != null){
                trans.get().setCorrTransId(response.getValue0().getTransferId());
                trans.get().setMjlCurrentState(response.getValue0().getCurrentState());
                trans.get().setHomeTransactionId(response.getValue0().getHomeTransactionId());
                trans.get().setMjlCurrentState(response.getValue0().getCurrentState());
                transMapping.setFlexId(response.getValue0().getTransferId());

                //trans.setErrorMsg(response.getValue0().getHeaderResponse().getResponseMessage());
                //trans.setRespCode(response.getValue0().getHeaderResponse().getResponseCode());
                transactionRepository.save(trans.get()).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildSuccessResponse(response.getValue0(), request);
            }
            if(response.getValue1() != null){
                trans.get().setErrorMsg(response.getValue1().getDetailedDescription());
                transactionRepository.save(trans.get()).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildErrorResponse(response.getValue1(), request);
            }
            return buildErrorResponse(null, request);
        }).flatMap(resp->{
            //trans.setCorrTransId(resp.getTransactionId());
            transactionRepository.save(trans.get());
            return Mono.just(resp);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }



    public Mono<FCUBSTransferResponse> initiateTransaction( FCCUBSTransferRequest request) throws Exception {
        log.info(request.toString());

        Optional<FieldData> homeTranId = Optional.empty();
        Optional<FieldData> toEntity = Optional.empty();
        Optional<FieldData> fromEntity = Optional.empty();
        Optional<FieldData> transactionType = Optional.empty();

        if (request.getAccount().isEmpty()) {
            throw new BadRequestException("Receiver account is required");
        }
        if (request.getCcy().isEmpty()) {
            throw new BadRequestException("currency is required");
        }

        if (request.getAmount() == null || request.getAmount().intValue() <= 0) {
            throw new BadRequestException("Transfer amount is required");
        }

        homeTranId = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "homeTransactionId")).findFirst();
        transactionType = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "transactionType")).findFirst();

        toEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "to")).findFirst();
        fromEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "from")).findFirst();



        BigDecimal amount = request.getAmount();

        String refNo = Utilities.genRefNumber();


        assert homeTranId.orElse(null) != null;
        String homeTransactionId = homeTranId.orElse(null).getFieldValue();
        assert toEntity.orElse(null) != null;
        String strToEntity = toEntity.orElse(null).getFieldValue();
        assert fromEntity.orElse(null) != null;
        String strFromEntity = fromEntity.orElse(null).getFieldValue();

        assert transactionType.orElse(null) != null;
        String transType = transactionType.orElse(null).getFieldValue();

        Entity from = new Gson().fromJson(strFromEntity, Entity.class);
        Entity to = new Gson().fromJson(strToEntity, Entity.class);

        AtomicReference<IOSDfsp> iosDfsp = null;

        dsfpRepository.findDsfpByName(to.getFspId()).subscribe(iosDfsp::set);

        to.setIdValue(iosDfsp.get().getPrefix()+to.getIdValue());

        MJLSendMoneyRequest mjlSendMoneyRequest = new MJLSendMoneyRequest(homeTransactionId, from, to, request.getType(), request.getCcy(), String.valueOf(amount.doubleValue()), transType, request.getNarration()); //FCCUBSTransferRequest.transformTransaction(request.getAccountID(), refNo, affiliateCode, amount, affiliateCcy, transType);
        IOSTransactions trans = new IOSTransactions(null, transType, String.valueOf(amount.doubleValue()), from.getFspId(), to.getFspId(), request.getNarration(), LocalDateTime.now(), homeTransactionId, "", "", "", "", "");
        IOSTransMapping transMapping = new IOSTransMapping(null, homeTransactionId, "incoming", null, refNo, 1, LocalDateTime.now());


        return client.initiateTrans(mjlSendMoneyRequest).map( response -> {
            if (response.getValue0() != null){
                trans.setCorrTransId(response.getValue0().getTransferId());
                trans.setMjlCurrentState(response.getValue0().getCurrentState());
                trans.setHomeTransactionId(response.getValue0().getHomeTransactionId());
                transMapping.setFlexId(response.getValue0().getTransferId());

                transactionRepository.save(trans).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildSuccessResponse(response.getValue0(), request);
            }
            if(response.getValue1() != null){
                trans.setErrorMsg(response.getValue1().getDetailedDescription());
                transactionRepository.save(trans).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildErrorResponse(response.getValue1(), request);
            }
            return buildErrorResponse(null, request);
        }).flatMap(resp->{
            //trans.setCorrTransId(resp.getTransactionId());
            transactionRepository.save(trans);
            return Mono.just(resp);
        }).onErrorResume(err ->{
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }

    private FCUBSTransferResponse buildSuccessResponse(MJLSendMoneyTransferIdAcceptResponse response, FCCUBSTransferRequest request) {
        if(response != null ){
            return new FCUBSTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    affiliate, String.valueOf(response.getResponseCode()), response.getResponseMessage() ), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), response.getTransferId() );
        }
        return new FCUBSTransferResponse();

    }

    private FCUBSTransferResponse buildSuccessResponse(MJLSendMoneyResponse response, FCCUBSTransferRequest request) {
        if(response != null ){
            return new FCUBSTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    affiliate, String.valueOf(response.getResponseCode()), response.getResponseMessage() ), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), response.getTransferId() );
        }
        return new FCUBSTransferResponse();
    }

    private FCUBSTransferResponse buildSuccessResponse(MJLSendMoneyTransferIdResponse response, FCCUBSTransferRequest request) {
        if(response != null ){
            return new FCUBSTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    affiliate, String.valueOf(response.getResponseCode()), response.getResponseMessage() ), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), response.getTransferId() );
        }
        return new FCUBSTransferResponse();
    }

    private FCUBSTransferResponse buildErrorResponse(MJLErrorResponse response, FCCUBSTransferRequest request) {
        if(response != null){
            return new FCUBSTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    affiliate, String.valueOf(response.getResponseCode()), response.getErrorDescription() ), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), "" );
        }
        return new FCUBSTransferResponse();
    }

    private FCUBSTransferResponse buildErrorExceptionResponse(MJLErrorResponse response, FCCUBSTransferRequest request) {
        if(response != null){
            return new FCUBSTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    affiliate, String.valueOf(response.getResponseCode()), response.getErrorDescription() ), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), "" );
        }
        return new FCUBSTransferResponse();
    }

}
