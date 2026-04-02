package com.priya.BMS.controller;


import com.priya.BMS.Dto.BookingDto;
import com.priya.BMS.Dto.BookingRequestDto;
import com.priya.BMS.Dto.MovieDto;
import com.priya.BMS.Service.MovieService;
import com.priya.BMS.model.Movie;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MoviesController {

    @Autowired
    private MovieService movieService;


    @PostMapping
    public ResponseEntity<MovieDto> createMovie(@Valid @RequestBody MovieDto movieDto)
    {
        return new ResponseEntity<>(movieService.createMovie(movieDto), HttpStatus.CREATED);
    }


    @GetMapping("/{id}")
    public  ResponseEntity<MovieDto> getMovieById(@PathVariable Long id)
    {
        return new ResponseEntity<>(movieService.getMovieById(id), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<MovieDto>> getAllMovies()
    {
        return ResponseEntity.ok(movieService.getAllMovies());
    }




}
