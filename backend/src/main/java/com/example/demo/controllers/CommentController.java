package com.example.demo.controllers;

import com.example.demo.model.Comment;
import com.example.demo.model.Company;
import com.example.demo.model.Employee;
import com.example.demo.model.User;
import com.example.demo.repos.CommentRepo;
import com.example.demo.repos.UserRepo;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(path = "/comments")
public class CommentController {
    @Autowired
    private CommentRepo commentRepo;
    @Autowired
    private UserRepo userRepo;

    @GetMapping(value = "/provider/{id}")
    public List<Comment> getProviderComments(@PathVariable int id) {
        return commentRepo.findByProvider_IdOrderByDateCreatedAsc(id);
    }

    @PostMapping
    public ResponseEntity<Comment> createComment(@RequestBody String info) {
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(info, JsonObject.class);
        String text = json.has("text") ? json.get("text").getAsString() : "";
        if (text.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment text is required");
        }

        User author = findUser(json.get("authorId").getAsInt());
        if (author.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Blocked user cannot comment");
        }
        User provider = findUser(json.get("providerId").getAsInt());
        if (!(provider instanceof Company) && !(provider instanceof Employee)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provider must be company or employee");
        }

        Comment parent = null;
        if (json.has("parentId") && !json.get("parentId").isJsonNull()) {
            parent = findComment(json.get("parentId").getAsInt());
            if (parent.getProvider().getId() != provider.getId() || parent.isRemoved()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong parent comment");
            }
        }

        Comment comment = new Comment(author, provider, parent, text.trim());
        return ResponseEntity.status(HttpStatus.CREATED).body(commentRepo.save(comment));
    }

    @PutMapping(value = "/{id}")
    public Comment updateComment(@PathVariable int id, @RequestBody String info) {
        Gson gson = new Gson();
        JsonObject json = gson.fromJson(info, JsonObject.class);
        Comment comment = findComment(id);
        if (comment.getAuthor().getId() != json.get("authorId").getAsInt()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only author can edit comment");
        }
        String text = json.has("text") ? json.get("text").getAsString() : "";
        if (text.isBlank() || comment.isRemoved()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment cannot be edited");
        }
        comment.setText(text.trim());
        comment.setEdited(true);
        comment.setDateModified(LocalDateTime.now());
        return commentRepo.save(comment);
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> removeComment(@PathVariable int id, @RequestParam int userId) {
        if (!findUser(userId).isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only admin can remove comments");
        }
        Comment comment = findComment(id);
        comment.setRemoved(true);
        comment.setDateModified(LocalDateTime.now());
        commentRepo.save(comment);
        return ResponseEntity.noContent().build();
    }

    private User findUser(int id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Comment findComment(int id) {
        return commentRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
    }
}
