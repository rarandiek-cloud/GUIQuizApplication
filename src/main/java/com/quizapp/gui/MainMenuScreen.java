package com.quizapp.gui;

import com.quizapp.model.User;
import com.quizapp.service.QuizSession;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Main menu: one button per quiz topic, plus history, logout and exit.
 */
public class MainMenuScreen extends BaseScreen {

    private final JLabel welcome = new JLabel();
    private final JPanel topicPanel = new JPanel(new GridLayout(0, 1, 0, 10));

    public MainMenuScreen(QuizAppFrame app) {
        super(app);

        add(UiStyle.header(welcome, new JLabel("Choose a topic to start a quiz")), BorderLayout.NORTH);

        topicPanel.setOpaque(false);
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(topicPanel);
        add(center, BorderLayout.CENTER);

        JButton history = UiStyle.button("My Results");
        JButton logout = UiStyle.button("Logout");
        JButton exit = UiStyle.button("Exit");
        history.addActionListener(e -> app.showHistory());
        logout.addActionListener(e -> app.showLogin());
        exit.addActionListener(e -> app.exitApplication(true));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 16, 16));
        bottom.add(history);
        bottom.add(logout);
        bottom.add(exit);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public String screenName() {
        return "menu";
    }

    @Override
    public void onShow() {
        User user = context().getCurrentUser();
        welcome.setText("Welcome, " + (user != null ? user.getName() : "") + "!");

        topicPanel.removeAll();
        List<String> topics = callSafely("Loading topics", () -> context().getQuestionDao().findTopics())
                .orElse(List.of());

        if (topics.isEmpty()) {
            JLabel none = new JLabel("No quiz topics are available.");
            none.setFont(UiStyle.BODY_FONT);
            topicPanel.add(none);
        }
        for (String topic : topics) {
            JButton button = UiStyle.topicButton(topic);
            button.addActionListener(e -> startQuiz(topic));
            topicPanel.add(button);
        }
        topicPanel.revalidate();
        topicPanel.repaint();
    }

    private void startQuiz(String topic) {
        callSafely("Loading questions", () -> context().getQuestionDao().findByTopic(topic))
                .ifPresent(questions -> {
                    if (questions.isEmpty()) {
                        showError("No questions", "There are no questions for " + topic + ".");
                        return;
                    }
                    app.startQuiz(new QuizSession(context().getCurrentUser(), topic, questions));
                });
    }
}
