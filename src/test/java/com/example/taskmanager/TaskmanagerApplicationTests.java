package com.example.taskmanager;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.example.taskmanager.config.JacksonConfig;
import com.example.taskmanager.kafka.TaskEventDto;
import com.example.taskmanager.kafka.TaskEventType;
import com.example.taskmanager.task.TaskStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class TaskmanagerApplicationTests {

	@Test
	void applicationClassExists() {
		assertNotNull(new TaskmanagerApplication());
	}

	@Test
	void objectMapperSerializesTaskEventsWithJavaTime() throws Exception {
		ObjectMapper objectMapper = new JacksonConfig().objectMapper();
		TaskEventDto event = TaskEventDto.builder()
				.taskId(1L)
				.eventType(TaskEventType.TASK_CREATED)
				.newStatus(TaskStatus.TO_DO)
				.changedBy("user@example.com")
				.changedAt(LocalDateTime.now())
				.build();

		String json = objectMapper.writeValueAsString(event);

		assertNotNull(json);
	}

}
