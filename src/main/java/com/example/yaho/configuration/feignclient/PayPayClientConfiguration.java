package com.example.yaho.configuration.feignclient;

import com.example.yaho.configuration.constants.ConstPayPay;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * PayPay OPA 연동용 Feign 헤더 설정.
 * 전역 적용을 막기 위해 @Configuration을 붙이지 않았다.
 * PayPay 클라이언트에서 @FeignClient(configuration = PayPayClientConfiguration.class)로만 연결할 것.
 */
@RequiredArgsConstructor
//@Configuration(proxyBeanMethods = false)
public class PayPayClientConfiguration {
    private static final String CONTENT_TYPE_JSON = "application/json;charset=UTF-8;";
    private static final String EMPTY = "empty";
    private static final String NONCE_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int NONCE_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ConstPayPay constPayPay;

    @Bean
    public RequestInterceptor payPayRequestInterceptor() {
        return template -> {
            boolean hasBody = template.body() != null && template.body().length > 0;

            // 서명 대상 값은 실제 전송되는 값과 같아야 한다
            String path = template.path() + template.queryLine();
            String method = template.method();
            String nonce = createNonce();
            String epoch = String.valueOf(System.currentTimeMillis() / 1000);
            String contentType = hasBody ? CONTENT_TYPE_JSON : EMPTY;
            String bodyHash = hasBody ? createBodyHash(contentType, template.body()) : EMPTY;

            String signature = createSignature(path, method, nonce, epoch, contentType, bodyHash);

            template.header("Authorization", "hmac OPA-Auth:" + String.join(":",
                    constPayPay.apiKey, signature, nonce, epoch, bodyHash));

            if (hasBody) {
                replaceHeader(template, "Content-Type", "application/json;charset=UTF-8");
            }
            if (constPayPay.merchantId != null && !constPayPay.merchantId.isBlank()) {
                template.header("X-ASSUME-MERCHANT", constPayPay.merchantId);
            }
        };
    }

    private String createNonce() {
        StringBuilder sb = new StringBuilder(NONCE_LENGTH);
        for (int i = 0; i < NONCE_LENGTH; i++) {
            sb.append(NONCE_CHARS.charAt(RANDOM.nextInt(NONCE_CHARS.length())));
        }
        return sb.toString();
    }

    // Base64(MD5(contentType + body))
    private String createBodyHash(String contentType, byte[] body) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(contentType.getBytes(StandardCharsets.UTF_8));
            md5.update(body);
            return Base64.getEncoder().encodeToString(md5.digest());
        } catch (Exception e) {
            throw new IllegalStateException("PayPay 요청 body 해시 생성에 실패했습니다.", e);
        }
    }

    // Base64(HMAC-SHA256(apiSecret, path\nmethod\nnonce\nepoch\ncontentType\nhash))
    private String createSignature(String path, String method, String nonce, String epoch,
                                   String contentType, String bodyHash) {
        try {
            String raw = String.join("\n", path, method, nonce, epoch, contentType, bodyHash);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(constPayPay.apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("PayPay 요청 서명 생성에 실패했습니다.", e);
        }
    }

    private void replaceHeader(RequestTemplate template, String name, String value) {
        template.removeHeader(name);
        template.header(name, value);
    }
}
