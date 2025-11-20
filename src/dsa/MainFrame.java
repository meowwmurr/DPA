package dsa;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MainFrame extends JFrame {

    private final MovieIndex movieIndex;

    private JTextField tfDateFrom;
    private JTextField tfDateTo;
    private JTextField tfVoteFrom;
    private JTextField tfVoteTo;
    private JCheckBox cbFilterDate;
    private JCheckBox cbFilterVote;
    private JTable table;

    public MainFrame(MovieIndex movieIndex) {
        super("Horror Movies Search");
        this.movieIndex = movieIndex;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        initUi();
    }

    private void initUi() {
        JPanel filters = new JPanel(new GridLayout(3, 1));

        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbFilterDate = new JCheckBox("Filter by release_date");
        tfDateFrom = new JTextField(10);
        tfDateTo = new JTextField(10);
        datePanel.add(cbFilterDate);
        datePanel.add(new JLabel("From (YYYY-MM-DD):"));
        datePanel.add(tfDateFrom);
        datePanel.add(new JLabel("To:"));
        datePanel.add(tfDateTo);

        JPanel votePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbFilterVote = new JCheckBox("Filter by vote_average");
        tfVoteFrom = new JTextField(5);
        tfVoteTo = new JTextField(5);
        votePanel.add(cbFilterVote);
        votePanel.add(new JLabel("From:"));
        votePanel.add(tfVoteFrom);
        votePanel.add(new JLabel("To:"));
        votePanel.add(tfVoteTo);

        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> performSearch());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(btnSearch);

        filters.add(datePanel);
        filters.add(votePanel);
        filters.add(buttonPanel);

        table = new JTable();
        table.setModel(new DefaultTableModel(
                new Object[]{"ID", "Title", "Release date", "Vote average"}, 0));

        JScrollPane scrollPane = new JScrollPane(table);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(filters, BorderLayout.NORTH);
        getContentPane().add(scrollPane, BorderLayout.CENTER);
    }

    private void performSearch() {
        boolean useDate = cbFilterDate.isSelected();
        boolean useVote = cbFilterVote.isSelected();

        java.util.List<Movie> result;

        try {
            if (useDate && !useVote) {
                LocalDate from = LocalDate.parse(tfDateFrom.getText().trim());
                LocalDate to = LocalDate.parse(tfDateTo.getText().trim());
                result = movieIndex.searchByDateRange(from, to);
            } else if (!useDate && useVote) {
                double from = Double.parseDouble(tfVoteFrom.getText().trim());
                double to = Double.parseDouble(tfVoteTo.getText().trim());
                result = movieIndex.searchByVoteRange(from, to);
            } else if (useDate && useVote) {
                LocalDate fromDate = LocalDate.parse(tfDateFrom.getText().trim());
                LocalDate toDate = LocalDate.parse(tfDateTo.getText().trim());
                double fromVote = Double.parseDouble(tfVoteFrom.getText().trim());
                double toVote = Double.parseDouble(tfVoteTo.getText().trim());
                result = movieIndex.searchByDateAndVote(fromDate, toDate, fromVote, toVote);
            } else {
                result = new java.util.ArrayList<>(movieIndex.getById().values());
            }

            updateTable(result);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error parsing input: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTable(List<Movie> movies) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (Movie m : movies) {
            model.addRow(new Object[]{
                    m.getId(),
                    m.getTitle(),
                    m.getReleaseDate(),
                    m.getVoteAverage()
            });
        }
    }
}
