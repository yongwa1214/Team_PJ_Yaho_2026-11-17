package com.example.yaho.swagger.customizer;

import com.example.yaho.swagger.constants.SwaggerTags;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

// Swagger 화면의 태그 순서를 정한다. 로그인을 먼저 해야 하므로 회원을 맨 위에 두고 나머지는 가나다순이다.
// 화면은 문서의 tags 순서를 따르므로 application.yaml에 tags-sorter를 설정하면 이 순서가 무시된다.
@Component
public class TagOrderCustomizer implements GlobalOpenApiCustomizer {

    @Override
    public void customise(OpenAPI openApi) {
        if (openApi.getPaths() == null) {
            return;
        }
        // 현재 그룹(전체/유저/사장)에서 실제로 쓰는 태그만 넣는다.
        List<Tag> tags = openApi.getPaths().values().stream()
                .map(PathItem::readOperations)
                .flatMap(List::stream)
                .filter(operation -> operation.getTags() != null)
                .flatMap(operation -> operation.getTags().stream())
                .distinct()
                .sorted(Comparator.comparing((String name) -> !SwaggerTags.ACCOUNT_COMMON.equals(name))
                        .thenComparing(Comparator.naturalOrder()))
                .map(name -> new Tag().name(name))
                .toList();
        openApi.setTags(tags);
    }
}
