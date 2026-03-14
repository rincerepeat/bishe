package com.org.airagagent.ugc.dto;

import lombok.Data;

@Data
public class BookingRequest {
    private String date;
    private String time;
    private int people;
}
