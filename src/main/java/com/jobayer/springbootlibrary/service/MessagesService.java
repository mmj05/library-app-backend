package com.jobayer.springbootlibrary.service;

import com.jobayer.springbootlibrary.dao.MessageRepository;
import com.jobayer.springbootlibrary.entity.Message;
import com.jobayer.springbootlibrary.exception.NotFoundException;
import com.jobayer.springbootlibrary.requestmodels.AdminQuestionRequest;
import com.jobayer.springbootlibrary.requestmodels.MessageRequest;
import com.jobayer.springbootlibrary.responsemodels.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MessagesService {

    private static final int MAX_PAGE_SIZE = 50;

    private final MessageRepository messageRepository;

    public MessagesService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<Message> messagesForUser(String userEmail, int page, int size) {
        return PageResponse.from(messageRepository.findByUserEmail(userEmail, pageOf(page, size)));
    }

    @Transactional(readOnly = true)
    public PageResponse<Message> openMessages(int page, int size) {
        return PageResponse.from(messageRepository.findByClosed(false, pageOf(page, size)));
    }

    public void postMessage(MessageRequest request, String userEmail) {
        Message message = new Message(request.title(), request.question());
        message.setUserEmail(userEmail);
        message.setAdminRead(false); // admins have not seen it yet
        message.setUserRead(true);   // the author obviously has
        messageRepository.save(message);
    }

    public void putMessage(AdminQuestionRequest request, String adminEmail) {
        Message message = messageRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("Message " + request.getId() + " not found."));
        message.setAdminEmail(adminEmail);
        message.setResponse(request.getResponse());
        message.setClosed(true);
        message.setAdminRead(true);  // the responding admin has seen it
        message.setUserRead(false);  // the user has not seen the response yet
        messageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public long unreadCountForUser(String userEmail) {
        return messageRepository.countByUserEmailAndUserReadFalse(userEmail);
    }

    @Transactional(readOnly = true)
    public long unreadCountForAdmin() {
        return messageRepository.countByAdminReadFalse();
    }

    public void markAllReadForUser(String userEmail) {
        messageRepository.markAllReadForUser(userEmail);
    }

    public void markAllReadForAdmin() {
        messageRepository.markAllReadForAdmin();
    }

    private static PageRequest pageOf(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE), Sort.by("id").descending());
    }
}
