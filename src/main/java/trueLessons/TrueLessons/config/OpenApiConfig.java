package trueLessons.TrueLessons.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI learningPlatformOpenAPI() {
    return new OpenAPI()
            .info(new Info()
                    .title("TrueLessons API")
                    .description("Учебная платформа: курсы, модули, уроки, задания, тесты, записи на курс")
                    .version("1.0.0")
                    .contact(new Contact().name("TrueLessons")));
  }
}