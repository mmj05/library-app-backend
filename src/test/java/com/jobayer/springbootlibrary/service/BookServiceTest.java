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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    private static final String EMAIL = "reader@test.com";
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 15);

    @Mock private BookRepository bookRepository;
    @Mock private CheckoutRepository checkoutRepository;
    @Mock private HistoryRepository historyRepository;
    @Mock private PaymentRepository paymentRepository;

    private BookService bookService;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-15T12:00:00Z"), ZoneOffset.UTC);
        bookService = new BookService(bookRepository, checkoutRepository, historyRepository, paymentRepository, fixedClock);
    }

    private static Book book(long id, int copies, int available) {
        Book book = new Book();
        book.setId(id);
        book.setTitle("Effective Java");
        book.setAuthor("Joshua Bloch");
        book.setImg("img-data");
        book.setCopies(copies);
        book.setCopiesAvailable(available);
        return book;
    }

    private static Checkout loanDue(long bookId, LocalDate due) {
        return new Checkout(EMAIL, due.minusDays(BookService.LOAN_DAYS), due, bookId);
    }

    private static Payment account(String amount) {
        Payment payment = new Payment();
        payment.setUserEmail(EMAIL);
        payment.setAmount(new BigDecimal(amount));
        return payment;
    }

    @Nested
    class Checkout_ {

        @Test
        void createsLoanDueInSevenDaysAndTakesOneCopy() {
            Book book = book(1L, 2, 2);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(null);
            when(checkoutRepository.findBooksByUserEmail(EMAIL)).thenReturn(List.of());
            when(paymentRepository.findByUserEmail(EMAIL)).thenReturn(null);

            bookService.checkoutBook(EMAIL, 1L);

            assertThat(book.getCopiesAvailable()).isEqualTo(1);
            ArgumentCaptor<Checkout> saved = ArgumentCaptor.forClass(Checkout.class);
            verify(checkoutRepository).save(saved.capture());
            assertThat(saved.getValue().getCheckoutDate()).isEqualTo(TODAY);
            assertThat(saved.getValue().getReturnDate()).isEqualTo(TODAY.plusDays(7));
            verify(paymentRepository).save(any(Payment.class)); // fee account opened on first checkout
        }

        @Test
        void rejectsSixthBook() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book(1L, 1, 1)));
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(null);
            when(checkoutRepository.findBooksByUserEmail(EMAIL))
                    .thenReturn(Collections.nCopies(BookService.MAX_ACTIVE_LOANS, loanDue(9L, TODAY.plusDays(3))));

            assertThatThrownBy(() -> bookService.checkoutBook(EMAIL, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .extracting("error").isEqualTo("Loan limit reached");
            verify(bookRepository, never()).saveAndFlush(any());
        }

        @Test
        void rejectsWhenAnotherLoanIsOverdue() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book(1L, 1, 1)));
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(null);
            when(checkoutRepository.findBooksByUserEmail(EMAIL)).thenReturn(List.of(loanDue(9L, TODAY.minusDays(1))));
            when(paymentRepository.findByUserEmail(EMAIL)).thenReturn(account("0.00"));

            assertThatThrownBy(() -> bookService.checkoutBook(EMAIL, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .extracting("error").isEqualTo("Outstanding fees");
        }

        @Test
        void rejectsWhenFeesAreOwed() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book(1L, 1, 1)));
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(null);
            when(checkoutRepository.findBooksByUserEmail(EMAIL)).thenReturn(List.of());
            when(paymentRepository.findByUserEmail(EMAIL)).thenReturn(account("2.00"));

            assertThatThrownBy(() -> bookService.checkoutBook(EMAIL, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .extracting("error").isEqualTo("Outstanding fees");
        }

        @Test
        void rejectsWhenNoCopiesLeft() {
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book(1L, 1, 0)));
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(null);

            assertThatThrownBy(() -> bookService.checkoutBook(EMAIL, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .extracting("error").isEqualTo("Book unavailable");
        }

        @Test
        void unknownBookIsNotFound() {
            when(bookRepository.findById(42L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> bookService.checkoutBook(EMAIL, 42L)).isInstanceOf(NotFoundException.class);
        }
    }

    @Nested
    class Return_ {

        @Test
        void chargesOneDollarPerDayLate() {
            Book book = book(1L, 1, 0);
            Checkout loan = loanDue(1L, TODAY.minusDays(3));
            Payment payment = account("0.50");
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(loan);
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
            when(paymentRepository.findByUserEmail(EMAIL)).thenReturn(payment);

            bookService.returnBook(EMAIL, 1L);

            assertThat(payment.getAmount()).isEqualByComparingTo("3.50");
            assertThat(book.getCopiesAvailable()).isEqualTo(1);
            verify(checkoutRepository).delete(loan);

            ArgumentCaptor<History> history = ArgumentCaptor.forClass(History.class);
            verify(historyRepository).save(history.capture());
            assertThat(history.getValue().getReturnedDate()).isEqualTo(TODAY);
            assertThat(history.getValue().getImg()).isEqualTo("img-data"); // used to be dropped
        }

        @Test
        void onTimeReturnChargesNothing() {
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(loanDue(1L, TODAY));
            when(bookRepository.findById(1L)).thenReturn(Optional.of(book(1L, 1, 0)));

            bookService.returnBook(EMAIL, 1L);

            verify(paymentRepository, never()).findByUserEmail(anyString());
        }

        @Test
        void returningABookYouDontHaveIsNotFound() {
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(null);

            assertThatThrownBy(() -> bookService.returnBook(EMAIL, 1L)).isInstanceOf(NotFoundException.class);
        }
    }

    @Nested
    class Renew_ {

        @Test
        void extendsDueDateFromToday() {
            Checkout loan = loanDue(1L, TODAY.plusDays(2));
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(loan);

            bookService.renewLoan(EMAIL, 1L);

            assertThat(loan.getReturnDate()).isEqualTo(TODAY.plusDays(7));
        }

        @Test
        void overdueLoanCannotBeRenewed() {
            when(checkoutRepository.findByUserEmailAndBookId(EMAIL, 1L)).thenReturn(loanDue(1L, TODAY.minusDays(1)));

            assertThatThrownBy(() -> bookService.renewLoan(EMAIL, 1L))
                    .isInstanceOf(BusinessRuleException.class)
                    .extracting("error").isEqualTo("Loan overdue");
        }
    }

    @Test
    void currentLoansMatchesBooksWithIdsAbove127() {
        // Regression: Long ids were compared with ==, which only works for -128..127.
        Long loanBookId = Long.valueOf(1000L);
        Book book = book(1000L, 1, 0);
        when(checkoutRepository.findBooksByUserEmail(EMAIL)).thenReturn(List.of(loanDue(loanBookId, TODAY.plusDays(3))));
        when(bookRepository.findAllById(List.of(loanBookId))).thenReturn(List.of(book));

        List<ShelfCurrentLoansResponse> loans = bookService.currentLoans(EMAIL);

        assertThat(loans).hasSize(1);
        assertThat(loans.get(0).getDaysLeft()).isEqualTo(3);
    }
}
