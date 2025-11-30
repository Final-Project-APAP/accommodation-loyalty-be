package apap.ti._5.accomodation_2306222771_be.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info()
                        .title("Accommodation API Documentation")
                        .description("Dokumentasi API untuk proyek Tugas Individu")
                        .version("1.0.0"));
    }
}
