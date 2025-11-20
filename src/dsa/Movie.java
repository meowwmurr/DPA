package dsa;

public class Movie {
    private final int id;
    private final String title;
    private final java.time.LocalDate releaseDate;
    private final double voteAverage;

    public Movie(int id, String title, java.time.LocalDate releaseDate, double voteAverage) {
        this.id = id;
        this.title = title;
        this.releaseDate = releaseDate;
        this.voteAverage = voteAverage;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public java.time.LocalDate getReleaseDate() {
        return releaseDate;
    }

    public double getVoteAverage() {
        return voteAverage;
    }
}
