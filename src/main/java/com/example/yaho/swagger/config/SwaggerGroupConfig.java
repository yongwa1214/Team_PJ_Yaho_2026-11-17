package com.example.yaho.swagger.config;

import com.example.yaho.swagger.constants.SwaggerTags;

import io.swagger.v3.oas.annotations.Operation;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;

import java.lang.reflect.Method;
import java.util.Arrays;

// Swagger 화면 오른쪽 위에서 전체 / 유저 / 사장 API를 골라 볼 수 있게 한다. 공통 API는 양쪽에 모두 보인다.
@Configuration
public class SwaggerGroupConfig {

    private static final String BASE_PACKAGE = "com.example.yaho.application";

    @Bean
    public GroupedOpenApi allApi() {
        return GroupedOpenApi.builder()
                .group("all")
                .displayName("전체")
                .packagesToScan(BASE_PACKAGE)
                .build();
    }

    @Bean
    public GroupedOpenApi userApi() {
        return roleApi("user", "유저", SwaggerTags.USER_SUFFIX);
    }

    @Bean
    public GroupedOpenApi ownerApi() {
        return roleApi("owner", "사장", SwaggerTags.OWNER_SUFFIX);
    }

    private GroupedOpenApi roleApi(String group, String displayName, String roleSuffix) {
        return GroupedOpenApi.builder()
                .group(group)
                .displayName(displayName)
                .packagesToScan(BASE_PACKAGE)
                .addOpenApiMethodFilter(method -> hasTag(method, roleSuffix)
                        || hasTag(method, SwaggerTags.COMMON_SUFFIX))
                .build();
    }

    private boolean hasTag(Method method, String suffix) {
        Operation operation = AnnotatedElementUtils.findMergedAnnotation(method, Operation.class);
        return operation != null && Arrays.stream(operation.tags()).anyMatch(tag -> tag.endsWith(suffix));
    }
}
