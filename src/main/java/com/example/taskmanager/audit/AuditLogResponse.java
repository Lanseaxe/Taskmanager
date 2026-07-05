package com.example.taskmanager.audit;

import com.example.taskmanager.kafka.TaskEventType;
import com.example.taskmanager.task.TaskStatus;
import java.time.LocalDateTime;

public record AuditLogResponse(
		Long id,
		Long taskId,
		TaskEventType eventType,
		TaskStatus oldStatus,
		TaskStatus newStatus,
		String changedBy,
		LocalDateTime changedAt,
		String message
) {

	public static AuditLogResponse from(TaskAuditLog log) {
		return new AuditLogResponse(
				log.getId(),
				log.getTaskId(),
				log.getEventType(),
				log.getOldStatus(),
				log.getNewStatus(),
				log.getChangedBy(),
				log.getChangedAt(),
				log.getMessage()
		);
	}
}
