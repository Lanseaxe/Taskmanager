package com.example.taskmanager.task;

import com.example.taskmanager.user.User;

import java.util.Collections;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

	List<Task> findAllByOwnerOrderByCreatedAtDesc(User owner);

	List<Task> findAllByOwnerAndStatusOrderByCreatedAtDesc(User owner, TaskStatus status);
}
