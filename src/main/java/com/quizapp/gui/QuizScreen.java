package com.quizapp.gui;

import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.gui.theme.PurrimerTheme;
import com.quizapp.model.Question;
import com.quizapp.model.QuizResult;
import com.quizapp.service.QuizSession;
import com.quizapp.util.QuestionNavigator;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Shows the questions of a quiz one at a time with Previous / Next navigation.
 */
public class QuizScreen extends BaseScreen {

    private static final char[] LETTERS = {'A', 'B', 'C', 'D'};

    private final JLabel title = new JLabel();
    private final JLabel progressLabel = new JLabel();
    private final JProgressBar progressBar = new JProgressBar();
    private final JTextArea questionText = new JTextArea();
    private final OptionRow[] optionRows = new OptionRow[4];
    private final ButtonGroup optionGroup = new ButtonGroup();

    private final JButton previousButton = UiStyle.button("Previous");
    private final JButton nextButton = UiStyle.primaryButton("Next");
    private final JButton submitButton = UiStyle.primaryButton("Submit");
    private final JButton quitButton = UiStyle.dangerButton("Quit quiz");

    private QuizSession session;

    public QuizScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.pageHeader(title, progressLabel), BorderLayout.NORTH);

        JPanel body = UiStyle.transparent(null);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        // The options card needs 3px each side for its shadow; the other rows are inset 3px to line up
        body.setBorder(BorderFactory.createEmptyBorder(4, UiStyle.GUTTER - 3, 0, UiStyle.GUTTER - 3));

        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBar.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 3));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        progressBar.getAccessibleContext().setAccessibleName("Quiz progress");
        body.add(progressBar);

        questionText.setFont(PurrimerFonts.titleMedium());
        questionText.setLineWrap(true);
        questionText.setWrapStyleWord(true);
        questionText.setEditable(false);
        questionText.setFocusable(false);
        questionText.setOpaque(false);
        questionText.setBorder(BorderFactory.createEmptyBorder(24, 3, 16, 3));
        questionText.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(questionText);

        CardPanel options = new CardPanel();
        options.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int i = 0; i < optionRows.length; i++) {
            char letter = LETTERS[i];
            OptionRow row = new OptionRow();
            row.radio.addActionListener(e -> session.selectAnswer(letter));
            optionGroup.add(row.radio);
            optionRows[i] = options.addRow(row);
        }
        body.add(options);

        // Keep the question and options together at the top instead of stretching them
        JPanel bodyWrapper = UiStyle.transparent(new BorderLayout());
        bodyWrapper.add(body, BorderLayout.NORTH);
        add(bodyWrapper, BorderLayout.CENTER);

        previousButton.addActionListener(e -> {
            session.getNavigator().previous();
            showCurrentQuestion();
        });
        nextButton.addActionListener(e -> {
            session.getNavigator().next();
            showCurrentQuestion();
        });
        submitButton.addActionListener(e -> submit());
        quitButton.addActionListener(e -> quit());

        add(UiStyle.footer(new JButton[]{quitButton}, previousButton, nextButton, submitButton),
                BorderLayout.SOUTH);
    }

    @Override
    public String screenName() {
        return "quiz";
    }

    void setSession(QuizSession session) {
        this.session = session;
    }

    @Override
    public void onShow() {
        title.setText(session.getTopic());
        progressBar.setMaximum(session.getNavigator().size());
        showCurrentQuestion();
    }

    private void showCurrentQuestion() {
        QuestionNavigator<Question> nav = session.getNavigator();
        Question question = nav.current();

        progressLabel.setText("Question " + (nav.index() + 1) + " of " + nav.size());
        progressBar.setValue(nav.index() + 1);
        questionText.setText(stripNumber(question.getQuestionText()));

        List<String> options = question.getOptions();
        Character selected = session.getSelectedAnswer();
        optionGroup.clearSelection();
        for (int i = 0; i < optionRows.length; i++) {
            optionRows[i].radio.setText(LETTERS[i] + ".  " + options.get(i));
            if (selected != null && selected == LETTERS[i]) {
                optionRows[i].radio.setSelected(true);
            }
            optionRows[i].repaint();
        }

        // One primary action at a time: Next, or Submit on the last question
        previousButton.setEnabled(nav.hasPrevious());
        nextButton.setVisible(nav.hasNext());
        submitButton.setVisible(!nav.hasNext());
        if (nav.hasNext()) {
            nextButton.requestFocusInWindow();
        } else {
            submitButton.requestFocusInWindow();
        }
    }

    /** "Q3. Which loop ..." -> "Which loop ..." (the screen already shows the number). */
    private static String stripNumber(String text) {
        return text.replaceFirst("^Q\\d+\\.\\s*", "");
    }

    private void submit() {
        int unanswered = session.getUnansweredCount();
        if (unanswered > 0 && !confirm("Submit with unanswered questions?",
                "You have " + unanswered + (unanswered == 1 ? " unanswered question" : " unanswered questions")
                        + ". They count as wrong answers.",
                "Keep answering", "Submit anyway", false)) {
            return;
        }

        QuizResult result = session.finish();
        boolean saved = runSafely("Saving your result",
                () -> context().getQuizResultDao().save(result));
        if (!saved) {
            showInfo("We couldn't save this result",
                    "You can see it on the next screen, but it won't appear in My results.");
        }
        app.showResult(result);
    }

    private void quit() {
        if (confirm("Quit this quiz?", "We won't save your answers.", "Keep answering", "Quit quiz", true)) {
            app.showMainMenu();
        }
    }

    /**
     * One answer option: a radio button in a row of the options card. The whole row is clickable;
     * it fills with the hover colour under the pointer and the accent wash when selected.
     */
    private static final class OptionRow extends JPanel {

        final JRadioButton radio = new JRadioButton();

        OptionRow() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            radio.setFont(PurrimerFonts.bodyLarge());
            radio.setOpaque(false);
            radio.setIconTextGap(12);
            radio.addItemListener(e -> repaint());
            add(radio, BorderLayout.CENTER);

            MouseAdapter hover = new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getSource() == OptionRow.this && !radio.isSelected()) {
                        radio.doClick();
                    }
                }
            };
            addMouseListener(hover);
            radio.addMouseListener(hover);
        }

        @Override
        protected void paintComponent(Graphics g) {
            String fill = radio.isSelected() ? "bgColor-accent-muted"
                    : getMousePosition(true) != null ? "control-transparent-bgColor-hover"
                    : null;
            if (fill != null) {
                g.setColor(PurrimerTheme.color(fill));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            super.paintComponent(g);
        }
    }
}
