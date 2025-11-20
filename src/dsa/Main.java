package dsa;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            MovieIndex index = new MovieIndex();
            try {
                index.loadFromCsv("horror_movies.csv");
            } catch (Exception e) {
                e.printStackTrace();
                javax.swing.JOptionPane.showMessageDialog(
                        null,
                        "Error loading horror_movies.csv: " + e.getMessage(),
                        "Error",
                        javax.swing.JOptionPane.ERROR_MESSAGE
                );
            }

            MainFrame frame = new MainFrame(index);
            frame.setVisible(true);
        });
    }
}
