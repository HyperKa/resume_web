package com.example.demo.service;

import com.example.demo.dto.CommentDTO;
import com.example.demo.model.Comment;
import com.example.demo.repo.CommentRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepo commentRepo;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public List<Comment> getAllComments(){
        return commentRepo.findAll();
    }

    public Comment saveComment(CommentDTO dto){
        String systemName = SecurityContextHolder.getContext().getAuthentication().getName();

        Comment commentary = new Comment();
        commentary.setAuthor(systemName);
        commentary.setComment(dto.getComment());
        Comment savedComment = commentRepo.save(commentary);

        // Kafka send:
        String message = "New comment from: " + savedComment.getAuthor();
        kafkaTemplate.send("tron-comments", message);
        return savedComment;
    }

    public void deleteComment(Long id){
        Comment comment = commentRepo.findById(id).orElseThrow(() -> new RuntimeException("comment not found"));

        String systemName = SecurityContextHolder.getContext().getAuthentication().getName();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream().anyMatch(
                auth -> Objects.equals(auth.getAuthority(), "ROLE_ADMIN")
        );

        if (isAdmin || comment.getAuthor().equals(systemName)) {
            commentRepo.deleteById(id);
        } else {
            throw new RuntimeException("Access denied. You can only delete your own comments");
        }

    }
}
