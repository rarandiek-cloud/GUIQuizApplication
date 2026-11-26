package com.quizapp.gui;

import com.quizapp.model.QuizResult;
import com.quizapp.model.User;
import com.quizapp.util.ResultFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Table of the logged-in user's previous quiz results, read from the database.
 */
public class HistoryScreen extends BaseScreen {

    private static final String[] COLUMNS =
            {"ID", "Date", "Topic", "Total", "Correct", "Wrong", "Score %"};
    private static final int[] COLUMN_WIDTHS = {40, 150, 290, 60, 70, 65, 75};

    private final JLabel subtitle = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public HistoryScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.header(new JLabel("My Results"), subtitle), BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setFont(UiStyle.BODY_FONT);
        table.setRowHeight(26);
        table.getTableHeader().setFont(UiStyle.BODY_FONT);
        table.setFillsViewportHeight(true);
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        JButton back = UiStyle.button("Back to Menu");
        back.addActionListener(e -> app.showMainMenu());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 16));
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public String screenName() {
        return "history";
    }

    @Override
    public void onShow() {
        User user = context().getCurrentUser();
        model.setRowCount(0);

        List<QuizResult> results = callSafely("Loading your results",
                () -> context().getQuizResultDao().findByUserId(user.getUserId())).orElse(List.of());

        for (QuizResult r : results) {
            model.addRow(new Object[]{
                    r.getResultId(),
                    ResultFormatter.formatDate(r.getAttemptDate()),
                    r.getTopicName(),
                    r.getTotalQuestionsAttempted(),
                    r.getCorrectAnswers(),
                    r.getWrongAnswers(),
                    String.format("%.1f", r.getPercentage())
            });
        }
        subtitle.setText(user.getName() + " - " + results.size() + " attempt(s)");
    }
}
