package com.jobayer.springbootlibrary.controller;

import com.jobayer.springbootlibrary.entity.Book;
import jakarta.validation.Valid;
import com.jobayer.springbootlibrary.entity.Message;
import com.jobayer.springbootlibrary.requestmodels.AddBookRequest;
import com.jobayer.springbootlibrary.responsemodels.PageResponse;
import com.jobayer.springbootlibrary.responsemodels.UnreadCountResponse;
import com.jobayer.springbootlibrary.service.AdminService;
import com.jobayer.springbootlibrary.service.MessagesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/secure")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final MessagesService messagesService;

    public AdminController(AdminService adminService, MessagesService messagesService) {
        this.adminService = adminService;
        this.messagesService = messagesService;
    }

    @PostMapping("/add/book")
    public Book postBook(@Valid @RequestBody AddBookRequest addBookRequest) {
        return adminService.postBook(addBookRequest);
    }

    @PutMapping("/increase/book/quantity")
    public void increaseBookQuantity(@RequestParam Long bookId) {
        adminService.increaseBookQuantity(bookId);
    }

    @PutMapping("/decrease/book/quantity")
    public void decreaseBookQuantity(@RequestParam Long bookId) {
        adminService.decreaseBookQuantity(bookId);
    }

    @DeleteMapping("/delete/book")
    public void deleteBook(@RequestParam Long bookId) {
        adminService.deleteBook(bookId);
    }

    /** How many user questions no admin has looked at yet. */
    @GetMapping("/messages/unread-count")
    public UnreadCountResponse unreadCount() {
        return new UnreadCountResponse(messagesService.unreadCountForAdmin());
    }

    /** Marks every user question as seen by the admin team. */
    @PutMapping("/messages/mark-read")
    public void markRead() {
        messagesService.markAllReadForAdmin();
    }

    /** Open (unanswered) user questions. Replaces the public /api/messages/search/findByClosed. */
    @GetMapping("/messages/open")
    public PageResponse<Message> openMessages(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "5") int size) {
        return messagesService.openMessages(page, size);
    }
}
