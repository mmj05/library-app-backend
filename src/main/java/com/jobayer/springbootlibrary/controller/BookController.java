package com.jobayer.springbootlibrary.controller;

import com.jobayer.springbootlibrary.entity.Book;
import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.responsemodels.ShelfCurrentLoansResponse;
import com.jobayer.springbootlibrary.service.BookService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books/secure")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/currentloans")
    public List<ShelfCurrentLoansResponse> currentLoans(@AuthenticationPrincipal User user) {
        return bookService.currentLoans(user.getEmail());
    }

    @GetMapping("/currentloans/count")
    public int currentLoansCount(@AuthenticationPrincipal User user) {
        return bookService.currentLoansCount(user.getEmail());
    }

    @GetMapping("/ischeckedout/byuser")
    public boolean isCheckedOutByUser(@AuthenticationPrincipal User user, @RequestParam Long bookId) {
        return bookService.isCheckedOutByUser(user.getEmail(), bookId);
    }

    @PutMapping("/checkout")
    public Book checkoutBook(@AuthenticationPrincipal User user, @RequestParam Long bookId) {
        return bookService.checkoutBook(user.getEmail(), bookId);
    }

    @PutMapping("/return")
    public void returnBook(@AuthenticationPrincipal User user, @RequestParam Long bookId) {
        bookService.returnBook(user.getEmail(), bookId);
    }

    @PutMapping("/renew/loan")
    public void renewLoan(@AuthenticationPrincipal User user, @RequestParam Long bookId) {
        bookService.renewLoan(user.getEmail(), bookId);
    }
}
