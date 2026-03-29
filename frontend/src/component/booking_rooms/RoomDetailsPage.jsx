import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import ApiService from '../../service/ApiService';
import DatePicker from 'react-datepicker';
import "react-datepicker/dist/react-datepicker.css";

const RoomDetailsPage = () => {
    const navigate = useNavigate();
    const { roomId } = useParams();
    
    // Room & User State
    const [roomDetails, setRoomDetails] = useState(null);
    const [userProfile, setUserProfile] = useState(null);
    const [isLoading, setIsLoading] = useState(true);
    
    // Booking Form State
    const [checkInDate, setCheckInDate] = useState(null);
    const [checkOutDate, setCheckOutDate] = useState(null);
    const [numAdults, setNumAdults] = useState(1);
    const [numChildren, setNumChildren] = useState(0);
    
    // Calculation State
    const [totalPrice, setTotalPrice] = useState(0);
    const [totalGuests, setTotalGuests] = useState(1);
    const [showDatePicker, setShowDatePicker] = useState(false);
    
    // Feedback State
    const [showMessage, setShowMessage] = useState(false);
    const [confirmationCode, setConfirmationCode] = useState('');
    const [errorMessage, setErrorMessage] = useState('');

    // 1. Fetch Room and User Data
    useEffect(() => {
        const fetchData = async () => {
            try {
                setIsLoading(true);
                const roomRes = await ApiService.getRoomById(roomId);
                const userRes = await ApiService.getUserProfile();
                setRoomDetails(roomRes.room);
                setUserProfile(userRes.user);
            } catch (error) {
                setErrorMessage(error.response?.data?.message || error.message);
            } finally {
                setIsLoading(false);
            }
        };
        fetchData();
    }, [roomId]);

    // 2. Load Razorpay Script Efficiently
    const loadRazorpayScript = () => {
        return new Promise((resolve) => {
            const script = document.createElement("script");
            script.src = "https://checkout.razorpay.com/v1/checkout.js";
            script.onload = () => resolve(true);
            script.onerror = () => resolve(false);
            document.body.appendChild(script);
        });
    };

    const handleConfirmBooking = () => {
        if (!checkInDate || !checkOutDate) {
            setErrorMessage('Please select dates.');
            return;
        }
        const oneDay = 24 * 60 * 60 * 1000;
        const totalDays = Math.round(Math.abs((checkOutDate - checkInDate) / oneDay)) + 1;
        
        setTotalGuests(numAdults + numChildren);
        setTotalPrice(roomDetails.roomPrice * totalDays);
    };

    // 3. The Unified Payment & Booking Flow
    const handlePaymentAndBooking = async () => {
        try {
            const isScriptLoaded = await loadRazorpayScript();
            if (!isScriptLoaded) {
                setErrorMessage("Razorpay SDK failed to load. Are you online?");
                return;
            }

            const orderResponse = await ApiService.createRazorpayOrder(totalPrice);

            if (orderResponse.statusCode !== 200) {
            setErrorMessage(orderResponse.message);
            return;
        }

            // B. Configure Razorpay Options
            const options = {
                key: import.meta.env.VITE_RAZORPAY_KEY, // Replace with your Key ID
                amount: totalPrice,
                currency: "INR",
                name: "Luxury Hotel",
                description: `Booking for ${roomDetails.roomType}`,
                order_id:orderResponse.razorpayOrderId,
                handler: async (response) => {
                    // C. On Success, Verify and Save Booking
                    await finalizeBooking(response);
                },
                prefill: {
                    name: userProfile?.name || "",
                    email: userProfile?.email || "",
                    contact: userProfile?.phoneNumber || ""
                },
                theme: { color: "#3B82F6" }
            };

            const paymentObject = new window.Razorpay(options);
            paymentObject.open();

        } catch (error) {
            setErrorMessage("Payment initiation failed: " + error.message);
        }
    };

    const finalizeBooking = async (paymentResponse) => {
        try {
        const bookingData = {
        checkInDate: checkInDate.toISOString().split('T')[0],
        checkOutDate: checkOutDate.toISOString().split('T')[0],
        numOfAdults: parseInt(numAdults),
        numOfChildren: parseInt(numChildren),
        // MATCH THESE TO THE JAVA DTO EXACTLY
        razorpayPaymentId: paymentResponse.razorpay_payment_id,
        razorpayOrderId: paymentResponse.razorpay_order_id,
        razorpaySignature: paymentResponse.razorpay_signature
    };

            const response = await ApiService.bookRoom(roomId, userProfile.id, bookingData);
            
            if (response.statusCode === 200) {
                setConfirmationCode(response.bookingConfirmationCode);
                setShowMessage(true);
                setTimeout(() => navigate('/rooms'), 7000);
            }
        }catch (error) {
            console.error(error.response?.data);
            setErrorMessage(error.response?.data?.message || error.message);
}
    };

    if (isLoading) return <p className='room-detail-loading'>Loading...</p>;

    return (
        <div className="room-details-booking">
            {showMessage && (
                <p className="booking-success-message">
                    Booking successful! Code: {confirmationCode}.
                </p>
            )}
            {errorMessage && <p className="error-message">{errorMessage}</p>}

            <h2>{roomDetails.roomType}</h2>
            <img src={roomDetails.roomPhotoUrl} alt={roomDetails.roomType} className="room-details-image" />
            
            <div className="room-details-info">
                <p>Price: ${roomDetails.roomPrice} / night</p>
                <p>{roomDetails.description}</p>
            </div>

            <div className="booking-info">
                <button onClick={() => setShowDatePicker(!showDatePicker)}>
                    {showDatePicker ? "Close Picker" : "Book Now"}
                </button>

                {showDatePicker && (
                    <div className="date-picker-container">
                        <DatePicker 
                            selected={checkInDate} 
                            onChange={setCheckInDate} 
                            placeholderText="Check-in"
                        />
                        <DatePicker 
                            selected={checkOutDate} 
                            onChange={setCheckOutDate} 
                            minDate={checkInDate} 
                            placeholderText="Check-out"
                        />
                        <input type="number" value={numAdults} onChange={(e) => setNumAdults(e.target.value)} />
                        <button className="confirm-booking" onClick={handleConfirmBooking}>Confirm Price</button>
                    </div>
                )}

                {totalPrice > 0 && (
                    <div className="total-price">
                        <p>Total to Pay: ₹{totalPrice}</p>
                        <button onClick={handlePaymentAndBooking} className="accept-booking">
                            Pay & Confirm Booking
                        </button>
                    </div>
                )}
            </div>
        </div>
    );
};

export default RoomDetailsPage;