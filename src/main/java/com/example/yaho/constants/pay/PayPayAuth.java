
package com.example.yaho.constants.pay;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class PayPayAuth {

    private final PayPayProperties properties;

    public PayPayAuth(PayPayProperties properties) {
        this.properties = properties;
    }

    public String createAuthorizationHeader(
            String requestUrl,
            String httpMethod,
            String requestBody,
            String contentType
    ) {

        try {
            String nonce = generateNonce();
            String epoch = String.valueOf(System.currentTimeMillis() / 1000);

            boolean hasBody = requestBody != null && !requestBody.isEmpty();

            String hash;
            if (hasBody) {
                hash = generateBodyHash(requestBody, contentType);
            } else {
                hash = "empty";
                contentType = "empty";
            }

            String dataToSign = requestUrl + "\n"
                    + httpMethod + "\n"
                    + nonce + "\n"
                    + epoch + "\n"
                    + contentType + "\n"
                    + hash;

            String macData = generateHmac(dataToSign);

            return "hmac OPA-Auth:"
                    + properties.getApiKey() + ":"
                    + macData + ":"
                    + nonce + ":"
                    + epoch + ":"
                    + hash;

        } catch (Exception e) {
            throw new IllegalStateException("PayPay 인증 생성 실패", e);
        }
    }

    private String generateBodyHash(
            String requestBody,
            String contentType
    ) throws Exception {

        MessageDigest md5 = MessageDigest.getInstance("MD5");

        md5.update(contentType.getBytes(StandardCharsets.UTF_8));
        md5.update(requestBody.getBytes(StandardCharsets.UTF_8));

        return Base64.getEncoder().encodeToString(md5.digest());
    }

    private String generateHmac(String data) throws Exception {

        SecretKeySpec signingKey = new SecretKeySpec(
                properties.getApiSecret().getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(signingKey);

        byte[] rawHmac = mac.doFinal(
                data.getBytes(StandardCharsets.UTF_8)
        );

        return Base64.getEncoder().encodeToString(rawHmac);
    }

    private String generateNonce() {

        SecureRandom random = new SecureRandom();

        String characters = "abcdefghijklmnopqrstuvwxyz0123456789";

        StringBuilder nonce = new StringBuilder();

        for (int i = 0; i < 8; i++) {
            nonce.append(characters.charAt(random.nextInt(characters.length())));
        }

        return nonce.toString();
    }
}
