package edu.asu.ser598.survey_rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;

import java.util.List;


@SpringBootApplication
public class SurveyRestApplication {

	public static void main(String[] args) {
		SpringApplication.run(SurveyRestApplication.class, args);
		System.out.println("\n===============================================");
		System.out.println("----------> SURVEY REST API STARTED  <-----------");
		System.out.println("----------> API DOCUMENTATION : http://localhost:8080/swagger-ui.html  <-----------");
		System.out.println("----------> API Base URL: http://localhost:8080/api/surveys  <-----------");
		System.out.println("\n===============================================");
	}

	@Bean
	public OpenAPI customOpenAPI(){
		return new OpenAPI()
			.info(new Info()
			.title("Survey Management REST API")
			.version("1.0.0")
			.description("REST API for managing surveys, survey items, and survey instances\n\n" +
                    "## Domain Model\n" +
                    "- **Survey Item**: Multiple-choice question (immutable once created)\n" +
                    "- **Survey**: Collection of 0-5 survey items with states: CREATED, COMPLETED, DELETED\n" +
                    "- **Survey Instance**: User attempt at a survey with states: CREATED, IN_PROGRESS, COMPLETED\n" +
                    "- **Survey Item Instance**: Answered question in a survey instance\n\n" +
                    "## Key Features\n" +
                    "- Full CRUD operations for surveys and items\n" +
                    "- State management for surveys and instances\n" +
                    "- HATEOAS-compliant responses with navigation links\n" +
                    "- Comprehensive error handling with proper HTTP status codes")
			.contact(new Contact()
				.name("SER421 - rzambre")
				.email("rzambre@asu.edu")
				))
		.servers(List.of(
				new Server()
				.url("http://localhost:8080")
				.description("Local Server")

			));


	}	

}
