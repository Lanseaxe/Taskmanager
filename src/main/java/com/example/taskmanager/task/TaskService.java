package com.example.taskmanager.task;

import com.example.taskmanager.exception.ForbiddenOperationException;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.kafka.TaskEventDto;
import com.example.taskmanager.kafka.TaskEventProducer;
import com.example.taskmanager.kafka.TaskEventType;
import com.example.taskmanager.user.User;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TaskService {

	private final TaskRepository taskRepository;
	private final TaskEventProducer taskEventProducer;

	@Transactional(readOnly = true)
	public List<TaskResponse> getTasks(User owner, TaskStatus status) {
		List<Task> tasks = status == null
				? taskRepository.findAllByOwnerOrderByCreatedAtDesc(owner)
				: taskRepository.findAllByOwnerAndStatusOrderByCreatedAtDesc(owner, status);
		return tasks.stream().map(TaskResponse::from).toList();
	}

	@Transactional
	public TaskResponse createTask(User owner, TaskCreateRequest request) {
		Task task = Task.builder()
				.title(request.title())
				.description(request.description())
				.status(TaskStatus.TO_DO)
				.owner(owner)
				.build();
		Task saved = taskRepository.save(task);
		sendEvent(saved, TaskEventType.TASK_CREATED, null, saved.getStatus(), owner.getEmail());
		return TaskResponse.from(saved);
	}

	@Transactional
	public TaskResponse updateTask(User owner, Long id, TaskUpdateRequest request) {
		Task task = getAccessibleTask(owner, id);
		TaskStatus oldStatus = task.getStatus();
		task.setTitle(request.title());
		task.setDescription(request.description());
		task.setStatus(request.status());
		Task saved = taskRepository.save(task);

		sendEvent(saved, TaskEventType.TASK_UPDATED, oldStatus, saved.getStatus(), owner.getEmail());
		if (oldStatus != request.status()) {
			sendEvent(saved, TaskEventType.TASK_STATUS_CHANGED, oldStatus, saved.getStatus(), owner.getEmail());
		}
		if (oldStatus != TaskStatus.DONE && saved.getStatus() == TaskStatus.DONE) {
			sendEvent(saved, TaskEventType.TASK_COMPLETED, oldStatus, saved.getStatus(), owner.getEmail());
		}
		return TaskResponse.from(saved);
	}

	@Transactional
	public TaskResponse updateStatus(User owner, Long id, TaskStatusUpdateRequest request) {
		Task task = getAccessibleTask(owner, id);
		TaskStatus oldStatus = task.getStatus();
		task.setStatus(request.status());
		Task saved = taskRepository.save(task);
		sendEvent(saved, TaskEventType.TASK_STATUS_CHANGED, oldStatus, saved.getStatus(), owner.getEmail());
		if (oldStatus != TaskStatus.DONE && saved.getStatus() == TaskStatus.DONE) {
			sendEvent(saved, TaskEventType.TASK_COMPLETED, oldStatus, saved.getStatus(), owner.getEmail());
		}
		return TaskResponse.from(saved);
	}

	@Transactional
	public void deleteTask(User owner, Long id) {
		Task task = getAccessibleTask(owner, id);
		TaskStatus oldStatus = task.getStatus();
		taskRepository.delete(task);
		sendEvent(task, TaskEventType.TASK_DELETED, oldStatus, null, owner.getEmail());
	}

	private Task getAccessibleTask(User owner, Long id) {
		Task task = taskRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found"));
		if (!task.getOwner().getId().equals(owner.getId())) {
			throw new ForbiddenOperationException("You cannot access this task");
		}
		return task;
	}

	private void sendEvent(Task task, TaskEventType eventType, TaskStatus oldStatus, TaskStatus newStatus, String changedBy) {
		taskEventProducer.send(TaskEventDto.builder()
				.taskId(task.getId())
				.eventType(eventType)
				.oldStatus(oldStatus)
				.newStatus(newStatus)
				.changedBy(changedBy)
				.changedAt(LocalDateTime.now())
				.build());
	}
}
