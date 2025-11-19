import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

public class MovieIndex {

    private final Map<Integer, Movie> byId = new HashMap<>();
    private final AVLTree<LocalDate> indexByDate = new AVLTree<>();
    private final AVLTree<Double> indexByVote = new AVLTree<>();

    // индексы колонок в CSV
    private int idIndex = -1;
    private int titleIndex = -1;
    private int dateIndex = -1;
    private int voteIndex = -1;

    public void loadFromCsv(String fileName) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String header = br.readLine(); // читаем заголовок
            if (header == null) {
                return;
            }

            String[] headerParts = header.split(",", -1);
            detectColumns(headerParts);  // определяем, где какие поля

            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                int neededLen = Math.max(Math.max(idIndex, titleIndex),
                        Math.max(dateIndex, voteIndex)) + 1;
                if (parts.length < neededLen) {
                    continue;
                }

                try {
                    String rawId = unquote(parts[idIndex].trim());
                    if (rawId.isEmpty()) {
                        continue;
                    }
                    int id = Integer.parseInt(rawId);

                    String title = unquote(parts[titleIndex].trim());

                    LocalDate date = null;
                    String rawDate = unquote(parts[dateIndex].trim());
                    if (!rawDate.isEmpty() && !"null".equalsIgnoreCase(rawDate)) {
                        date = LocalDate.parse(rawDate);
                    }

                    double vote = 0.0;
                    String rawVote = unquote(parts[voteIndex].trim());
                    if (!rawVote.isEmpty() && !"null".equalsIgnoreCase(rawVote)) {
                        vote = Double.parseDouble(rawVote);
                    }

                    Movie movie = new Movie(id, title, date, vote);
                    byId.put(id, movie);

                    if (date != null) {
                        indexByDate.insert(date, id);
                    }
                    indexByVote.insert(vote, id);

                } catch (Exception e) {
                    // пропускаем проблемную строку, но не падаем
                    e.printStackTrace();
                }
            }
        }
    }

    // определяем индексы колонок по заголовку
    private void detectColumns(String[] headerParts) {
        for (int i = 0; i < headerParts.length; i++) {
            String name = unquote(headerParts[i].trim()).toLowerCase(Locale.ROOT);
            switch (name) {
                case "id":
                    idIndex = i;
                    break;
                case "title":
                    titleIndex = i;
                    break;
                case "release_date":
                    dateIndex = i;
                    break;
                case "vote_average":
                    voteIndex = i;
                    break;
                default:
                    // другие колонки игнорируем
                    break;
            }
        }
        if (idIndex < 0 || titleIndex < 0 || dateIndex < 0 || voteIndex < 0) {
            throw new IllegalStateException("Cannot find required columns in CSV header");
        }
    }

    // снятие внешних кавычек "..."
    private static String unquote(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    public Map<Integer, Movie> getById() {
        return byId;
    }

    public AVLTree<LocalDate> getIndexByDate() {
        return indexByDate;
    }

    public AVLTree<Double> getIndexByVote() {
        return indexByVote;
    }

    // диапазон только по дате
    public List<Movie> searchByDateRange(LocalDate from, LocalDate to) {
        List<Integer> ids = indexByDate.rangeQuery(from, to);
        List<Movie> result = new ArrayList<>();
        for (int id : ids) {
            Movie m = byId.get(id);
            if (m != null) {
                result.add(m);
            }
        }
        return result;
    }

    // диапазон только по рейтингу
    public List<Movie> searchByVoteRange(double from, double to) {
        List<Integer> ids = indexByVote.rangeQuery(from, to);
        List<Movie> result = new ArrayList<>();
        for (int id : ids) {
            Movie m = byId.get(id);
            if (m != null) {
                result.add(m);
            }
        }
        return result;
    }

    // диапазон по обоим полям: пересечение ID
    public List<Movie> searchByDateAndVote(LocalDate fromDate, LocalDate toDate,
                                           double fromVote, double toVote) {
        List<Integer> idsDate = indexByDate.rangeQuery(fromDate, toDate);
        List<Integer> idsVote = indexByVote.rangeQuery(fromVote, toVote);

        Set<Integer> setVote = new HashSet<>(idsVote);
        List<Movie> result = new ArrayList<>();
        for (int id : idsDate) {
            if (setVote.contains(id)) {
                Movie m = byId.get(id);
                if (m != null) {
                    result.add(m);
                }
            }
        }
        return result;
    }
}
