package com.gowatch.repository;

import com.gowatch.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import com.gowatch.entity.Movie;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository <Movie, Long> {
    Optional<Movie> findById (Long movie_id);
}
