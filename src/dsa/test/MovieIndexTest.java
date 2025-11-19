package test;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MovieIndexTest {

    // создаём мини-CSV в формате, который ожидает MovieIndex
    private File createTempCsv() throws Exception {
        File tempFile = Files.createTempFile("horror_movies_test", ".csv").toFile();
        tempFile.deleteOnExit();

        try (FileWriter fw = new FileWriter(tempFile)) {
            // заголовок строго с нужными именами колонок
            fw.write("id,title,release_date,vote_average\n");
            fw.write("\"1\",\"Movie A\",\"2020-01-01\",\"5.5\"\n");
            fw.write("\"2\",\"Movie B\",\"2020-02-01\",\"6.7\"\n");
            fw.write("\"3\",\"Movie C\",\"2020-03-01\",\"8.0\"\n");
        }

        return tempFile;
    }

    // проверяем первичный индекс: словарь id -> Movie
    @Test
    void loadFromCsv_buildsPrimaryIndexById() throws Exception {
        File csv = createTempCsv();

        MovieIndex index = new MovieIndex();
        index.loadFromCsv(csv.getAbsolutePath());

        Map<Integer, Movie> byId = index.getById();

        assertEquals(3, byId.size());

        Movie m1 = byId.get(1);
        Movie m2 = byId.get(2);
        Movie m3 = byId.get(3);

        assertNotNull(m1);
        Assertions.assertEquals("Movie A", m1.getTitle());
        Assertions.assertEquals(LocalDate.parse("2020-01-01"), m1.getReleaseDate());
        Assertions.assertEquals(5.5, m1.getVoteAverage(), 1e-9);

        assertNotNull(m2);
        Assertions.assertEquals("Movie B", m2.getTitle());

        assertNotNull(m3);
        Assertions.assertEquals("Movie C", m3.getTitle());
    }

    // диапазонный поиск только по release_date
    @Test
    void searchByDateRange_onlyDateFilter() throws Exception {
        File csv = createTempCsv();

        MovieIndex index = new MovieIndex();
        index.loadFromCsv(csv.getAbsolutePath());

        List<Movie> result = index.searchByDateRange(
                LocalDate.parse("2020-01-15"),
                LocalDate.parse("2020-02-15")
        );

        // по дате 2020-01-15..2020-02-15 попадает только Movie B (2020-02-01)
        assertEquals(1, result.size());
        Assertions.assertEquals("Movie B", result.get(0).getTitle());
    }

    // диапазонный поиск только по vote_average
    @Test
    void searchByVoteRange_onlyVoteFilter() throws Exception {
        File csv = createTempCsv();

        MovieIndex index = new MovieIndex();
        index.loadFromCsv(csv.getAbsolutePath());

        List<Movie> result = index.searchByVoteRange(6.0, 8.5);

        // по рейтингу 6.0..8.5 попадают Movie B (6.7) и Movie C (8.0)
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(m -> m.getTitle().equals("Movie B")));
        assertTrue(result.stream().anyMatch(m -> m.getTitle().equals("Movie C")));
    }

    // диапазонный поиск сразу по обеим колонкам: пересечение результатов
    @Test
    void searchByDateAndVote_bothFiltersIntersection() throws Exception {
        File csv = createTempCsv();

        MovieIndex index = new MovieIndex();
        index.loadFromCsv(csv.getAbsolutePath());

        List<Movie> result = index.searchByDateAndVote(
                LocalDate.parse("2019-12-31"), LocalDate.parse("2020-12-31"), // по дате все три
                6.0, 7.0                                                      // по рейтингу только Movie B
        );

        // пересечение = только Movie B
        assertEquals(1, result.size());
        Assertions.assertEquals("Movie B", result.get(0).getTitle());
    }
}
