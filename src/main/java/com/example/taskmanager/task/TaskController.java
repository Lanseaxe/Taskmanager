package com.example.taskmanager.task;

import com.example.taskmanager.user.User;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

	private final TaskService taskService;

	@GetMapping
	public List<TaskResponse> getTasks(
			@AuthenticationPrincipal User user,
			@RequestParam(required = false) TaskStatus status
	) {
		return taskService.getTasks(user, status);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaskResponse createTask(
			@AuthenticationPrincipal User user,
			@Valid @RequestBody TaskCreateRequest request
	) {
		return taskService.createTask(user, request);
	}

	@PutMapping("/{id}")
	public TaskResponse updateTask(
			@AuthenticationPrincipal User user,
			@PathVariable Long id,
			@Valid @RequestBody TaskUpdateRequest request
	) {
		return taskService.updateTask(user, id, request);
	}

	@PatchMapping("/{id}/status")
	public TaskResponse updateStatus(
			@AuthenticationPrincipal User user,
			@PathVariable Long id,
			@Valid @RequestBody TaskStatusUpdateRequest request
	) {
		return taskService.updateStatus(user, id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void deleteTask(@AuthenticationPrincipal User user, @PathVariable Long id) {
		taskService.deleteTask(user, id);
	}
}
