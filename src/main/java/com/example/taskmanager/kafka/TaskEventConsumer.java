package com.example.taskmanager.kafka;

import com.example.taskmanager.audit.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskEventConsumer {

	private final AuditLogService auditLogService;

	@KafkaListener(
			topics = "${application.kafka.task-events-topic}",
			groupId = "${spring.kafka.consumer.group-id}"
	)
	public void consume(TaskEventDto event) {
		auditLogService.save(event);
	}
}
