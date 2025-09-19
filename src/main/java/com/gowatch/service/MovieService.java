package com.gowatch.service;

import com.gowatch.entity.Movie;
import com.gowatch.dto.MovieRequest;
import com.gowatch.dto.MovieResponse;
import com.gowatch.repository.MovieRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {
    private final MovieRepository movieRepository;

    public MovieResponse addMovie(MovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setPrice(request.getPrice());
        movie.setPoster_url(request.getPoster_url());

        Movie savedMovie = movieRepository.save(movie);

        return new MovieResponse(
                savedMovie.getMovie_id(),
                savedMovie.getTitle(),
                savedMovie.getDescription(),
                savedMovie.getPrice(),
                savedMovie.getPoster_url()
        );
    }

    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(item -> new MovieResponse(
                        item.getMovie_id(),
                        item.getTitle(),
                        item.getDescription(),
                        item.getPrice(),
                        item.getPoster_url()
                ))
                .collect(Collectors.toList());
    }

    public MovieResponse getMovieById(Long movie_id) {
        Movie movie = movieRepository.findById(movie_id)
                .orElseThrow(() -> new RuntimeException("Movie not found with id: " + movie_id));

        return new MovieResponse(
                movie.getMovie_id(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getPrice(),
                movie.getPoster_url()
        );
    }

}
