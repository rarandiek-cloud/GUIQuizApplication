package com.quizapp.util;

import com.quizapp.model.Question;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CSVReader {
    public static List<Question> loadQuestions() throws IOException {

        List<Question> questions = new ArrayList<>();

        // Locate the CSV file
        InputStream input = CSVReader.class.getResourceAsStream(
                "/Java_Quiz_Question_Bank.csv"
        );

        if (input == null) {
            throw new IOException("CSV file not found!");
        }

        // Read the CSV file
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {

            String line;

            // Skip the header row
            reader.readLine();

            int questionId = 1;

            // Read each question
            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length != 7) {
                    throw new IOException("Invalid CSV row: " + line);
                }

                String topic = data[0].substring(
                        data[0].indexOf(":") + 1
                ).trim();

                String questionText = data[1].trim();

                String optionA = data[2].trim();
                String optionB = data[3].trim();
                String optionC = data[4].trim();
                String optionD = data[5].trim();

                char correctAnswer = data[6].trim().charAt(0);

                // Create a Question object
                Question question = new Question(
                        questionId,
                        topic,
                        questionText,
                        optionA,
                        optionB,
                        optionC,
                        optionD,
                        correctAnswer
                );

                // Add question to the list
                questions.add(question);

                questionId++;
            }
        }

        return questions;
    }
}
