package com.priya.BMS.repository;

import com.priya.BMS.model.ShowSeat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat,Long>
{
    List<ShowSeat> findByShowId(Long movieId);


    List<ShowSeat> findByShowIdAndStatus(Long showId, String status);
}
