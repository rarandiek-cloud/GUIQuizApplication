package com.quizapp.gui;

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
import java.awt.FlowLayout;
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
    private final JRadioButton[] optionButtons = new JRadioButton[4];
    private final ButtonGroup optionGroup = new ButtonGroup();

    private final JButton previousButton = UiStyle.button("< Previous");
    private final JButton nextButton = UiStyle.button("Next >");
    private final JButton submitButton = UiStyle.button("Submit");
    private final JButton quitButton = UiStyle.button("Quit Quiz");

    private QuizSession session;

    public QuizScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.header(title, progressLabel), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(20, 32, 10, 32));

        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(progressBar);

        questionText.setFont(UiStyle.QUESTION_FONT);
        questionText.setLineWrap(true);
        questionText.setWrapStyleWord(true);
        questionText.setEditable(false);
        questionText.setFocusable(false);
        questionText.setOpaque(false);
        questionText.setBorder(BorderFactory.createEmptyBorder(18, 0, 12, 0));
        questionText.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(questionText);

        for (int i = 0; i < optionButtons.length; i++) {
            JRadioButton option = new JRadioButton();
            option.setFont(UiStyle.BODY_FONT);
            option.setOpaque(false);
            option.setAlignmentX(Component.LEFT_ALIGNMENT);
            option.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
            char letter = LETTERS[i];
            option.addActionListener(e -> session.selectAnswer(letter));
            optionGroup.add(option);
            optionButtons[i] = option;
            body.add(option);
        }
        // Keep the question and options together at the top instead of stretching them
        JPanel bodyWrapper = new JPanel(new BorderLayout());
        bodyWrapper.setOpaque(false);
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

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(quitButton);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(previousButton);
        right.add(nextButton);
        right.add(submitButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 16));
        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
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
        title.setText("Topic: " + session.getTopic());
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
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setText(LETTERS[i] + ".   " + options.get(i));
            if (selected != null && selected == LETTERS[i]) {
                optionButtons[i].setSelected(true);
            }
        }

        previousButton.setEnabled(nav.hasPrevious());
        nextButton.setEnabled(nav.hasNext());
        submitButton.setEnabled(!nav.hasNext());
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
        if (unanswered > 0 && !confirm("Unanswered questions",
                "You have " + unanswered + " unanswered question(s).\n"
                        + "They will be counted as wrong answers.\n\nSubmit anyway?")) {
            return;
        }

        QuizResult result = session.finish();
        boolean saved = runSafely("Saving your result",
                () -> context().getQuizResultDao().save(result));
        if (!saved) {
            showInfo("Result not saved", "Your result is shown, but it could not be stored in the database.");
        }
        app.showResult(result);
    }

    private void quit() {
        if (confirm("Quit quiz", "Leave this quiz? Your answers will not be saved.")) {
            app.showMainMenu();
        }
    }
}
