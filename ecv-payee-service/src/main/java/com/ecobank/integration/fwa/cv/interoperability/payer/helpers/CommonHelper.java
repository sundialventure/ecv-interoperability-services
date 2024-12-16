package com.ecobank.integration.fwa.cv.interoperability.payer.helpers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.digest.HmacAlgorithms;
import org.apache.commons.codec.digest.HmacUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Slf4j
public class CommonHelper {

    private static String hmacEncode(String apiKey, String partnerName, String affCode, String timestamp,
            String payload) {
        String signedValue = null;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(apiKey.getBytes(), "HmacSHA256");
            mac.init(keySpec);
            StringBuilder message = new StringBuilder().append(partnerName).append(affCode).append(timestamp)
                    .append(payload);
            log.info("the message is {}", message.toString());

            //
            byte[] messageBytes = mac.doFinal(message.toString().getBytes());
            signedValue =  Hex.encodeHexString(messageBytes);//genHmac(apiKey, message.toString()); //Hex.encodeHexString(messageBytes);
        } catch (Exception ex) {
            ex.printStackTrace();
            log.error(ex.getMessage(), ex);
        }
        log.info("signedValue {}", signedValue);
        return signedValue;
    }

    public static boolean isHmacValid(String apiKey, String partnerName, String affCode, String timestamp,
            String payload, String hmacSignature) {
        String signedValue = hmacEncode(apiKey, partnerName, affCode, timestamp, payload);
        return signedValue.equals(hmacSignature);
    }

    public static String genHmac(String key, String data) {
        try {
            return new HmacUtils(HmacAlgorithms.HMAC_SHA_256, key).hmacHex(data);

        } catch (Exception e) {
            log.error("Failed to calculate HMAC hash: " + e);
            return "";
        }
    }

    public static boolean isHmacValid(HttpServletRequest request, String payload, String hmacKey) {
        log.info("lets get the values for hmac..");
        String partnerName = request.getHeader("X-Partner-Name");
        log.info("partner {}", partnerName);
        String affiliateCode = request.getHeader("X-Affiliate-Code");
        log.info("affiliate code {}", affiliateCode);
        String hmacTimestamp = request.getHeader("X-HMAC-Timestamp");
        log.info("hmacTimestamp {}", hmacTimestamp);
        String hmacSignature = request.getHeader("X-HMAC-Signature");
        log.info("hmacSignature {}", hmacSignature);

        return isHmacValid(hmacKey, partnerName, affiliateCode, hmacTimestamp, payload, hmacSignature);
    }
}
