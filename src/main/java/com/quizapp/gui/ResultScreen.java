package com.quizapp.gui;

import com.quizapp.AppContext;
import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.gui.theme.PurrimerTheme;
import com.quizapp.model.QuizResult;
import com.quizapp.model.User;
import com.quizapp.util.ResultFormatter;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.nio.file.Path;
import java.util.List;

/**
 * Shows the result of a completed quiz: score tiles, and the result block the project brief asks for.
 */
public class ResultScreen extends BaseScreen {

    private final JLabel subtitle = new JLabel();
    private final JLabel scoreValue = statValue(null);
    private final JLabel percentageValue = statValue(null);
    private final JLabel correctValue = statValue("success");
    private final JLabel wrongValue = statValue("danger");
    private final JProgressBar percentageBar = new JProgressBar(0, 100);
    private final JLabel scoreSentence = UiStyle.label("", PurrimerFonts.bodyMedium(), "muted");
    private final JTextArea summary = new JTextArea();

    private QuizResult result;

    public ResultScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.pageHeader(new JLabel("Quiz completed"), subtitle), BorderLayout.NORTH);

        // Left: the score as stat tiles
        JPanel tiles = UiStyle.transparent(new GridLayout(2, 2, 16, 16));
        tiles.add(statTile("Score", scoreValue));
        tiles.add(statTile("Percentage", percentageValue));
        tiles.add(statTile("Correct", correctValue));
        tiles.add(statTile("Wrong", wrongValue));

        percentageBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        percentageBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        percentageBar.getAccessibleContext().setAccessibleName("Percentage of correct answers");

        JPanel score = UiStyle.transparent(null);
        score.setLayout(new BoxLayout(score, BoxLayout.Y_AXIS));
        tiles.setAlignmentX(Component.LEFT_ALIGNMENT);
        scoreSentence.setAlignmentX(Component.LEFT_ALIGNMENT);
        score.add(tiles);
        score.add(spacer(20));
        score.add(percentageBar);
        score.add(spacer(8));
        score.add(scoreSentence);

        CardPanel scoreCard = new CardPanel("Your score");
        scoreCard.setContent(score, 16);

        // Right: the result block in the format the project brief requires (also used in the report)
        summary.setFont(PurrimerFonts.codeBlock());
        summary.setEditable(false);
        summary.setFocusable(false);
        summary.setOpaque(false);
        CodeBlock code = new CodeBlock(summary);

        CardPanel summaryCard = new CardPanel("Summary");
        summaryCard.setContent(code, 16);

        JPanel center = UiStyle.transparent(new GridBagLayout());
        center.setBorder(BorderFactory.createEmptyBorder(8, UiStyle.GUTTER - 3, 0, UiStyle.GUTTER - 3));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 10);
        center.add(scoreCard, c);
        c.insets = new Insets(0, 10, 0, 0);
        center.add(summaryCard, c);

        JPanel centerWrapper = UiStyle.transparent(new BorderLayout());
        centerWrapper.add(center, BorderLayout.NORTH);
        add(centerWrapper, BorderLayout.CENTER);

        JButton export = UiStyle.button("Export report");
        JButton history = UiStyle.button("My results");
        JButton menu = UiStyle.primaryButton("Back to menu");
        export.addActionListener(e -> exportReport());
        history.addActionListener(e -> app.showHistory());
        menu.addActionListener(e -> app.showMainMenu());
        add(UiStyle.footer(new JComponent[0], export, history, menu), BorderLayout.SOUTH);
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
        int total = result.getTotalQuestionsAttempted();
        int correct = result.getCorrectAnswers();

        subtitle.setText(result.getTopicName() + " · " + ResultFormatter.formatDate(result.getAttemptDate()));
        scoreValue.setText(correct + " / " + total);
        percentageValue.setText(String.format("%.1f%%", result.getPercentage()));
        correctValue.setText(String.valueOf(correct));
        wrongValue.setText(String.valueOf(result.getWrongAnswers()));
        percentageBar.setValue((int) Math.round(result.getPercentage()));
        scoreSentence.setText("You answered " + correct + " of " + total + " correctly.");
        summary.setText(ResultFormatter.summary(result));
    }

    private void exportReport() {
        User user = context().getCurrentUser();
        callSafely("Exporting the report", () -> {
            List<QuizResult> history = context().getQuizResultDao().findByUserId(user.getUserId());
            return context().getReportExporter().export(user, result, history, AppContext.REPORTS_DIR);
        }).ifPresent((Path file) ->
                showInfo("Report exported", "We saved your report to:\n" + file.toAbsolutePath()));
    }

    /** A figure in JetBrains Mono (text-stat), optionally in a role colour. */
    private static JLabel statValue(String role) {
        return UiStyle.label("", PurrimerFonts.stat(), role);
    }

    /** A muted label above its figure; the word carries the meaning, the colour only supports it. */
    private static JPanel statTile(String label, JLabel value) {
        JPanel tile = UiStyle.transparent(null);
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        JLabel caption = UiStyle.label(label, PurrimerFonts.bodySmall(), "muted");
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);
        tile.add(caption);
        tile.add(value);
        return tile;
    }

    private static Component spacer(int height) {
        JPanel spacer = UiStyle.transparent(null);
        spacer.setPreferredSize(new Dimension(0, height));
        spacer.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        spacer.setAlignmentX(Component.LEFT_ALIGNMENT);
        return spacer;
    }

    /** text-code-block on bgColor-inset, with a 10px radius. */
    private static final class CodeBlock extends JPanel {

        CodeBlock(JComponent content) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            add(content);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PurrimerTheme.color("bgColor-inset"));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            } finally {
                g2.dispose();
            }
        }
    }
}
