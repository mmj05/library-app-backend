package com.jobayer.springbootlibrary.service;

import com.jobayer.springbootlibrary.dao.BookRepository;
import com.jobayer.springbootlibrary.dao.CheckoutRepository;
import com.jobayer.springbootlibrary.dao.HistoryRepository;
import com.jobayer.springbootlibrary.dao.PaymentRepository;
import com.jobayer.springbootlibrary.entity.Book;
import com.jobayer.springbootlibrary.entity.Checkout;
import com.jobayer.springbootlibrary.entity.History;
import com.jobayer.springbootlibrary.entity.Payment;
import com.jobayer.springbootlibrary.exception.BusinessRuleException;
import com.jobayer.springbootlibrary.exception.NotFoundException;
import com.jobayer.springbootlibrary.responsemodels.ShelfCurrentLoansResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {

    public static final int MAX_ACTIVE_LOANS = 5;
    public static final int LOAN_DAYS = 7;
    public static final BigDecimal DAILY_LATE_FEE = new BigDecimal("1.00");

    private final BookRepository bookRepository;
    private final CheckoutRepository checkoutRepository;
    private final HistoryRepository historyRepository;
    private final PaymentRepository paymentRepository;
    private final Clock clock;

    public BookService(BookRepository bookRepository,
                       CheckoutRepository checkoutRepository,
                       HistoryRepository historyRepository,
                       PaymentRepository paymentRepository,
                       Clock clock) {
        this.bookRepository = bookRepository;
        this.checkoutRepository = checkoutRepository;
        this.historyRepository = historyRepository;
        this.paymentRepository = paymentRepository;
        this.clock = clock;
    }

    public Book checkoutBook(String userEmail, Long bookId) {
        Book book = findBook(bookId);

        if (checkoutRepository.findByUserEmailAndBookId(userEmail, bookId) != null) {
            throw new BusinessRuleException("Already checked out", "You already have this book checked out.");
        }
        if (book.getCopiesAvailable() <= 0) {
            throw new BusinessRuleException("Book unavailable", "No copies of this book are available right now.");
        }

        List<Checkout> currentLoans = checkoutRepository.findBooksByUserEmail(userEmail);
        if (currentLoans.size() >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException("Loan limit reached",
                    "You can have at most " + MAX_ACTIVE_LOANS + " books checked out at a time.");
        }

        LocalDate today = LocalDate.now(clock);
        boolean hasOverdueLoan = currentLoans.stream().anyMatch(c -> c.getReturnDate().isBefore(today));
        Payment payment = paymentRepository.findByUserEmail(userEmail);
        boolean owesFees = payment != null && payment.getAmount().signum() > 0;
        if (hasOverdueLoan || owesFees) {
            throw new BusinessRuleException("Outstanding fees",
                    "You have outstanding fees or overdue books. Please pay your fees and return overdue books before checking out new books.");
        }

        if (payment == null) {
            Payment newAccount = new Payment();
            newAccount.setUserEmail(userEmail);
            newAccount.setAmount(BigDecimal.ZERO);
            paymentRepository.save(newAccount);
        }

        // @Version on Book makes this fail with an optimistic-locking error if another
        // transaction took the same copy first, instead of overselling.
        book.setCopiesAvailable(book.getCopiesAvailable() - 1);
        bookRepository.saveAndFlush(book);

        checkoutRepository.save(new Checkout(userEmail, today, today.plusDays(LOAN_DAYS), book.getId()));
        return book;
    }

    @Transactional(readOnly = true)
    public boolean isCheckedOutByUser(String userEmail, Long bookId) {
        return checkoutRepository.findByUserEmailAndBookId(userEmail, bookId) != null;
    }

    @Transactional(readOnly = true)
    public int currentLoansCount(String userEmail) {
        return checkoutRepository.findBooksByUserEmail(userEmail).size();
    }

    @Transactional(readOnly = true)
    public List<ShelfCurrentLoansResponse> currentLoans(String userEmail) {
        List<Checkout> loans = checkoutRepository.findBooksByUserEmail(userEmail);
        if (loans.isEmpty()) {
            return List.of();
        }

        List<Long> bookIds = loans.stream().map(Checkout::getBookId).toList();
        Map<Long, Book> booksById = bookRepository.findAllById(bookIds).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));

        LocalDate today = LocalDate.now(clock);
        List<ShelfCurrentLoansResponse> result = new ArrayList<>();
        for (Checkout loan : loans) {
            // Map lookup uses equals(); the old code compared Long ids with ==,
            // which breaks for ids above 127 (Integer cache).
            Book book = booksById.get(loan.getBookId());
            if (book != null) {
                int daysLeft = (int) ChronoUnit.DAYS.between(today, loan.getReturnDate());
                result.add(new ShelfCurrentLoansResponse(book, daysLeft));
            }
        }
        return result;
    }

    public void returnBook(String userEmail, Long bookId) {
        Checkout loan = findLoan(userEmail, bookId);
        Book book = findBook(bookId);

        book.setCopiesAvailable(book.getCopiesAvailable() + 1);
        bookRepository.save(book);

        LocalDate today = LocalDate.now(clock);
        long daysLate = ChronoUnit.DAYS.between(loan.getReturnDate(), today);
        if (daysLate > 0) {
            Payment payment = paymentRepository.findByUserEmail(userEmail);
            if (payment == null) {
                payment = new Payment();
                payment.setUserEmail(userEmail);
                payment.setAmount(BigDecimal.ZERO);
            }
            payment.setAmount(payment.getAmount().add(DAILY_LATE_FEE.multiply(BigDecimal.valueOf(daysLate))));
            paymentRepository.save(payment);
        }

        checkoutRepository.delete(loan);
        historyRepository.save(new History(userEmail, loan.getCheckoutDate(), today, book));
    }

    public void renewLoan(String userEmail, Long bookId) {
        Checkout loan = findLoan(userEmail, bookId);
        LocalDate today = LocalDate.now(clock);

        if (loan.getReturnDate().isBefore(today)) {
            throw new BusinessRuleException("Loan overdue",
                    "Overdue loans can't be renewed. Please return the book first.");
        }
        loan.setReturnDate(today.plusDays(LOAN_DAYS));
        checkoutRepository.save(loan);
    }

    private Book findBook(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book " + bookId + " not found."));
    }

    private Checkout findLoan(String userEmail, Long bookId) {
        Checkout loan = checkoutRepository.findByUserEmailAndBookId(userEmail, bookId);
        if (loan == null) {
            throw new NotFoundException("You don't have book " + bookId + " checked out.");
        }
        return loan;
    }
}
