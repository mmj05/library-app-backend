package com.jobayer.springbootlibrary.service;

import com.jobayer.springbootlibrary.dao.BookRepository;
import com.jobayer.springbootlibrary.dao.CheckoutRepository;
import com.jobayer.springbootlibrary.dao.UserRepository;
import com.jobayer.springbootlibrary.entity.Book;
import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.exception.BusinessRuleException;
import com.jobayer.springbootlibrary.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutConcurrencyTest extends IntegrationTestBase {

    private static final int READERS = 10;

    @Autowired private BookService bookService;
    @Autowired private BookRepository bookRepository;
    @Autowired private CheckoutRepository checkoutRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void tenReadersRaceForTheLastCopyAndExactlyOneWins() throws Exception {
        Book book = new Book();
        book.setTitle("Race Condition Handbook");
        book.setAuthor("Test");
        book.setCategory("BE");
        book.setCopies(1);
        book.setCopiesAvailable(1);
        Long bookId = bookRepository.save(book).getId();

        String run = UUID.randomUUID().toString().substring(0, 8);
        List<String> emails = new ArrayList<>();
        for (int i = 0; i < READERS; i++) {
            User user = new User();
            user.setEmail("race-" + run + "-" + i + "@test.com");
            user.setPassword("not-used");
            user.setFirstName("Race");
            user.setLastName("Reader" + i);
            user.setRole(User.Role.USER);
            emails.add(userRepository.save(user).getEmail());
        }

        ExecutorService pool = Executors.newFixedThreadPool(READERS);
        CountDownLatch startGun = new CountDownLatch(1);
        ConcurrentLinkedQueue<Throwable> unexpected = new ConcurrentLinkedQueue<>();
        List<Future<Boolean>> results = new ArrayList<>();

        for (String email : emails) {
            Callable<Boolean> attempt = () -> {
                startGun.await();
                try {
                    bookService.checkoutBook(email, bookId);
                    return true;
                } catch (BusinessRuleException | ObjectOptimisticLockingFailureException expectedLoss) {
                    return false;
                } catch (Throwable other) {
                    unexpected.add(other);
                    return false;
                }
            };
            results.add(pool.submit(attempt));
        }

        startGun.countDown();
        int winners = 0;
        for (Future<Boolean> result : results) {
            if (result.get(30, TimeUnit.SECONDS)) {
                winners++;
            }
        }
        pool.shutdown();

        assertThat(unexpected).isEmpty();
        assertThat(winners).isEqualTo(1);
        assertThat(bookRepository.findById(bookId).orElseThrow().getCopiesAvailable()).isZero();
        assertThat(checkoutRepository.findAll().stream().filter(c -> c.getBookId().equals(bookId))).hasSize(1);
    }
}
