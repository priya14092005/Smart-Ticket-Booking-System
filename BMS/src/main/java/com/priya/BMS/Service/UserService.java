package com.priya.BMS.Service;

import com.priya.BMS.Dto.UserDto;
import com.priya.BMS.exception.ResourceNotFoundException;
import com.priya.BMS.model.User;
import com.priya.BMS.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

public class UserService {

    @Autowired
    private UserRepository userRepository;


    private UserDto createUser(UserDto userDto)
    {
        User user =mapToEntity(userDto);
       User savedUser =  userRepository.save(user);
       return mapToDto(savedUser);
    }

    public UserDto getUserByID(Long id)
    {
        User user = userRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("User not found with id: " +id));
        return mapToDto(user);
    }

    public List<UserDto> getAllUsers()
    {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    //update user
    //delete user



    private User mapToEntity(UserDto userDto) {
        User user = new User();
        user.setEmail(userDto.getEmail());
        user.setName(userDto.getName());
        user.setPhoneNumber(userDto.getPhoneNumber());
        return  user;
    }

    private UserDto mapToDto(User user)
    {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setEmail(user.getEmail());
        userDto.setEmail(user.getEmail());
        userDto.setPhoneNumber(user.getPhoneNumber());
        return userDto;

    }

}
