package com.priya.BMS.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="seats")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique=false)
    private String seatNumber; // gold, silver, platinum

    @Column(unique=false)
    private String seatType;

    @Column(unique=false)
    private Double basePrice;


    @ManyToOne
    @JoinColumn(name = "screen_id",nullable = false)
    private Screen screen;


}
