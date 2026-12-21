package com.jobayer.springbootlibrary.controller;

import com.jobayer.springbootlibrary.dao.HistoryRepository;
import com.jobayer.springbootlibrary.entity.History;
import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.responsemodels.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/histories/secure")
public class HistoryController {

    private static final int MAX_PAGE_SIZE = 50;

    private final HistoryRepository historyRepository;

    public HistoryController(HistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    /** The caller's borrowing history. Replaces the public /api/histories/search/findBooksByUserEmail. */
    @GetMapping("/mine")
    public PageResponse<History> myHistory(@AuthenticationPrincipal User user,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "5") int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by("id").descending());
        return PageResponse.from(historyRepository.findBooksByUserEmail(user.getEmail(), pageable));
    }
}
