package com.example.taskmanager.audit;

import com.example.taskmanager.kafka.TaskEventDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditLogService {

	private final TaskAuditLogRepository taskAuditLogRepository;

	@Transactional
	public void save(TaskEventDto event) {
		taskAuditLogRepository.save(TaskAuditLog.builder()
				.taskId(event.getTaskId())
				.eventType(event.getEventType())
				.oldStatus(event.getOldStatus())
				.newStatus(event.getNewStatus())
				.changedBy(event.getChangedBy())
				.changedAt(event.getChangedAt())
				.message(buildMessage(event))
				.build());
	}

	@Transactional(readOnly = true)
	public List<AuditLogResponse> getLogsForUser(String email) {
		return taskAuditLogRepository.findAllByChangedByOrderByChangedAtDesc(email)
				.stream()
				.map(AuditLogResponse::from)
				.toList();
	}

	private String buildMessage(TaskEventDto event) {
		return switch (event.getEventType()) {
			case TASK_CREATED -> "Task " + event.getTaskId() + " created by " + event.getChangedBy();
			case TASK_UPDATED -> "Task " + event.getTaskId() + " updated by " + event.getChangedBy();
			case TASK_STATUS_CHANGED -> "Task " + event.getTaskId() + " moved from "
					+ event.getOldStatus() + " to " + event.getNewStatus() + " by " + event.getChangedBy();
			case TASK_DELETED -> "Task " + event.getTaskId() + " deleted by " + event.getChangedBy();
			case TASK_COMPLETED -> "Task " + event.getTaskId() + " completed by " + event.getChangedBy();
		};
	}
}
