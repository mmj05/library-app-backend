package com.jobayer.springbootlibrary.service;

import com.jobayer.springbootlibrary.dao.BookRepository;
import com.jobayer.springbootlibrary.entity.Book;
import com.jobayer.springbootlibrary.exception.BusinessRuleException;
import com.jobayer.springbootlibrary.exception.NotFoundException;
import com.jobayer.springbootlibrary.requestmodels.AddBookRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AdminService {

    private final BookRepository bookRepository;

    public AdminService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public void increaseBookQuantity(Long bookId) {
        Book book = findBook(bookId);
        book.setCopies(book.getCopies() + 1);
        book.setCopiesAvailable(book.getCopiesAvailable() + 1);
        bookRepository.save(book);
    }

    public void decreaseBookQuantity(Long bookId) {
        Book book = findBook(bookId);
        if (book.getCopiesAvailable() <= 0) {
            throw new BusinessRuleException("Quantity locked", "Every copy of this book is checked out.");
        }
        book.setCopies(book.getCopies() - 1);
        book.setCopiesAvailable(book.getCopiesAvailable() - 1);
        bookRepository.save(book);
    }

    public Book postBook(AddBookRequest request) {
        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setDescription(request.getDescription());
        book.setCopies(request.getCopies());
        book.setCopiesAvailable(request.getCopies());
        book.setCategory(request.getCategory());
        book.setImg(request.getImg());
        return bookRepository.save(book);
    }

    public void deleteBook(Long bookId) {
        Book book = findBook(bookId);
        if (book.getCopiesAvailable() < book.getCopies()) {
            throw new BusinessRuleException("Book on loan",
                    "This book has copies checked out. Wait until they are returned before deleting it.");
        }
        // Reviews are removed by ON DELETE CASCADE in the schema.
        bookRepository.delete(book);
    }

    private Book findBook(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book " + bookId + " not found."));
    }
}
