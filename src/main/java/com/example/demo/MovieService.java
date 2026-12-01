package com.example.demo;

import com.example.demo.Movie;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MovieService {

    private List<Movie> movies = new ArrayList<>();

    public MovieService() {
        movies.add(new Movie(1L, "The Matrix", "Sci-Fi", 8.7));
        movies.add(new Movie(2L, "Finding Nemo", "Animation", 8.2));
        movies.add(new Movie(3L, "The Dark Knight", "Action", 9.0));
    }

    // Get all movies
    public List<Movie> getAllMovies() {
        return movies;
    }

    // Find a movie by its ID
    public Movie getMovieById(Long id) {
        for (Movie movie : movies) {
            if (movie.getId().equals(id)) {
                return movie;
            }
        }
        return null;
    }

    // Add a new movie
    public void addMovie(Movie movie) {
        movies.add(movie);
    }
}