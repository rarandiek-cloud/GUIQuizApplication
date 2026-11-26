package com.quizapp.service;

import com.quizapp.model.Question;
import com.quizapp.model.QuizResult;
import com.quizapp.model.User;
import com.quizapp.util.CollectionUtils;
import com.quizapp.util.QuestionNavigator;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One attempt at one topic: keeps track of the current question,
 * the user's selected answers and calculates the score.
 */
public class QuizSession {

    private final User user;
    private final String topic;
    private final QuestionNavigator<Question> navigator;
    private final Map<Integer, Character> selectedAnswers = new HashMap<>();

    public QuizSession(User user, String topic, List<Question> questions) {
        this.user = CollectionUtils.requireNonNull(user, "A quiz needs a logged-in user");
        this.topic = CollectionUtils.requireNonNull(topic, "A quiz needs a topic");
        this.navigator = new QuestionNavigator<>(questions);
    }

    public QuestionNavigator<Question> getNavigator() {
        return navigator;
    }

    /** Records the user's answer (A-D) for the current question. */
    public void selectAnswer(char option) {
        char upper = Character.toUpperCase(option);
        if (upper < 'A' || upper > 'D') {
            throw new IllegalArgumentException("Answer must be A, B, C or D");
        }
        selectedAnswers.put(navigator.index(), upper);
    }

    /** @return the selected option for the current question, or null if none */
    public Character getSelectedAnswer() {
        return selectedAnswers.get(navigator.index());
    }

    /**
     * Compares the user's selected answer with the correct answer.
     */
    public static boolean checkAnswer(Question question, Character selected) {
        return selected != null && question.isCorrect(selected);
    }

    /** @return the current score (number of correct answers so far) */
    public int getScore() {
        List<Question> questions = navigator.getAll();
        int score = 0;
        for (int i = 0; i < questions.size(); i++) {
            if (checkAnswer(questions.get(i), selectedAnswers.get(i))) {
                score++;
            }
        }
        return score;
    }

    public int getAnsweredCount() {
        return CollectionUtils.countMatching(selectedAnswers.values(), answer -> answer != null);
    }

    public int getUnansweredCount() {
        return navigator.size() - getAnsweredCount();
    }

    /**
     * Ends the quiz and builds the result. Unanswered questions count as wrong,
     * so correct + wrong always equals the total number of questions.
     */
    public QuizResult finish() {
        int total = navigator.size();
        int correct = getScore();
        return new QuizResult(0, user.getUserId(), LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                topic, total, correct, total - correct);
    }

    public User getUser() {
        return user;
    }

    public String getTopic() {
        return topic;
    }
}
