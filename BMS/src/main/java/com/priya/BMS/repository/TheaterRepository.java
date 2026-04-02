package com.priya.BMS.repository;

import com.priya.BMS.model.Theater;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface TheaterRepository extends JpaRepository<Theater, Long>
{
    List<Theater> findByCity(String movieId);
}
