package com.priya.BMS.Service;


import com.priya.BMS.Dto.*;
import com.priya.BMS.exception.ResourceNotFoundException;
import com.priya.BMS.exception.SeatUnavailableException;
import com.priya.BMS.model.*;
import com.priya.BMS.repository.BookingRepository;
import com.priya.BMS.repository.ShowRepository;
import com.priya.BMS.repository.ShowSeatRepository;
import com.priya.BMS.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    ShowSeatRepository showSeatRepository;

    @Autowired
    private BookingRepository bookingRepository;

    public BookingDto createBooking( BookingRequestDto bookingRequest)
    {
        User user = userRepository.findById(bookingRequest.getUserId())
                .orElseThrow(()->new ResourceNotFoundException("User not found"));

        Show show = showRepository.findById(bookingRequest.getShowId())
                .orElseThrow(()->new ResourceNotFoundException("Show not found"));


        List<ShowSeat> selectedSeats = showSeatRepository.findAllById(bookingRequest.getSeatIds());

        for(ShowSeat seat:selectedSeats)
        {
            if(!"AVAILABLE".equals(seat.getStatus()))
            {
                throw new SeatUnavailableException("Seat "+seat.getSeat().getSeatNumber()+"is not available");
            }
            seat.setStatus("LOCKED");

        }
         showSeatRepository.saveAll(selectedSeats);

        Double totalAmount= selectedSeats.stream()
                .mapToDouble(ShowSeat::getPrice)
                .sum();


        //payment
        Payment payment = new Payment();
        payment.setAmount(totalAmount);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setPaymentMethod(bookingRequest.getPaymentMethod());
        payment.setStatus("SUCCESS");
        payment.setTransactionalId(UUID.randomUUID().toString());


        //booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingTime(LocalDateTime.now());
        booking.setStatus("CONFIRMED");
        booking.setBookingNumber(UUID.randomUUID().toString());
        booking.setPayment(payment);

        Booking saveBooking =  bookingRepository.save(booking);

        selectedSeats.forEach(seat -> {
            seat.setStatus("BOOKED");
            seat.setBooking(saveBooking);
        });
        showSeatRepository.saveAll(selectedSeats);
        return mapToBookingDto(saveBooking,selectedSeats);


    }


    public BookingDto getBookingById(Long id)
    {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Booking not found"));
       List<ShowSeat> seats =  showSeatRepository.findAll()
                .stream()
                .filter(seat -> seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
       return mapToBookingDto(booking,seats);

    }

    public BookingDto getBookingByNumber(String bookingNumber)
    {
        Booking booking = bookingRepository.findByBookingNumber(bookingNumber)
                .orElseThrow(()->new ResourceNotFoundException("Booking not found"));
        List<ShowSeat> seats =  showSeatRepository.findAll()
                .stream()
                .filter(seat -> seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                .collect(Collectors.toList());
        return mapToBookingDto(booking,seats);
    }

  private List <BookingDto> getBookingByUserId(Long userId)
    {
        List<Booking> bookings = bookingRepository.findByUserId(userId);
     return bookings.stream()
             .map(booking->{
                 List<ShowSeat> seats =  showSeatRepository.findAll()
                         .stream()
                         .filter(seat -> seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
                         .collect(Collectors.toList());
                 return mapToBookingDto(booking,seats);
             })
             .collect(Collectors.toList());
    }

    public BookingDto cancelBooking(Long id)
    {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("booking not found"));
        booking.setStatus("CANCELLED");

       List<ShowSeat> seats =  showSeatRepository.findAll()
               .stream()
               .filter(seat -> seat.getBooking()!=null && seat.getBooking().getId().equals(booking.getId()))
               .collect(Collectors.toList());

       seats.forEach(seat->{
           seat.setStatus("AVAILABLE");
           seat.setBooking(null);

       });
       if(booking.getPayment()!=null){
           booking.getPayment().setStatus("REFUNDED");
       }

       Booking updateBooking = bookingRepository.save(booking);
       showSeatRepository.saveAll(seats);

       return mapToBookingDto(updateBooking,seats);

    }





    private BookingDto  mapToBookingDto(Booking booking, List<ShowSeat> seats)
  {
     BookingDto bookingDto = new BookingDto();
     bookingDto.setId(booking.getId());
     bookingDto.setBookingNumber(booking.getBookingNumber());
     bookingDto.setBookingTime(booking.getBookingTime());
     bookingDto.setStatus(booking.getStatus());
     bookingDto.setTotalAmount(booking.getTotalAmount());


      //user
     UserDto userDto = new UserDto();
     userDto.setId(booking.getUser().getId());
     userDto.setEmail(booking.getUser().getEmail());
     userDto.setName(booking.getUser().getName());
     userDto.setPhoneNumber(booking.getUser().getPhoneNumber());
     bookingDto.setUser(userDto);

     ShowDto showDto = new ShowDto();
     showDto.setId(booking.getShow().getId());
     showDto.setStartTime(booking.getBookingTime());
     showDto.setEndTime(booking.getBookingTime());


     //movie

     MovieDto movieDto = new MovieDto();
     movieDto.setId(booking.getShow().getMovie().getId());
     movieDto.setTitle(booking.getShow().getMovie().getTitle());
     movieDto.setDescription(booking.getShow().getMovie().getDescription());
     movieDto.setLanguage(booking.getShow().getMovie().getLanguage());
     movieDto.setGenre(booking.getShow().getMovie().getGenre());
     movieDto.setDurationMins(booking.getShow().getMovie().getDurationMins());
     showDto.setMovie(movieDto);


      //screen
      ScreenDto screenDto = new ScreenDto();
     screenDto.setId(booking.getShow().getScreen().getId());
     screenDto.setName(booking.getShow().getScreen().getName());
     screenDto.setTotalSeats(booking.getShow().getScreen().getTotalSeats());



     //theater
       TheaterDto theaterDto = new TheaterDto();
       theaterDto.setId(booking.getShow().getScreen().getTheater().getId());
       theaterDto.setName(booking.getShow().getScreen().getTheater().getName());
       theaterDto.setCity(booking.getShow().getScreen().getTheater().getCity());
       theaterDto.setAddress(booking.getShow().getScreen().getTheater().getAddress());
       theaterDto.setTotalScreen(booking.getShow().getScreen().getTheater().getTotalScreen());

       screenDto.setTheater(theaterDto);
       showDto.setScreen(screenDto);
       bookingDto.setShow(showDto);




       List<ShowSeatDto>seatDtos = seats.stream()
               .map(seat->{
                   ShowSeatDto seatDto = new ShowSeatDto();
                   seatDto.setId(seat.getId());
                   seatDto.setStatus(seat.getStatus());
                   seatDto.setPrice(seat.getPrice());

                   SeatDto baseSeatDto = new SeatDto();
                   baseSeatDto.setId(seat.getId());
                   baseSeatDto.setSeatNumber(seat.getSeat().getSeatNumber());
                   baseSeatDto.setSeatType(seat.getSeat().getSeatType());
                   baseSeatDto.setBasePrice(seat.getSeat().getBasePrice());
                   seatDto.setSeat(baseSeatDto);
                   return seatDto;

               })
               .collect(Collectors.toList());
       bookingDto.setSeats(seatDtos);


       if(booking.getPayment()!=null){
           PaymentDto paymentDto = new PaymentDto();
           paymentDto.setId(booking.getPayment().getId());
           paymentDto.setAmount(booking.getPayment().getAmount());
           paymentDto.setPaymentMethod(booking.getPayment().getPaymentMethod());
           paymentDto.setPaymentTime(booking.getPayment().getPaymentTime());
           paymentDto.setStatus(booking.getPayment().getStatus());
           paymentDto.setTransactionalId(booking.getPayment().getTransactionalId());
           bookingDto.setPayment(paymentDto);
       }
           return bookingDto;


    }
}
