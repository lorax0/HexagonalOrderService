package com.franciszek.shop.adapter.in.web;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfiguration {

    @Bean
    OpenAPI openApi(ObjectProvider<BuildProperties> buildProperties) {
        String version = buildProperties.stream()
                .map(BuildProperties::getVersion)
                .findFirst()
                .orElse("dev");
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes(
                                ApiDocs.BASIC_AUTH,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")))
                .info(new Info()
                        .title("Hexagonal Order Service API")
                        .description("Product catalog, orders and delivery quotes. Changing the catalog "
                                + "requires the ADMIN role (HTTP Basic). Errors are RFC 9457 problem details.")
                        .version(version)
                        .license(new License()
                                .name("MIT")
                                .url("https://gitlab.com/lorax0/hexagonalorderservice/-/blob/main/LICENSE")));
    }
}
