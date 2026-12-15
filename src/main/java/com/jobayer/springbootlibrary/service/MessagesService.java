package com.jobayer.springbootlibrary.service;

import com.jobayer.springbootlibrary.dao.MessageRepository;
import com.jobayer.springbootlibrary.entity.Message;
import com.jobayer.springbootlibrary.requestmodels.AdminQuestionRequest;
import org.springframework.beans.factory.annotation.Autowired;
import com.jobayer.springbootlibrary.responsemodels.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class MessagesService {

    private MessageRepository messageRepository;

    @Autowired
    public MessagesService(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    private static final int MAX_PAGE_SIZE = 50;

    public PageResponse<Message> messagesForUser(String userEmail, int page, int size) {
        return PageResponse.from(messageRepository.findByUserEmail(userEmail, pageOf(page, size)));
    }

    public PageResponse<Message> openMessages(int page, int size) {
        return PageResponse.from(messageRepository.findByClosed(false, pageOf(page, size)));
    }

    private static PageRequest pageOf(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE), Sort.by("id").descending());
    }

    public void postMessage(Message messageRequest, String userEmail) {
        Message message = new Message(messageRequest.getTitle(), messageRequest.getQuestion());
        message.setUserEmail(userEmail);
        messageRepository.save(message);
    }

    public void putMessage(AdminQuestionRequest adminQuestionRequest, String userEmail) throws Exception {
        Optional<Message> message = messageRepository.findById(adminQuestionRequest.getId());

        if(!message.isPresent()) {
            throw new Exception("Message not found");
        }

        message.get().setAdminEmail(userEmail);
        message.get().setResponse(adminQuestionRequest.getResponse());
        message.get().setClosed(true);
        messageRepository.save(message.get());
    }
}
