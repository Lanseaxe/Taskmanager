package com.example.taskmanager;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.taskmanager.kafka.TaskEventDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:taskmanager-api;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"spring.kafka.admin.auto-create=false",
		"spring.kafka.listener.auto-startup=false",
		"application.security.jwt.secret=test-secret-that-is-long-enough-for-api-integration-tests"
})
@AutoConfigureMockMvc
class TaskmanagerApiIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private KafkaTemplate<String, TaskEventDto> kafkaTemplate;

	@Test
	void taskApiFlowWorks() throws Exception {
		String token = registerAndGetToken("api-user@example.com", "password123");

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(json("""
								{
								  "email": "api-user@example.com",
								  "password": "password123"
								}
								""")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token", notNullValue()))
				.andExpect(jsonPath("$.tokenType").value("Bearer"));

		MvcResult createResult = mockMvc.perform(post("/api/tasks")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(json("""
								{
								  "title": "Prepare release",
								  "description": "Check tests and publish build"
								}
								""")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id", notNullValue()))
				.andExpect(jsonPath("$.title").value("Prepare release"))
				.andExpect(jsonPath("$.description").value("Check tests and publish build"))
				.andExpect(jsonPath("$.status").value("TO_DO"))
				.andReturn();
		long taskId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

		mockMvc.perform(get("/api/tasks")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(taskId));

		mockMvc.perform(put("/api/tasks/{id}", taskId)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(json("""
								{
								  "title": "Prepare release candidate",
								  "description": "Run tests and build image",
								  "status": "DOING"
								}
								""")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Prepare release candidate"))
				.andExpect(jsonPath("$.description").value("Run tests and build image"))
				.andExpect(jsonPath("$.status").value("DOING"));

		mockMvc.perform(patch("/api/tasks/{id}/status", taskId)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(json("""
								{
								  "status": "DONE"
								}
								""")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("DONE"));

		mockMvc.perform(get("/api/tasks")
						.param("status", "DONE")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(taskId));

		mockMvc.perform(get("/api/audit-logs")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/tasks/{id}", taskId)
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isNoContent());

		mockMvc.perform(put("/api/tasks/{id}", taskId)
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content(json("""
								{
								  "title": "Deleted task",
								  "description": "Should not update",
								  "status": "TO_DO"
								}
								""")))
				.andExpect(status().isNotFound());
	}

	@Test
	void protectedEndpointsRequireAuthentication() throws Exception {
		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isUnauthorized());
	}

	private String registerAndGetToken(String email, String password) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "%s",
								  "password": "%s"
								}
								""".formatted(email, password)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.token", notNullValue()))
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andReturn();

		JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
		return response.get("token").asText();
	}

	private static String json(String value) {
		return value;
	}
}
