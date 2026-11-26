package com.quizapp.gui;

import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.model.QuizResult;
import com.quizapp.model.User;
import com.quizapp.util.ResultFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.util.List;
import java.util.Set;

/**
 * Table of the logged-in user's previous quiz results, read from the database.
 */
public class HistoryScreen extends BaseScreen {

    private static final String[] COLUMNS =
            {"ID", "Date", "Topic", "Questions", "Correct", "Wrong", "Score"};
    private static final int[] COLUMN_WIDTHS = {48, 150, 280, 90, 80, 70, 80};
    /** Columns holding numbers: right-aligned, as are their headers. */
    private static final Set<Integer> NUMERIC_COLUMNS = Set.of(0, 3, 4, 5, 6);

    private static final String TABLE = "table";
    private static final String EMPTY = "empty";

    private final JLabel subtitle = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final CardLayout contentCards = new CardLayout();
    private final JPanel content = UiStyle.transparent(contentCards);

    public HistoryScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.pageHeader(new JLabel("My results"), subtitle), BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(COLUMN_WIDTHS[i]);
            int alignment = NUMERIC_COLUMNS.contains(i) ? SwingConstants.RIGHT : SwingConstants.LEADING;
            if (alignment == SwingConstants.RIGHT) {
                DefaultTableCellRenderer cells = new DefaultTableCellRenderer();
                cells.setHorizontalAlignment(SwingConstants.RIGHT);
                column.setCellRenderer(cells);
            }
            // The header's default renderer is one shared label, so every column sets its own
            // alignment. It is looked up on each call, so it survives a theme switch.
            column.setHeaderRenderer((t, value, selected, focused, row, col) -> {
                Component c = t.getTableHeader().getDefaultRenderer()
                        .getTableCellRendererComponent(t, value, selected, focused, row, col);
                if (c instanceof JLabel label) {
                    label.setHorizontalAlignment(alignment);
                }
                return c;
            });
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        // Repaint instead of copying pixels when scrolling, so the card's rounded clip always applies
        scroll.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);

        JPanel empty = UiStyle.transparent(new BorderLayout());
        empty.setBorder(BorderFactory.createEmptyBorder(48, 24, 48, 24));
        JLabel emptyText = UiStyle.label("No results yet. Finish a quiz and it will show up here.",
                PurrimerFonts.bodyMedium(), "muted");
        emptyText.setHorizontalAlignment(SwingConstants.CENTER);
        empty.add(emptyText);

        content.add(scroll, TABLE);
        content.add(empty, EMPTY);

        CardPanel card = new CardPanel();
        card.setContent(content, 0);

        JPanel center = UiStyle.transparent(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(8, UiStyle.GUTTER - 3, 0, UiStyle.GUTTER - 3));
        center.add(card);
        add(center, BorderLayout.CENTER);

        JButton back = UiStyle.primaryButton("Back to menu");
        back.addActionListener(e -> app.showMainMenu());
        add(UiStyle.footer(new JComponent[0], back), BorderLayout.SOUTH);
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
                    String.format("%.1f%%", r.getPercentage())
            });
        }
        contentCards.show(content, results.isEmpty() ? EMPTY : TABLE);
        subtitle.setText(user.getName() + " · " + results.size()
                + (results.size() == 1 ? " attempt" : " attempts"));
    }
}
