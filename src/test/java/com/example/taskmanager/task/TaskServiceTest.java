package com.example.taskmanager.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.taskmanager.exception.ForbiddenOperationException;
import com.example.taskmanager.kafka.TaskEventDto;
import com.example.taskmanager.kafka.TaskEventProducer;
import com.example.taskmanager.kafka.TaskEventType;
import com.example.taskmanager.user.Role;
import com.example.taskmanager.user.User;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

	@Mock
	private TaskRepository taskRepository;

	@Mock
	private TaskEventProducer taskEventProducer;

	@InjectMocks
	private TaskService taskService;

	@Test
	void updateTaskChangesTitleDescriptionAndStatus() {
		User owner = user(1L, "owner@example.com");
		Task task = task(10L, owner, "Old title", "Old description", TaskStatus.TO_DO);
		TaskUpdateRequest request = new TaskUpdateRequest("New title", "New description", TaskStatus.DOING);

		when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
		when(taskRepository.save(task)).thenReturn(task);

		TaskResponse response = taskService.updateTask(owner, 10L, request);

		assertEquals("New title", response.title());
		assertEquals("New description", response.description());
		assertEquals(TaskStatus.DOING, response.status());

		ArgumentCaptor<TaskEventDto> eventCaptor = ArgumentCaptor.forClass(TaskEventDto.class);
		verify(taskEventProducer, times(2)).send(eventCaptor.capture());

		assertEquals(TaskEventType.TASK_UPDATED, eventCaptor.getAllValues().get(0).getEventType());
		assertEquals(TaskEventType.TASK_STATUS_CHANGED, eventCaptor.getAllValues().get(1).getEventType());
		assertEquals(TaskStatus.TO_DO, eventCaptor.getAllValues().get(1).getOldStatus());
		assertEquals(TaskStatus.DOING, eventCaptor.getAllValues().get(1).getNewStatus());
	}

	@Test
	void updateTaskRejectsTaskOwnedByAnotherUser() {
		User owner = user(1L, "owner@example.com");
		User otherUser = user(2L, "other@example.com");
		Task task = task(10L, otherUser, "Title", "Description", TaskStatus.TO_DO);
		TaskUpdateRequest request = new TaskUpdateRequest("New title", "New description", TaskStatus.DOING);

		when(taskRepository.findById(10L)).thenReturn(Optional.of(task));

		assertThrows(ForbiddenOperationException.class, () -> taskService.updateTask(owner, 10L, request));

		verify(taskRepository, never()).save(any());
		verify(taskEventProducer, never()).send(any());
	}

	private static User user(Long id, String email) {
		return User.builder()
				.id(id)
				.email(email)
				.password("password")
				.role(Role.USER)
				.build();
	}

	private static Task task(Long id, User owner, String title, String description, TaskStatus status) {
		LocalDateTime now = LocalDateTime.now();
		return Task.builder()
				.id(id)
				.title(title)
				.description(description)
				.status(status)
				.owner(owner)
				.createdAt(now)
				.updatedAt(now)
				.build();
	}
}
