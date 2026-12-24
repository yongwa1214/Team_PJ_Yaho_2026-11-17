package com.example.yaho.swagger.customizer;

import com.example.yaho.swagger.annotation.ApiErrors;

import com.example.yaho.configuration.exception.ErrorCode;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

// @ApiErrors를 읽어 Swagger 에러 응답과 예시를 만든다.
@Component
public class ApiErrorsCustomizer implements GlobalOperationCustomizer {

    @Override
    public Operation customize(Operation operation, HandlerMethod handlerMethod) {
        ApiErrors errors = AnnotatedElementUtils.findMergedAnnotation(handlerMethod.getMethod(), ApiErrors.class);
        if (errors == null) {
            return operation;
        }

        // 상태 코드 -> (예시 이름 -> 메시지)
        Map<Integer, Map<String, String>> messagesByStatus = new TreeMap<>();
        for (ErrorCode code : errors.value()) {
            messagesByStatus.computeIfAbsent(code.getStatus().value(), ignored -> new LinkedHashMap<>())
                    .put(code.name(), code.getMessage());
        }
        for (String message : errors.badRequest()) {
            messagesByStatus.computeIfAbsent(HttpStatus.BAD_REQUEST.value(), ignored -> new LinkedHashMap<>())
                    .put(message, message);
        }

        messagesByStatus.forEach((status, messages) ->
                operation.getResponses().addApiResponse(String.valueOf(status), toResponse(messages)));
        for (int status : errors.emptyBody()) {
            operation.getResponses().addApiResponse(String.valueOf(status), new ApiResponse()
                    .description(HttpStatus.valueOf(status).getReasonPhrase() + " (응답 본문 없음)"));
        }
        return operation;
    }

    private ApiResponse toResponse(Map<String, String> messages) {
        MediaType mediaType = new MediaType().schema(errorSchema());
        messages.forEach((name, message) ->
                mediaType.addExamples(name, new Example().summary(message).value(Map.of("message", message))));
        return new ApiResponse()
                .description(String.join("<br>", messages.values()))
                .content(new Content().addMediaType(org.springframework.http.MediaType.APPLICATION_JSON_VALUE, mediaType));
    }

    // ErrorResponse와 같은 모양. OpenAPI 3.0은 type, 3.1은 types를 읽으므로 둘 다 넣는다.
    private Schema<?> errorSchema() {
        Schema<?> message = new Schema<>().type("string").description("에러 메시지");
        message.addType("string");
        Schema<?> schema = new Schema<>().type("object").addProperty("message", message);
        schema.addType("object");
        return schema;
    }
}
