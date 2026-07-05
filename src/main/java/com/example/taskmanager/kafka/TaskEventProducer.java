package com.example.taskmanager.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@RequiredArgsConstructor
public class TaskEventProducer {

	private final KafkaTemplate<String, TaskEventDto> kafkaTemplate;

	@Value("${application.kafka.task-events-topic}")
	private String taskEventsTopic;

	public void send(TaskEventDto event) {
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			sendNow(event);
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				sendNow(event);
			}
		});
	}

	private void sendNow(TaskEventDto event) {
		kafkaTemplate.send(taskEventsTopic, String.valueOf(event.getTaskId()), event);
	}
}
