package com.example.bankcards.dto;

import java.math.BigDecimal;

public class CreateCardRequest {

    public Long userId;
    public String cardNumber;
    public String expirationDate;
    public String status;
    public BigDecimal balance;

}
