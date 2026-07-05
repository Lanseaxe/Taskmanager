package com.example.taskmanager.kafka;

import com.example.taskmanager.task.TaskStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskEventDto {

	private Long taskId;
	private TaskEventType eventType;
	private TaskStatus oldStatus;
	private TaskStatus newStatus;
	private String changedBy;
	private LocalDateTime changedAt;
}
