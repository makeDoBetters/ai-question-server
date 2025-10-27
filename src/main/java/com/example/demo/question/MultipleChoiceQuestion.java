package com.example.demo.question;

import java.util.List;

public class MultipleChoiceQuestion {
    private String question;
    private List<String> options;
    private List<Integer> correctAnswerIndices;

    public MultipleChoiceQuestion() {
    }

    public MultipleChoiceQuestion(String question, List<String> options, List<Integer> correctAnswerIndices) {
        this.question = question;
        this.options = options;
        this.correctAnswerIndices = correctAnswerIndices;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public List<Integer> getCorrectAnswerIndices() {
        return correctAnswerIndices;
    }

    public void setCorrectAnswerIndices(List<Integer> correctAnswerIndices) {
        this.correctAnswerIndices = correctAnswerIndices;
    }
}