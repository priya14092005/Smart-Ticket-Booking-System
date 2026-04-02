package com.priya.BMS.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Table(name="payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String transactionalId;

    @Column(nullable = false)
    private String paymentMethod;

    @Column(nullable = false)
    private Double amount;


    @Column(nullable = false)
    private LocalDateTime paymentTime;


    @Column(nullable = false)
    private String status;  //success,failed,pending


    @OneToOne(mappedBy = "payment", cascade = CascadeType.ALL)
    private Booking booking;



}

