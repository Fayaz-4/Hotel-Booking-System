package com.example.hotelbooking.service;

import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.example.hotelbooking.config.RazorpayProperties;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class RazorpayClientService {

    private final RazorpayClient razorpayClient;

    public RazorpayClientService(RazorpayProperties razorpayProperties) throws RazorpayException {
        this.razorpayClient = new RazorpayClient(
                razorpayProperties.getKey().getId(),
                razorpayProperties.getKey().getSecret()
        );
    }


    public Order createOrder(long amountInPaise, String currency) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", currency);
        orderRequest.put("payment_capture", 1);

        return razorpayClient.orders.create(orderRequest);
    }
}



