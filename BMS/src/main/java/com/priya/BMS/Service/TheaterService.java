package com.priya.BMS.Service;


import com.priya.BMS.Dto.TheaterDto;
import com.priya.BMS.exception.ResourceNotFoundException;
import com.priya.BMS.model.Theater;
import com.priya.BMS.repository.TheaterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TheaterService {

    @Autowired
    private TheaterRepository theaterRepository;


    public TheaterDto createTheater(TheaterDto theaterDto)
    {
        Theater theater = mapToEntity(theaterDto);
           Theater savedTheater = theaterRepository.save(theater);
        return mapToDto(savedTheater);
    }

    private TheaterDto getTheaterById(Long id)
    {
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Theater not found with this id: "+id));
        return mapToDto(theater);
    }

    private List<TheaterDto> getAllTheaters()
    {
        List<Theater> theaters = theaterRepository.findAll();
        return theaters.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }


    private List<TheaterDto> getAllTheaterByCity(String city)
    {
        List<Theater> theaters = theaterRepository.findByCity(city);
        return theaters.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    //update theater
    //delete theater




    private TheaterDto mapToDto(Theater theater)
    {
        TheaterDto theaterDto = new TheaterDto();
        theaterDto.setId(theaterDto.getId());
        theaterDto.setName(theater.getName());
        theaterDto.setCity(theater.getCity());
        theaterDto.setAddress(theater.getAddress());
        theaterDto.setTotalScreen(theater.getTotalScreen());
        return theaterDto;
    }





    private Theater mapToEntity(TheaterDto theaterDto) {
        Theater theater = new Theater();
        theater.setName(theaterDto.getName());
        theater.setName(theaterDto.getAddress());
        theater.setCity(theaterDto.getCity());
        theater.setTotalScreen(theaterDto.getTotalScreen());
        return theater;

    }

}
