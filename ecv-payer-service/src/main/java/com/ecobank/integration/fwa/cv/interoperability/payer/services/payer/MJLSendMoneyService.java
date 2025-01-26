package com.ecobank.integration.fwa.cv.interoperability.payer.services.payer;

import com.ecobank.integration.fwa.cv.interoperability.payer.clients.FCUBSClientReactive;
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
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.ConfirmTransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.TransferResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.fcubs.FCUBSErrorResponse;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;


@Service
@Slf4j
public class MJLSendMoneyService {

    @Autowired
    MojaloopClient client;

    @Autowired
    FCUBSClientReactive fcubsClientReactive;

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

    public Mono<ConfirmTransferResponse> confirmTransaction(FCCUBSTransferRequest request, String transId, boolean acceptStatus) throws Exception {
        log.info(request.toString());

        MJLSendMoneyTransferIdAcceptRequest mjlSendMoneyTransferIdAcceptRequest = new MJLSendMoneyTransferIdAcceptRequest(acceptStatus); //FCCUBSTransferRequest.transformTransaction(request.getAccountID(), refNo, affiliateCode, amount, affiliateCcy, transType);
        //transactionRepository.findTransactionByTransIdAndStatus(transId, "WAITING_FOR_QUOTE_ACCEPTANCE").subscribe(trans::set);
        IOSTransactions trans = transactionRepository.findTransactionByTransIdAndStatus(transId, "WAITING_FOR_QUOTE_ACCEPTANCE").block();
        //new IOSTransactions(null, transType, String.valueOf(amount.doubleValue()), from.getFspId(), to.getFspId(), narration, LocalDateTime.now(), homeTransactionId, "", "", "", "", "");
        IOSTransMapping transMapping = transactionMapRepository.findTransactionMapping(transId).block();

        String refNo = Utilities.genRefNumber();

        assert trans != null;
        FCCUBSTransferRequest fccubsTransferRequest = FCCUBSTransferRequest.transformTransaction(request.getAccount(), refNo, affiliateCode, BigDecimal.valueOf(Double.parseDouble(trans.getTransAmount())), affiliateCcy, affiliateCcy, transType);

        var fccResult = fcubsClientReactive.transfer(fccubsTransferRequest, tokenService.getFCCToken()).block();

        assert fccResult != null;
        if (fccResult.getValue0() != null && fccResult.getValue0().getHeaderResponse() != null && fccResult.getValue0().getHeaderResponse().getResponseCode().compareToIgnoreCase("000") == 0) {
            return client.confirmTransaction(mjlSendMoneyTransferIdAcceptRequest, transId).map(resp -> {
                if (resp.getValue0() != null && resp.getValue0().getCurrentState().compareTo("COMPLETED") == 0) {
                    trans.setTransId(resp.getValue0().getTransferId());
                    trans.setMjlCurrentState(resp.getValue0().getCurrentState());
                    trans.setHomeTransactionId(resp.getValue0().getHomeTransactionId());
                    trans.setMjlCurrentState(resp.getValue0().getCurrentState());
                    trans.setFlex_status("SUCCESSFUL");
                    trans.setCorrTransId(fccResult.getValue0().getEndToEndId());
                    assert transMapping != null;
                    //transMapping.setFlexId(response.getValue0().getTransferId());

                    //trans.setErrorMsg(response.getValue0().getHeaderResponse().getResponseMessage());
                    //trans.setRespCode(response.getValue0().getHeaderResponse().getResponseCode());
                    transactionRepository.save(trans).subscribe();
                    transactionMapRepository.save(transMapping).subscribe();
                    return buildSuccessResponse(resp.getValue0(), request);
                }
                if (resp.getValue1() != null) {
                    trans.setErrorMsg(resp.getValue1().getDetailedDescription());
                    //trans.setMjlCurrentState("REVERSED");
                    trans.setFlex_status("REVERSED");
                    transactionRepository.save(trans).subscribe();
                    assert transMapping != null;
                    transactionMapRepository.save(transMapping).subscribe();
                    try {
                        reverseTransaction(fccubsTransferRequest, transId);
                    } catch (ExecutionException | InterruptedException | URISyntaxException e) {
                        log.error(e.getMessage());
                        throw new RuntimeException(e);
                    }
                    return buildErrorConfirmTransferResponse(resp.getValue1(), request);
                }
                try {
                    reverseTransaction(fccubsTransferRequest, transId);
                } catch (ExecutionException | InterruptedException | URISyntaxException e) {
                    log.error(e.getMessage());
                    throw new RuntimeException(e);
                }
                return buildErrorConfirmTransferResponse(new MJLErrorResponse(), request);
            }).onErrorResume(err -> {
                log.error(err.getMessage());
                return Mono.error(err);
            });

        }

        if(fccResult.getValue1() != null){
            return Mono.just(buildErrorConfirmTransferResponse(fccResult.getValue1(), request));
        }

        return Mono.just(buildErrorConfirmTransferResponse(new MJLErrorResponse(), request));


        //return Mono.just(null);

        /*return client.confirmTransaction(mjlSendMoneyTransferIdAcceptRequest, transId).map( response -> {
            if (response.getValue0() != null){
                assert trans != null;
                trans.setTransId(response.getValue0().getTransferId());
                trans.setMjlCurrentState(response.getValue0().getCurrentState());
                trans.setHomeTransactionId(response.getValue0().getHomeTransactionId());
                trans.setMjlCurrentState(response.getValue0().getCurrentState());
                assert transMapping != null;
                //transMapping.setFlexId(response.getValue0().getTransferId());

                //trans.setErrorMsg(response.getValue0().getHeaderResponse().getResponseMessage());
                //trans.setRespCode(response.getValue0().getHeaderResponse().getResponseCode());
                transactionRepository.save(trans).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildSuccessResponse(response.getValue0(), request);
            }
            if(response.getValue1() != null){
                assert trans != null;
                trans.setErrorMsg(response.getValue1().getDetailedDescription());
                transactionRepository.save(trans).subscribe();
                assert transMapping != null;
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
        });*/
    }

