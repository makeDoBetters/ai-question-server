package com.example.demo.question;

public class EssayQuestion {
    private String question;
    private String answer; // 文字或Base64图片字符串

    public EssayQuestion() {}

    public EssayQuestion(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    // Getter & Setter
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
}