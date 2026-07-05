package com.example.taskmanager.audit;

import com.example.taskmanager.kafka.TaskEventType;
import com.example.taskmanager.task.TaskStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "task_audit_logs")
public class TaskAuditLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private Long taskId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TaskEventType eventType;

	@Enumerated(EnumType.STRING)
	private TaskStatus oldStatus;

	@Enumerated(EnumType.STRING)
	private TaskStatus newStatus;

	@Column(nullable = false)
	private String changedBy;

	@Column(nullable = false)
	private LocalDateTime changedAt;

	@Column(nullable = false, length = 1000)
	private String message;
}
