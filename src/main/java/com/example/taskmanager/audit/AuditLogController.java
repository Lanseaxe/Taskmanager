package com.example.taskmanager.audit;

import com.example.taskmanager.user.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

	private final AuditLogService auditLogService;

	@GetMapping
	public List<AuditLogResponse> getAuditLogs(@AuthenticationPrincipal User user) {
		return auditLogService.getLogsForUser(user.getEmail());
	}
}
