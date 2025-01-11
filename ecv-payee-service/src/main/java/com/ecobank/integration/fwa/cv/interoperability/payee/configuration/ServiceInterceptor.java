package com.ecobank.integration.fwa.cv.interoperability.payee.configuration;

import com.ecobank.integration.fwa.cv.interoperability.payee.services.AuthenticateService;
import com.google.common.base.Charsets;
import com.google.common.hash.Hashing;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.CacheControl;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.stream.Collectors;


import io.prometheus.client.Counter;
import io.prometheus.client.Gauge;
import io.prometheus.client.Histogram;

@Component
@Slf4j
public class ServiceInterceptor implements HandlerInterceptor {

        private final Counter requestCounter = Counter.build().name("requests_total").help("Total number of requests.")
                .labelNames("path").register();
        private final Gauge lastRequestTimestamp = Gauge.build().name("last_request_timestamp")
                .help("unix time of the last request").labelNames("path").register();
        private final Histogram requestDurationHistogram = Histogram.build().name("request_duration_histogram")
                .help("Request duration in seconds").labelNames("path")
                .buckets(0.001, 0.002, 0.003, 0.004, 0.005, 0.006, 0.007, 0.008, 0.009).register();

        @Autowired
        private AuthenticateService authenticateService;
        @Autowired
        private Environment env;

        @Override
        public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                        Exception ex)
                        throws Exception {
                log.info("After Completion");
        }

        @Override
        public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                        ModelAndView modelAndView) throws Exception {
                log.info("Post handler");
                HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
        }

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
                        throws Exception {



                if (request.getRequestURI().contains("authenticate") || request.getRequestURI().contains("swagger")
                                || request.getRequestURI().contains("metrics")
                                || request.getRequestURI().contains("api-docs")) {
                                setOtherHeaders(response);
                        return HandlerInterceptor.super.preHandle(request, response, handler);
                }

                // lets validate the token
                String token = request.getHeader("Authorization");
                if (token == null || token.isEmpty()) {
                        //AuthFailedResponse authFailedResponse = new AuthFailedResponse("E03", "Expired token or not authorized");
                        //response.setHeader(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8" );
                        //response.getOutputStream().write(new Gson().toJson(authFailedResponse).getBytes( StandardCharsets.UTF_8 ));
                        setOtherHeaders(response);
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        //response.flushBuffer();
                        return false;
                }
                String requestBody = "";
                if ("POST".equalsIgnoreCase(request.getMethod()) && !request.getRequestURI().contains("error") && this.authenticateService.getUserIdFromJWT(token) == null)
                {       try {
                                requestBody = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
                        }catch (Exception ex) {
                                ex.printStackTrace();
                        }

                }

                var userId = this.authenticateService.getUserIdFromJWT(token);
                if (userId == null) {
                        /*if(!requestBody.isEmpty()) {
                                JsonGetBillDetailRequest responsePayload = new Gson().fromJson(requestBody, JsonGetBillDetailRequest.class);
                                response.setHeader(HttpHeaders.CONTENT_TYPE, "application/json; charset=UTF-8" );
                                setOtherHeaders(response);
                                response.getOutputStream().write(new Gson().toJson(buildErrorResponse(responsePayload)).getBytes( StandardCharsets.UTF_8 ));
                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                                response.flushBuffer();
                        }
                        //AuthFailedResponse authFailedResponse = new AuthFailedResponse(ResponseCodes.INVALID_TOKEN, "Expired token or not authorized");
*/
                        return false;
                }

                //
                // lets validate the hmac
                // if(!validateHmac(request.getHeader("HmacToken"))) {
                //         response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                //         return false;
                // }

                //histogramRequestTimer.observeDuration();
                return HandlerInterceptor.super.preHandle(request, response, handler);
        }

        private boolean validateHmac(String requestHMac) throws Exception {
                String valueToDigest = "";

                String gHmac = Hashing.hmacSha256(env.getProperty("hmac.key").getBytes())
                                .newHasher()
                                .putString(valueToDigest, Charsets.UTF_8)
                                .hash()
                                .toString();

                return gHmac.equals(requestHMac);
        }

        private void setOtherHeaders(HttpServletResponse response){
                response.setHeader("Cache-Control", CacheControl.noStore().mustRevalidate().getHeaderValue());
                response.setHeader("Pragma", "no-cache");
                response.setHeader("Content-Type", "application/json");
                response.setHeader("Strict-Transport-Security", "max-age=31622400; includeSubDomains");
                response.setHeader("X-Content-Type-Options", "nosniff");
                response.setHeader("Access-Control-Allow-Methods", "POST");
                response.setHeader("X-XSS-Protection", "1; mode=block");
                response.setHeader("X-Frame-Options", "SAMEORIGIN");
        }

//        private JsonGetBillDetailResponse buildErrorResponse(JsonGetBillDetailRequest request) {
//                JsonGetBillDetailResponse jsonGetBillDetailResponse =  new JsonGetBillDetailResponse();
//                HeaderResponseInfo header = new HeaderResponseInfo();
//                jsonGetBillDetailResponse.setBillType(request.getBillType());
//                jsonGetBillDetailResponse.setBillRefNo(request.getBillRefNo());
//                jsonGetBillDetailResponse.setCustomerName(null);
//                jsonGetBillDetailResponse.setAmount(BigDecimal.valueOf(0.00));
//                jsonGetBillDetailResponse.setTotalDRAmount(BigDecimal.valueOf(0.00));
//                jsonGetBillDetailResponse.setTotalCharge(BigDecimal.valueOf(0.00));
//                jsonGetBillDetailResponse.setPaymentDescription(null);
//
//                header.setResponseMessage("Invalid Token");
//                header.setResponseCode(ResponseCodes.INVALID_TOKEN);
//                header.setAffiliateCode(request.getHeaderRequest().getAffiliateCode());
//                header.setRequestId(request.getHeaderRequest().getRequestId());
//                header.setBillerCode(request.getHeaderRequest().getBillerCode());
//                jsonGetBillDetailResponse.setHeaderResponse(header);
//                return jsonGetBillDetailResponse;
//        }

}