    private void reverseTransaction(FCCUBSTransferRequest fccubsTransferRequest, String transId) throws ExecutionException, InterruptedException, URISyntaxException {

        fcubsClientReactive.reverse(fccubsTransferRequest, tokenService.getFCCToken()).block();
    }

    public Mono<ConfirmTransferResponse> sendTransaction(FCCUBSTransferRequest request, String transId) throws Exception {
        log.info(request.toString());

        Optional<FieldData> homeTranId;
        Optional<FieldData> toEntity;
        Optional<FieldData> fromEntity;


        if (request.getAccount().isEmpty()) {
            throw new BadRequestException("Receiver account is required");
        }
        if (request.getCcy().isEmpty()) {
            throw new BadRequestException("currency is required");
        }

        if (request.getAmount() == null || request.getAmount().intValue() <= 0) {
            throw new BadRequestException("Transfer amount is required");
        }

        //homeTranId = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "HOMETRANSACTIONID")).findFirst();

        toEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "TO")).findFirst();
        fromEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "FROM")).findFirst();


        BigDecimal amount = request.getAmount();

        String refNo = Utilities.genRefNumber();
        MJLSendMoneyTransferIdRequest mjlSendMoneyTransferIdRequest = new MJLSendMoneyTransferIdRequest(true, amount, null); //FCCUBSTransferRequest.transformTransaction(request.getAccountID(), refNo, affiliateCode, amount, affiliateCcy, transType);
        IOSTransactions trans = transactionRepository.findTransactionByTransIdAndStatus(transId, "WAITING_FOR_PARTY_ACCEPTANCE").block();
        //new IOSTransactions(null, transType, String.valueOf(amount.doubleValue()), from.getFspId(), to.getFspId(), narration, LocalDateTime.now(), homeTransactionId, "", "", "", "", "");
        assert trans != null;
        IOSTransMapping transMapping = new IOSTransMapping(null, trans.getHomeTransactionId(), "incoming", null, refNo, 1, LocalDateTime.now());


        return client.sendTransaction(mjlSendMoneyTransferIdRequest, transId).map(response -> {
            if (response.getValue0() != null) {
                trans.setTransId(response.getValue0().getTransferId());
                trans.setMjlCurrentState(response.getValue0().getCurrentState());
                trans.setHomeTransactionId(response.getValue0().getHomeTransactionId());
                trans.setMjlCurrentState(response.getValue0().getCurrentState());
                transMapping.setFlexId(response.getValue0().getTransferId());

                //trans.setErrorMsg(response.getValue0().getHeaderResponse().getResponseMessage());
                //trans.setRespCode(response.getValue0().getHeaderResponse().getResponseCode());
                transactionRepository.save(trans).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildSuccessResponse(response.getValue0(), request);
            }
            if (response.getValue1() != null) {
                trans.setErrorMsg(response.getValue1().getDetailedDescription());

                transactionRepository.save(trans).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildErrorConfirmTransferResponse(response.getValue1(), request);
            }
            return buildErrorConfirmTransferResponse(new MJLErrorResponse(), request);
        }).flatMap(resp -> {
            //trans.setCorrTransId(resp.getTransactionId());
            transactionRepository.save(trans);
            return Mono.just(resp);
        }).onErrorResume(err -> {
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }


    public Mono<PayeeInfoResponse> initiateTransaction(FCCUBSTransferRequest request) throws Exception {
        log.info(request.toString());

        //Optional<FieldData> homeTranId = Optional.empty();
        Optional<FieldData> toEntity = Optional.empty();
        Optional<FieldData> fromEntity = Optional.empty();
        Optional<FieldData> destBank = Optional.empty();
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


        //homeTranId = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "homeTransactionId")).findFirst();
        //transactionType = request.getType();

        toEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "TO")).findFirst();
        fromEntity = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "FROM")).findFirst();
        destBank = request.getFormDataValues().stream().filter(field -> Objects.equals(field.getFieldName().toUpperCase(), "DEST_BANK")).findFirst();


        BigDecimal amount = request.getAmount();

        String refNo = Utilities.genRefNumber();


        //assert homeTranId.orElse(null) != null;
        String homeTransactionId = UUID.randomUUID().toString(); //homeTranId.orElse(null).getFieldValue();
        assert toEntity.orElse(null) != null;
        String strToEntity = toEntity.orElse(null).getFieldValue();
        assert fromEntity.orElse(null) != null;
        String strFromEntity = fromEntity.orElse(null).getFieldValue();
        assert destBank.orElse(null) != null;
        String strDestBank = destBank.orElse(null).getFieldValue();

        //assert transactionType.orElse(null) != null;
        String transType = request.getType();

        Entity from = new Entity("MSISDN", strFromEntity, "CONSUMER", "ecb");  //new Gson().fromJson(strFromEntity, Entity.class);
        Entity to = new Entity("MSISDN", strToEntity, "CONSUMER", strDestBank);


        IOSDfsp iosDfsp = dsfpRepository.findDsfpByFspId(to.getFspId()).block();

        assert iosDfsp != null;
        to.setIdValue(iosDfsp.getPrefix() + to.getIdValue());
        to.setFspId(null);

        MJLSendMoneyRequest mjlSendMoneyRequest = new MJLSendMoneyRequest(homeTransactionId, from, to, "SEND", request.getCcy(), String.valueOf(amount.intValue()), transType, request.getNarration()); //FCCUBSTransferRequest.transformTransaction(request.getAccountID(), refNo, affiliateCode, amount, affiliateCcy, transType);
        IOSTransactions trans = new IOSTransactions(null, transType, String.valueOf(amount.doubleValue()), to.getFspId(), from.getFspId(), request.getNarration(), LocalDateTime.now(), homeTransactionId, "", "", "", "", "", request.getAccount(), "");
        IOSTransMapping transMapping = new IOSTransMapping(null, homeTransactionId, "outgoing", null, refNo, 1, LocalDateTime.now());


        return client.initiateTrans(mjlSendMoneyRequest).map(response -> {
            if (response.getValue0() != null) {
                trans.setTransId(response.getValue0().getTransferId());
                trans.setMjlCurrentState(response.getValue0().getCurrentState());
                trans.setHomeTransactionId(response.getValue0().getHomeTransactionId());
                trans.setSendingFspId(strDestBank);
                transMapping.setTransId(response.getValue0().getTransferId());


                transactionRepository.save(trans).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildSuccessResponse(response.getValue0(), request);
            }
            if (response.getValue1() != null) {
                trans.setErrorMsg(response.getValue1().getDetailedDescription());
                transactionRepository.save(trans).subscribe();
                transactionMapRepository.save(transMapping).subscribe();
                return buildErrorResponse(response.getValue1(), request);
            }
            return buildErrorResponse(new MJLErrorResponse(), request);
        }).flatMap(resp -> {
            //trans.setCorrTransId(resp.getTransactionId());
            transactionRepository.save(trans);
            return Mono.just(resp);
        }).onErrorResume(err -> {
            log.error(err.getMessage());
            return Mono.error(err);
        });
    }

    private ConfirmTransferResponse buildSuccessResponse(MJLSendMoneyTransferIdAcceptResponse response, FCCUBSTransferRequest request) {
        if (response != null) {
            var fields = new ArrayList<FieldData>();
            fields.add(new FieldData("transId", response.getTransferId(), "string"));
            fields.add(new FieldData("homeTransactionId", response.getHomeTransactionId(), "string"));
            return new ConfirmTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getResponseCode()), "SUCCESS"), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), response.getTransferId(), response.getTo().getFirstName(), response.getTo().getDisplayName(), response.getTo().getLastName(), fields);
        }
        return new ConfirmTransferResponse();

    }

    private PayeeInfoResponse buildSuccessResponse(MJLSendMoneyResponse response, FCCUBSTransferRequest request) {
        if (response != null) {
            var accountId = response.getTo().getExtensionList().stream().filter(field -> Objects.equals(field.get("key"), "accountId")).findFirst();
            var fields = new ArrayList<FieldData>();
            fields.add(new FieldData("accountId", accountId.get().get("value"), "string"));
            fields.add(new FieldData("homeTransactionId", response.getHomeTransactionId(), "string"));
            return new PayeeInfoResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getResponseCode()), "SUCCESS"), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), response.getTransferId(), response.getTo().getFirstName(), response.getTo().getDisplayName(), response.getTo().getLastName(), fields);
        }
        return new PayeeInfoResponse();
    }

    private TransferResponse buildSuccessResponse(MJLSendMoneyTransferIdResponse response, FCCUBSTransferRequest request) {
        if (response != null) {
            var accountId = response.getTo().getExtensionList().stream().filter(field -> Objects.equals(field.get("key"), "accountId")).findFirst();
            var fields = new ArrayList<FieldData>();
            fields.add(new FieldData("accountId", accountId.get().get("value"), "string"));
            fields.add(new FieldData("homeTransactionId", response.getHomeTransactionId(), "string"));
            return new TransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getResponseCode()), "SUCCESS"), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), response.getTransferId(), response.getTo().getFirstName(), response.getTo().getDisplayName(), response.getTo().getLastName(), fields);
        }
        return new TransferResponse();
    }

    private PayeeInfoResponse buildErrorResponse(MJLErrorResponse response, FCCUBSTransferRequest request) {
        if (response != null && request.getHeaderRequest() != null) {
            return new PayeeInfoResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getStatusCode()), response.getDetailedDescription()), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getStatusCode()), "", "", "", "", null);
        }
        return new PayeeInfoResponse();
    }

    private TransferResponse buildErrorTransferResponse(MJLErrorResponse response, FCCUBSTransferRequest request) {
        if (response != null && request.getHeaderRequest() != null) {
            return new TransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getStatusCode()), response.getDetailedDescription()), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getStatusCode()), "", "", "", "", null);
        }
        return new TransferResponse();
    }

    private ConfirmTransferResponse buildErrorConfirmTransferResponse(MJLErrorResponse response, FCCUBSTransferRequest request) {
        if (response != null && request.getHeaderRequest() != null) {
            return new ConfirmTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getStatusCode()), response.getDetailedDescription()), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getStatusCode()), "", "", "", "", null);
        }
        return new ConfirmTransferResponse();
    }

    private ConfirmTransferResponse buildErrorConfirmTransferResponse(FCUBSErrorResponse response, FCCUBSTransferRequest request) {
        if (response != null && request.getHeaderRequest() != null) {
            return new ConfirmTransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getResponseCode()), response.getErrorDescription()), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), "", "", "", "", null);
        }
        return new ConfirmTransferResponse();
    }

    private TransferResponse buildErrorResponse(FCUBSErrorResponse response, FCCUBSTransferRequest request) {
        if (response != null) {
            return new TransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getHeaderResponse().getResponseCode()), response.getErrorDescription()), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), "", "", "", "", null);
        }
        return new TransferResponse();
    }

    /*private TransferResponse buildErrorExceptionResponse(MJLErrorResponse response, FCCUBSTransferRequest request) {
        if(response != null){
            return new TransferResponse(new FCUBSHeaderResponse(request.getHeaderRequest().getRequestId(),
                    request.getHeaderRequest().getAffiliateCode(), String.valueOf(response.getResponseCode()), response.getDetailedDescription() ), request.getAmount(), request.getCcy(), transType, String.valueOf(response.getResponseCode()), "", "", "", "", null );
        }
        return new TransferResponse();
    }


    private TransferResponse buildErrorExceptionResponse(FCUBSErrorResponse response, FCCUBSTransferRequest request) {
        if(response != null){
            return new TransferResponse(new HeaderResponse(response.getHeaderResponse().getRequestId(), ResponseCodes.SYSTEM_INTERNAL_ERROR, "FAILURE"), request.getAmount(), request.getCcy(), request.getType(), "FAILURE", "" );
        }
        return new TransferResponse();
    }*/
}
