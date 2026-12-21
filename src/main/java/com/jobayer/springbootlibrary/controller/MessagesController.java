package com.jobayer.springbootlibrary.controller;

import com.jobayer.springbootlibrary.requestmodels.MessageRequest;
import jakarta.validation.Valid;
import com.jobayer.springbootlibrary.entity.Message;
import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.requestmodels.AdminQuestionRequest;
import com.jobayer.springbootlibrary.responsemodels.PageResponse;
import com.jobayer.springbootlibrary.responsemodels.UnreadCountResponse;
import com.jobayer.springbootlibrary.service.MessagesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages/secure")
public class MessagesController {

    private final MessagesService messagesService;

    public MessagesController(MessagesService messagesService) {
        this.messagesService = messagesService;
    }

    /** The caller's own messages. Replaces the public /api/messages/search/findByUserEmail. */
    @GetMapping("/mine")
    public PageResponse<Message> myMessages(@AuthenticationPrincipal User user,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "5") int size) {
        return messagesService.messagesForUser(user.getEmail(), page, size);
    }

    /** How many admin responses the caller has not seen yet. */
    @GetMapping("/unread-count")
    public UnreadCountResponse unreadCount(@AuthenticationPrincipal User user) {
        return new UnreadCountResponse(messagesService.unreadCountForUser(user.getEmail()));
    }

    /** Marks all of the caller's responses as seen. */
    @PutMapping("/mark-read")
    public void markRead(@AuthenticationPrincipal User user) {
        messagesService.markAllReadForUser(user.getEmail());
    }

    @PostMapping("/add/message")
    public void postMessage(@AuthenticationPrincipal User user, @Valid @RequestBody MessageRequest messageRequest) {
        messagesService.postMessage(messageRequest, user.getEmail());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/message")
    public void putMessage(@AuthenticationPrincipal User admin,
                           @Valid @RequestBody AdminQuestionRequest adminQuestionRequest) {
        messagesService.putMessage(adminQuestionRequest, admin.getEmail());
    }
}
