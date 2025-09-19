package com.gowatch.dto;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class MovieResponse {
    private Long movie_id;
    private String title;
    private String description;
    private Integer price;
    private String poster_url;
}
