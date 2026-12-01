
package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.Assertions;

@SpringBootTest
class MovieServiceTest {

    @Autowired
    private MovieService movieService;

    @Test
    void getAllMovies_ShouldReturnList() {
        var movies = movieService.getAllMovies();

        Assertions.assertFalse(movies.isEmpty());
    }

    @Test
    void getMovieById_ShouldReturnCorrectMovie() {
        Movie movie = movieService.getMovieById(1L);

        Assertions.assertNotNull(movie);
        Assertions.assertEquals("The Matrix", movie.getTitle());
    }

    @Test
    void addMovie_ShouldIncreaseMovieCount() {
        int originalCount = movieService.getAllMovies().size();

        Movie newMovie = new Movie(4L, "Inception", "Sci-Fi", 8.8);
        movieService.addMovie(newMovie);

        Assertions.assertEquals(
                originalCount + 1,
                movieService.getAllMovies().size()
        );
    }
}
