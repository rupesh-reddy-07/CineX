package cinex.multiplex;

public class Movie {

    private final String title;
    private final String genre;
    private final String certification;
    private final double imdbRating;
    private final int duration;
    private final String language;
    private final boolean is3D;

    private static final String[][] MOVIE_DATA = {
            { "GaayaPadda Simham", "Action", "UA", "4.5", "160", "Telugu", "false" },
            { "AVATAR: The Way of Water", "Sci-Fi", "UA", "4.8", "192", "English", "true" },
            { "JAWAN", "Action", "UA", "4.3", "169", "Hindi", "false" },
            { "ANIMAL", "Drama", "A", "4.2", "201", "Hindi", "false" },
            { "SALAAR", "Action", "UA", "4.6", "175", "Telugu", "false" },
            { "KALKI 2898 AD", "Sci-Fi", "UA", "4.7", "180", "Telugu", "false" }, };

    public Movie(String title, String genre, String cert, double rating, int duration, String language,
            boolean is3D) {
        this.title = title;
        this.genre = genre;
        this.certification = cert;
        this.imdbRating = rating;
        this.duration = duration;
        this.language = language;
        this.is3D = is3D;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getCertification() {
        return certification;
    }

    public double getImdbRating() {
        return imdbRating;
    }

    public int getDuration() {
        return duration;
    }

    public String getLanguage() {
        return language;
    }

    public boolean is3D() {
        return is3D;
    }

    public String getStarRating() {
        StringBuilder sb = new StringBuilder();
        int full = (int) imdbRating;
        boolean half = (imdbRating - full) >= 0.5;
        for (int i = 0; i < full; i++)
            sb.append("*");
        if (half)
            sb.append("+");
        return sb.toString();
    }

    public static Movie[] getAllMovies() {
        Movie[] movies = new Movie[MOVIE_DATA.length];
        for (int i = 0; i < MOVIE_DATA.length; i++) {
            movies[i] = new Movie(MOVIE_DATA[i][0], MOVIE_DATA[i][1], MOVIE_DATA[i][2],
                    Double.parseDouble(MOVIE_DATA[i][3]), Integer.parseInt(MOVIE_DATA[i][4]),
                    MOVIE_DATA[i][5], Boolean.parseBoolean(MOVIE_DATA[i][6]));
        }
        return movies;
    }
}
