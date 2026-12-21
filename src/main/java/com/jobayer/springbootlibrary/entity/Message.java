package com.jobayer.springbootlibrary.entity;

import lombok.Data;

import jakarta.persistence.*;

@Entity
@Table(name = "message")
@Data
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "user_email")
    private String userEmail;

    @Column(name = "title")
    private String title;

    @Column(name = "question", columnDefinition = "text")
    private String question;

    @Column(name = "admin_email")
    private String adminEmail;

    @Column(name = "response", columnDefinition = "text")
    private String response;

    @Column(name = "closed")
    private boolean closed;

    /** False until an admin has seen the user's question. */
    @Column(name = "admin_read", nullable = false)
    private boolean adminRead = false;

    /** False while an admin response is waiting for the user to see it. */
    @Column(name = "user_read", nullable = false)
    private boolean userRead = true;

    public Message() {}

    public Message(String title, String question) {
        this.title = title;
        this.question = question;
    }
}
