package com.example.taskmanager.audit;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskAuditLogRepository extends JpaRepository<TaskAuditLog, Long> {

	List<TaskAuditLog> findAllByChangedByOrderByChangedAtDesc(String changedBy);
}
