package com.quizapp.gui;

import com.quizapp.AppContext;
import com.quizapp.model.QuizResult;
import com.quizapp.model.User;
import com.quizapp.util.ResultFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.List;

/**
 * Shows the result of a completed quiz.
 */
public class ResultScreen extends BaseScreen {

    private final JLabel subtitle = new JLabel();
    private final JTextArea summary = new JTextArea();
    private final JLabel percentageLabel = new JLabel();
    private final JProgressBar percentageBar = new JProgressBar(0, 100);

    private QuizResult result;

    public ResultScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.header(new JLabel("Your Result"), subtitle), BorderLayout.NORTH);

        summary.setFont(UiStyle.MONO_FONT);
        summary.setEditable(false);
        summary.setFocusable(false);
        summary.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiStyle.HEADER_BG),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)));

        percentageLabel.setFont(UiStyle.QUESTION_FONT);
        percentageBar.setPreferredSize(new Dimension(320, 22));
        percentageBar.setStringPainted(true);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(8, 8, 8, 8);
        center.add(summary, c);
        center.add(percentageLabel, c);
        center.add(percentageBar, c);
        add(center, BorderLayout.CENTER);

        JButton export = UiStyle.button("Export Report");
        JButton history = UiStyle.button("My Results");
        JButton menu = UiStyle.button("Back to Menu");
        export.addActionListener(e -> exportReport());
        history.addActionListener(e -> app.showHistory());
        menu.addActionListener(e -> app.showMainMenu());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 16));
        bottom.add(export);
        bottom.add(history);
        bottom.add(menu);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public String screenName() {
        return "result";
    }

    void setResult(QuizResult result) {
        this.result = result;
    }

    @Override
    public void onShow() {
        subtitle.setText(ResultFormatter.formatDate(result.getAttemptDate()));
        summary.setText(ResultFormatter.summary(result));
        percentageLabel.setText(String.format("Percentage: %.1f%%", result.getPercentage()));
        percentageBar.setValue((int) Math.round(result.getPercentage()));
    }

    private void exportReport() {
        User user = context().getCurrentUser();
        callSafely("Exporting the report", () -> {
            List<QuizResult> history = context().getQuizResultDao().findByUserId(user.getUserId());
            return context().getReportExporter().export(user, result, history, AppContext.REPORTS_DIR);
        }).ifPresent((Path file) ->
                showInfo("Report exported", "The report was saved to:\n" + file.toAbsolutePath()));
    }
}
