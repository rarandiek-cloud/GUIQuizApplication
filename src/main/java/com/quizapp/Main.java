
package com.quizapp;

import com.quizapp.model.Question;
import com.quizapp.util.CSVReader;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class Main {

    public static void main(String[] args) {

        try {
            // Load all questions from the CSV file
            List<Question> questions = CSVReader.loadQuestions();

            // Store the number of questions for each topic
            Map<String, Integer> topicCounts = new LinkedHashMap<>();

            // Count questions belonging to each topic
            for (Question question : questions) {

                String topic = question.getTopic();

                topicCounts.put(
                        topic,
                        topicCounts.getOrDefault(topic, 0) + 1
                );
            }

            // Display the results
            System.out.println("JAVA QUIZ APPLICATION");
            System.out.println("---------------------");

            for (String topic : topicCounts.keySet()) {
                System.out.println(
                        topic + ": " + topicCounts.get(topic) + " questions"
                );
            }

            System.out.println("---------------------");
            System.out.println("Total questions: " + questions.size());

        } catch (IOException e) {
            System.out.println(
                    "Error loading questions: " + e.getMessage()
            );
        }
    }
}
