package com.softwaresapiens.collector.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(new Server().url("http://localhost:8080").description("Servidor de Desarrollo")))
                .info(new Info()
                        .title("Postman Collections Exporter API")
                        .description("""
                                API para exportar colecciones y environments de Postman desde una cuenta gratuita.
                                
                                ## Características principales:
                                - Exportación de colecciones individuales o en lote
                                - Exportación de environments con variables
                                - Listado de colecciones y environments disponibles
                                - Exportación completa del workspace
                                - Archivos JSON con nombres descriptivos
                                
                                ## Configuración requerida:
                                1. **API Key de Postman**: Configura tu API key en `application.properties`
                                2. **Ruta de exportación**: Los archivos se guardan en tu carpeta Downloads por defecto
                                
                                ## Cómo obtener tu API Key:
                                1. Ve a [Postman Web](https://web.postman.co/)
                                2. Settings → API keys → Generate API Key
                                3. Configura la key en `postman.api.key`
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Software Sapiens")
                                .email("support@softwaresapiens.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
