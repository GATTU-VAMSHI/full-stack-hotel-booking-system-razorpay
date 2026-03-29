package com.vamshi.luxuryhotel.service.interfac;

import com.vamshi.luxuryhotel.dto.LoginRequest;
import com.vamshi.luxuryhotel.dto.Response;
import com.vamshi.luxuryhotel.entity.User;

public interface IUserService {
    Response register(User user);

    Response login(LoginRequest loginRequest);

    Response getAllUsers();

    Response getUserBookingHistory(String userId);

    Response deleteUser(String userId);

    Response getUserById(String userId);

    Response getMyInfo(String email);

}
