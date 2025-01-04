package com.ecobank.integration.fwa.cv.interoperability.payer.route;

import com.ecobank.integration.fwa.cv.interoperability.payer.exception.BadRequestException;
import com.ecobank.integration.fwa.cv.interoperability.payer.exception.UnAuthorizedException;
import com.ecobank.integration.fwa.cv.interoperability.payer.model.dto.HeaderResponseInfo;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.request.PayeeInfoRequest;

import com.ecobank.integration.fwa.cv.interoperability.payer.model.response.PayeeInfoResponse;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.BalanceEnquiryService;
import com.ecobank.integration.fwa.cv.interoperability.payer.services.payee.PayeeInfoService;

import com.ecobank.integration.fwa.cv.interoperability.payer.services.payee.TransferService;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.bean.validator.BeanValidationException;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

@Component
@Validated
public class JsonRoute extends RouteBuilder {



    @Override
    public void configure() throws Exception {

        onException(BeanValidationException.class).handled(true).process(new Processor() {

            @Override
            public void process(Exchange exchange) throws Exception {
                Throwable cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Throwable.class);

                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 400);
                exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, "application/json");
                var body = exchange.getIn().getBody();
                var request = body instanceof PayeeInfoRequest ? (PayeeInfoRequest) body : null;
                if (Objects.nonNull(request)) {
                    HeaderResponseInfo responseInfo = new HeaderResponseInfo();
                    PayeeInfoResponse payeeInfoResponse = new PayeeInfoResponse();
                    exchange.getMessage()
                            .setBody(payeeInfoResponse);
                }

            }
        });

        onException(BadRequestException.class).handled(true).process(new Processor() {

            @Override
            public void process(Exchange exchange) throws Exception {
                Throwable cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Throwable.class);
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 400);
                exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, "application/json");
                var body = exchange.getIn().getBody();

                var request = body instanceof PayeeInfoRequest ? (PayeeInfoRequest) body : null;
                if (Objects.nonNull(request)) {
                    HeaderResponseInfo responseInfo = new HeaderResponseInfo();
                    PayeeInfoResponse payeeInfoResponse = new PayeeInfoResponse();
                    exchange.getMessage()
                            .setBody(payeeInfoResponse);
                }

            }
        });

        onException(UnAuthorizedException.class).handled(true).process(new Processor() {

            @Override
            public void process(Exchange exchange) throws Exception {
                Throwable cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Throwable.class);
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 401);
                exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, "application/json");
                var body = exchange.getIn().getBody();
                var request = body instanceof PayeeInfoRequest ? (PayeeInfoRequest) body : null;
                if (Objects.nonNull(request)) {
                    HeaderResponseInfo responseInfo = new HeaderResponseInfo();
                    PayeeInfoResponse payeeInfoResponse = new PayeeInfoResponse();
                    exchange.getMessage()
                            .setBody(payeeInfoResponse);
                }

            }
        });

        onException(Exception.class).handled(true).process(new Processor() {

            @Override
            public void process(Exchange exchange) throws Exception {
                Throwable cause = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, Throwable.class);
                exchange.getMessage().setHeader(Exchange.HTTP_RESPONSE_CODE, 500);
                exchange.getMessage().setHeader(Exchange.CONTENT_TYPE, "application/json");
                var body = exchange.getIn().getBody();
                var request = body instanceof PayeeInfoRequest ? (PayeeInfoRequest) body : null;
                if (Objects.nonNull(request)) {
                    HeaderResponseInfo responseInfo = new HeaderResponseInfo();
                    PayeeInfoResponse payeeInfoResponse = new PayeeInfoResponse();
                    exchange.getMessage()
                            .setBody(payeeInfoResponse);
                }

            }
        });

        from("reactive-streams:retrieve_info")
                .log("Received message: ${body}")
                .bean(PayeeInfoService.class, "getPayeeInfo(${body})");

        from("direct:retrieve_info").log("Received body ${body}")
                .bean(PayeeInfoService.class, "getPayeeInfo(${body})");

        from("direct:transfer").log("Received body ${body}")
                .bean(TransferService.class, "receivePayment(${body})");

        from("direct:balance_inquiry").log("Received body ${body}")
                .bean(BalanceEnquiryService.class, "balanceEnquiry(${body})");
    }

}
