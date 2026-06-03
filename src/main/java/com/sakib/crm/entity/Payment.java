package com.sakib.crm.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double amount;

    private String paymentStatus;   // CREATED / SUCCESS / FAILED

    private String paymentMethod;   // CARD / UPI / NETBANKING

    private String transactionId;   // From payment gateway

    private String gatewayName;     // Razorpay / Stripe

    private LocalDateTime paymentDate;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;
}
