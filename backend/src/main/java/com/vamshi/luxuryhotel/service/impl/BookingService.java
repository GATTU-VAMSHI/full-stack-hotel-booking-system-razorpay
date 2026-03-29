package com.vamshi.luxuryhotel.service.impl;

import com.vamshi.luxuryhotel.dto.BookingDTO;
import com.vamshi.luxuryhotel.dto.BookingWithPaymentRequest; // DTO we created earlier
import com.vamshi.luxuryhotel.dto.Response;
import com.vamshi.luxuryhotel.entity.Booking;
import com.vamshi.luxuryhotel.entity.Room;
import com.vamshi.luxuryhotel.entity.User;
import com.vamshi.luxuryhotel.exception.OurException;
import com.vamshi.luxuryhotel.repo.BookingRepository;
import com.vamshi.luxuryhotel.repo.RoomRepository;
import com.vamshi.luxuryhotel.repo.UserRepository;
import com.vamshi.luxuryhotel.service.PaymentService; // Inject your new PaymentService
import com.vamshi.luxuryhotel.service.interfac.IBookingService;
import com.vamshi.luxuryhotel.service.interfac.IRoomService;
import com.vamshi.luxuryhotel.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookingService implements IBookingService {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private IRoomService roomService;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PaymentService paymentService; // Added to verify signature
    // --- Keep existing methods as they are ---

    @Override
    public Response saveBooking(Long roomId, Long userId, BookingWithPaymentRequest request) {

        Response response = new Response();

        try {
            // 1. Verify Payment Signature using your PaymentService
            boolean isPaymentValid = paymentService.verifySignature(
                    request.getRazorpayOrderId(),
                    request.getRazorpayPaymentId(),
                    request.getRazorpaySignature()
            );

            if (!isPaymentValid) {
                throw new OurException("Payment verification failed! Security Alert.");
            }

            // 2. Parse Dates (Frontend sends YYYY-MM-DD string)
            LocalDate checkInDate = LocalDate.parse(request.getCheckInDate());
            LocalDate checkOutDate = LocalDate.parse(request.getCheckOutDate());

            if (checkOutDate.isBefore(checkInDate)) {
                throw new IllegalArgumentException("Check in date must come after check out date");
            }

            // 3. Fetch Entities
            Room room = roomRepository.findById(roomId).orElseThrow(() -> new OurException("Room Not Found"));
            User user = userRepository.findById(userId).orElseThrow(() -> new OurException("User Not Found"));

            // 4. Check Availability (Passing Parsed Dates)
            List<Booking> existingBookings = room.getBookings();
            if (!roomIsAvailable(checkInDate, checkOutDate, existingBookings)) {
                throw new OurException("Room not Available for selected date range");
            }

            // 5. Build and Save Entity
            Booking booking = new Booking();
            booking.setCheckInDate(checkInDate);
            booking.setCheckOutDate(checkOutDate);
            booking.setNumOfAdults(request.getNumOfAdults());
            booking.setNumOfChildren(request.getNumOfChildren());
            booking.setRoom(room);
            booking.setUser(user);

            // Generate Confirmation Code
            String bookingConfirmationCode = Utils.generateRandomConfirmationCode(10);
            booking.setBookingConfirmationCode(bookingConfirmationCode);

            // Optional: Store paymentId in booking entity if your DB has the column
            // booking.setPaymentId(request.getRazorpayPaymentId());

            bookingRepository.save(booking);

            // 6. Final Success Response
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setBookingConfirmationCode(bookingConfirmationCode);

        } catch (OurException e) {
            response.setStatusCode(400); // Changed to 400 for business logic errors
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Saving a booking: " + e.getMessage());
        }
        return response;
    }

    /**
     * Efficient Room Availability Logic
     */
    private boolean roomIsAvailable(LocalDate checkInDate, LocalDate checkOutDate, List<Booking> existingBookings) {
        return existingBookings.stream()
                .noneMatch(existingBooking ->
                        checkInDate.isBefore(existingBooking.getCheckOutDate()) &&
                                checkOutDate.isAfter(existingBooking.getCheckInDate())
                );
    }



    @Override
    public Response findBookingByConfirmationCode(String confirmationCode) {
        Response response = new Response();
        try {
            Booking booking = bookingRepository.findByBookingConfirmationCode(confirmationCode).orElseThrow(() -> new OurException("Booking Not Found"));
            BookingDTO bookingDTO = Utils.mapBookingEntityToBookingDTOPlusBookedRooms(booking, true);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setBooking(bookingDTO);
        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Finding a booking: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response getAllBookings() {
        Response response = new Response();
        try {
            List<Booking> bookingList = bookingRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
            List<BookingDTO> bookingDTOList = Utils.mapBookingListEntityToBookingListDTO(bookingList);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setBookingList(bookingDTOList);
        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Getting all bookings: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response cancelBooking(Long bookingId) {
        Response response = new Response();
        try {
            bookingRepository.findById(bookingId).orElseThrow(() -> new OurException("Booking Does Not Exist"));
            bookingRepository.deleteById(bookingId);
            response.setStatusCode(200);
            response.setMessage("successful");
        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error Cancelling a booking: " + e.getMessage());
        }
        return response;
    }
}
