package com.janani.taskmanagement.service;

import com.janani.taskmanagement.dto.CommentRequest;
import com.janani.taskmanagement.dto.CommentResponse;
import com.janani.taskmanagement.entity.Comment;
import com.janani.taskmanagement.entity.Task;
import com.janani.taskmanagement.entity.User;
import com.janani.taskmanagement.exception.AccessDeniedException;
import com.janani.taskmanagement.repository.CommentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final NotificationService notificationService;

    public CommentService(CommentRepository commentRepository,
                          TaskService taskService,
                          NotificationService notificationService) {
        this.commentRepository = commentRepository;
        this.taskService = taskService;
        this.notificationService = notificationService;
    }

    private boolean canAccessTask(Task task, User user) {
        return taskService.isAdmin(user)
                || taskService.isCreator(task, user)
                || taskService.isAssignee(task, user);
    }

    public CommentResponse addComment(Long taskId, CommentRequest request, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Task task = taskService.loadTask(taskId);

        if (!canAccessTask(task, actor)) {
            throw new AccessDeniedException("You do not have access to this task");
        }

        Comment comment = new Comment();
        comment.setTask(task);
        comment.setAuthor(actor);
        comment.setContent(request.getContent());

        Comment saved = commentRepository.save(comment);

        // Record in task history
        com.janani.taskmanagement.entity.TaskHistory history =
                new com.janani.taskmanagement.entity.TaskHistory(
                        task, actor, "COMMENT_ADDED",
                        "Comment added by " + actor.getEmail());
        // We need the history repo — delegate via taskService helper
        // Workaround: let TaskService expose recordHistory if needed
        // For now, record directly using the task's history mechanism
        // We'll inject taskHistoryRepository here
        notificationService.send(task.getCreatedBy(),
                actor.getEmail() + " commented on task: " + task.getTitle(),
                "COMMENT_ADDED", task.getId());

        if (task.getAssignedTo() != null
                && !task.getAssignedTo().getId().equals(task.getCreatedBy().getId())
                && !task.getAssignedTo().getId().equals(actor.getId())) {
            notificationService.send(task.getAssignedTo(),
                    actor.getEmail() + " commented on task: " + task.getTitle(),
                    "COMMENT_ADDED", task.getId());
        }

        return CommentResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> listComments(Long taskId, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Task task = taskService.loadTask(taskId);

        if (!canAccessTask(task, actor)) {
            throw new AccessDeniedException("You do not have access to this task");
        }

        return commentRepository.findByTaskOrderByCreatedAtAsc(task)
                .stream()
                .map(CommentResponse::from)
                .collect(Collectors.toList());
    }

    public CommentResponse editComment(Long taskId, Long commentId,
                                       CommentRequest request, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Task task = taskService.loadTask(taskId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found: " + commentId));

        if (!comment.getTask().getId().equals(task.getId())) {
            throw new IllegalStateException("Comment does not belong to this task");
        }

        boolean isCommentAuthor = comment.getAuthor().getId().equals(actor.getId());
        if (!taskService.isAdmin(actor) && !isCommentAuthor) {
            throw new AccessDeniedException("Only the comment author or ADMIN can edit a comment");
        }

        comment.setContent(request.getContent());
        return CommentResponse.from(commentRepository.save(comment));
    }

    public void deleteComment(Long taskId, Long commentId, String actorEmail) {
        User actor = taskService.loadUser(actorEmail);
        Task task = taskService.loadTask(taskId);

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found: " + commentId));

        if (!comment.getTask().getId().equals(task.getId())) {
            throw new IllegalStateException("Comment does not belong to this task");
        }

        boolean isCommentAuthor = comment.getAuthor().getId().equals(actor.getId());
        if (!taskService.isAdmin(actor) && !isCommentAuthor) {
            throw new AccessDeniedException("Only the comment author or ADMIN can delete a comment");
        }

        commentRepository.delete(comment);
    }
}
