package com.ibank.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SCHEME = "bearerAuth";

    @Bean
    OpenAPI ibankOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("iBank - Banking & E-Money Management API")
                        .version("1.0.0")
                        .description("""
                                API REST do iBank: autenticacao JWT, contas, cartoes, transferencias com OTP, \
                                cambio, saque, recarga, contas a pagar, poupanca, beneficiarios, agencias, \
                                mensagens e relatorios.

                                **Como testar:** faca POST /api/v1/auth/login (usuario demo: john@ibank.com / Password@123), \
                                copie o accessToken e clique em *Authorize*.""")
                        .contact(new Contact().name("iBank Team").email("dev@ibank.local")))
                .components(new Components().addSecuritySchemes(SCHEME,
                        new SecurityScheme().name(SCHEME).type(SecurityScheme.Type.HTTP)
                                .scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME));
    }
}
