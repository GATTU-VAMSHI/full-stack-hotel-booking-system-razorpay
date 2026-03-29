package com.vamshi.luxuryhotel.service.interfac;

import com.vamshi.luxuryhotel.dto.BookingWithPaymentRequest;
import com.vamshi.luxuryhotel.dto.Response;

public interface IBookingService {

    Response saveBooking(Long roomId, Long userId, BookingWithPaymentRequest bookingRequest);

    Response findBookingByConfirmationCode(String confirmationCode);

    Response getAllBookings();

    Response cancelBooking(Long bookingId);

}
