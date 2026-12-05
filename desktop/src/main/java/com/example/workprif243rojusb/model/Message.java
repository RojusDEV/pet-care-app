package com.example.workprif243rojusb.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected int id;
    protected String messageTitle;
    @Column(length = 2000)
    protected String messageBody;

    protected LocalDateTime dataCreated;
    protected LocalDateTime readAt;
    protected boolean edited;
    protected LocalDateTime dateEdited;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    protected User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    protected User receiver;

    @ManyToOne
    @JoinColumn(name = "reservation_id")
    protected Reservation reservation;

    public Message(User sender, User receiver, Reservation reservation, String messageBody) {
        this.sender = sender;
        this.receiver = receiver;
        this.reservation = reservation;
        this.messageBody = messageBody;
        this.dataCreated = LocalDateTime.now();
    }

    public boolean isRead() {
        return readAt != null;
    }

    @Override
    public String toString() {
        return (isRead() ? "" : "● ") + (sender != null ? sender.getUsername() : "?") + ": " + messageBody;
    }
}
