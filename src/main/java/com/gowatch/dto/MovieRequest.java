package com.gowatch.dto;

import lombok.Data;

@Data
public class MovieRequest {
    private String title;
    private String description;
    private Integer price;
    private String poster_url;
}
