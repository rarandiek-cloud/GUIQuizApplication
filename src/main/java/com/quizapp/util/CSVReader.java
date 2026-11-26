package com.quizapp.util;

import com.quizapp.model.Question;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads quiz questions from the CSV question bank.
 *
 * Expected columns:
 * Section, Question, Option A, Option B, Option C, Option D, Correct Option
 */
public class CSVReader {

    /** Name of the question bank bundled inside the application (classpath). */
    public static final String BUNDLED_RESOURCE = "/Java_Quiz_Question_Bank.csv";

    /** Default location of the external question file. */
    public static final Path DEFAULT_EXTERNAL_FILE = Path.of("data", "Java_Quiz_Question_Bank.csv");

    private static final int EXPECTED_COLUMNS = 7;
    private static final char UTF8_BOM = '﻿';

    private CSVReader() {
    }

    /**
     * Loads questions from an external CSV file on disk.
     *
     * @throws FileNotFoundException if the file does not exist
     * @throws IOException           if the file cannot be read or contains an invalid row
     */
    public static List<Question> loadQuestions(Path csvFile) throws IOException {
        File file = csvFile.toFile();
        if (!file.isFile()) {
            throw new FileNotFoundException("Question file not found: " + file.getAbsolutePath());
        }
        try (InputStream input = new FileInputStream(file)) {
            return parse(input, file.getName());
        }
    }

    /**
     * Loads the question bank that is bundled inside the application jar.
     *
     * @throws FileNotFoundException if the bundled resource is missing
     * @throws IOException           if the resource cannot be read or contains an invalid row
     */
    public static List<Question> loadBundledQuestions() throws IOException {
        InputStream input = CSVReader.class.getResourceAsStream(BUNDLED_RESOURCE);
        if (input == null) {
            throw new FileNotFoundException("Bundled question file not found: " + BUNDLED_RESOURCE);
        }
        try (input) {
            return parse(input, BUNDLED_RESOURCE);
        }
    }

    /**
     * Loads questions from the external file and falls back to the bundled copy
     * when the external file is missing.
     */
    public static List<Question> loadQuestionsWithFallback(Path csvFile) throws IOException {
        try {
            return loadQuestions(csvFile);
        } catch (FileNotFoundException e) {
            System.err.println("[CSVReader] " + e.getMessage() + " - using bundled question bank instead.");
            return loadBundledQuestions();
        }
    }

    private static List<Question> parse(InputStream input, String sourceName) throws IOException {
        List<Question> questions = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {

            // Skip the header row
            String header = reader.readLine();
            if (header == null) {
                throw new IOException(sourceName + " is empty");
            }

            String line;
            int lineNumber = 1;
            int questionId = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }
                if (line.charAt(0) == UTF8_BOM) {
                    line = line.substring(1);
                }

                String[] data = line.split(",", -1);
                if (data.length != EXPECTED_COLUMNS) {
                    throw new IOException(String.format(
                            "%s line %d: expected %d columns but found %d",
                            sourceName, lineNumber, EXPECTED_COLUMNS, data.length));
                }

                // "B: Loops" -> "Loops"
                String topic = data[0].substring(data[0].indexOf(':') + 1).trim();
                String questionText = data[1].trim();
                String answer = data[6].trim();

                if (answer.isEmpty()) {
                    throw new IOException(sourceName + " line " + lineNumber + ": missing correct option");
                }

                try {
                    questions.add(new Question(
                            questionId++,
                            topic,
                            questionText,
                            data[2].trim(),
                            data[3].trim(),
                            data[4].trim(),
                            data[5].trim(),
                            answer.charAt(0)));
                } catch (IllegalArgumentException e) {
                    throw new IOException(sourceName + " line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        }

        return questions;
    }
}
