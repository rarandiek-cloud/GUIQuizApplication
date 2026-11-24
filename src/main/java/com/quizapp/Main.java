
package com.quizapp;

import com.quizapp.model.User;
import com.quizapp.model.Question;
import com.quizapp.model.QuizResult;

import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {

        // Create a User object
        User user = new User(
                1,
                "John",
                "john123",
                "hashedPassword",
                "STUDENT"
        );

        // Create a Question object
        Question question = new Question(
                1,
                "Arrays",
                "What is an array in Java?",
                "A collection of elements",
                "A loop",
                "A method",
                "A constructor",
                'A'
        );

        // Create a QuizResult object
        QuizResult result = new QuizResult(
                1,
                user.getUserId(),
                LocalDateTime.now(),
                "Arrays",
                10,
                8,
                2
        );

        // Display information
        System.out.println("JAVA QUIZ APPLICATION");
        System.out.println("---------------------");

        System.out.println("User: " + user.getName());

        System.out.println("Question: "
                + question.getQuestionText());

        System.out.println("Topic: "
                + question.getTopic());

        System.out.println("Correct Answer: "
                + question.getCorrectAnswer());

        System.out.println("Total Questions: "
                + result.getTotalQuestionsAttempted());

        System.out.println("Correct Answers: "
                + result.getCorrectAnswers());

        System.out.println("Wrong Answers: "
                + result.getWrongAnswers());

    }
}
