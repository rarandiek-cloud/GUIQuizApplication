package com.quizapp.gui;

import com.quizapp.gui.theme.PurrimerFonts;
import com.quizapp.model.User;
import com.quizapp.service.QuizSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.util.List;

/**
 * Main menu: one row per quiz topic, plus history, logout and exit.
 */
public class MainMenuScreen extends BaseScreen {

    private final JLabel welcome = new JLabel();
    private final CardPanel topicCard = new CardPanel("Topics");

    public MainMenuScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.pageHeader(welcome, new JLabel("Choose a topic to start a quiz")), BorderLayout.NORTH);

        // Dense lists are rows inside one box, not a stack of separate cards
        JPanel center = UiStyle.transparent(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(8, UiStyle.GUTTER - 3, 0, UiStyle.GUTTER - 3));
        center.add(topicCard, BorderLayout.NORTH);
        add(UiStyle.scrollable(center), BorderLayout.CENTER);

        JButton history = UiStyle.button("My results");
        JButton logout = UiStyle.button("Log out");
        JButton exit = UiStyle.button("Exit");
        history.addActionListener(e -> app.showHistory());
        logout.addActionListener(e -> app.showLogin());
        exit.addActionListener(e -> app.exitApplication(true));
        add(UiStyle.footer(new JComponent[0], history, logout, exit), BorderLayout.SOUTH);
    }

    @Override
    public String screenName() {
        return "menu";
    }

    @Override
    public void onShow() {
        User user = context().getCurrentUser();
        welcome.setText(user != null ? "Welcome, " + user.getName() : "Welcome");

        topicCard.clearRows();
        List<String> topics = callSafely("Loading topics", () -> context().getQuestionDao().findTopics())
                .orElse(List.of());

        if (topics.isEmpty()) {
            JPanel row = UiStyle.transparent(new BorderLayout());
            row.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            row.add(UiStyle.label("No quiz topics yet. Check that the question bank was imported.",
                    PurrimerFonts.bodyMedium(), "muted"));
            topicCard.addRow(row);
        }
        for (String topic : topics) {
            JButton start = UiStyle.button("Start quiz");
            start.getAccessibleContext().setAccessibleName("Start quiz: " + topic);
            start.addActionListener(e -> startQuiz(topic));

            JPanel row = UiStyle.transparent(new BorderLayout(16, 0));
            row.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 12));
            row.add(UiStyle.label(topic, PurrimerFonts.bodyMediumStrong(), null), BorderLayout.CENTER);
            row.add(start, BorderLayout.EAST);
            topicCard.addRow(row);
        }
        topicCard.revalidate();
        topicCard.repaint();
    }

    private void startQuiz(String topic) {
        callSafely("Loading questions", () -> context().getQuestionDao().findByTopic(topic))
                .ifPresent(questions -> {
                    if (questions.isEmpty()) {
                        showError("No questions yet", "There are no questions for " + topic
                                + ". Choose another topic.");
                        return;
                    }
                    app.startQuiz(new QuizSession(context().getCurrentUser(), topic, questions));
                });
    }
}
