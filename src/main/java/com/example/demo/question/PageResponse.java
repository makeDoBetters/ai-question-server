package com.example.demo.question;

import java.util.List;

public class PageResponse<T> {
    private List<T> questions;
    private int totalPages;
    private int currentPage;

    public PageResponse() {
    }

    public PageResponse(List<T> questions, int totalPages, int currentPage) {
        this.questions = questions;
        this.totalPages = totalPages;
        this.currentPage = currentPage;
    }

    public List<T> getQuestions() {
        return questions;
    }

    public void setQuestions(List<T> questions) {
        this.questions = questions;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }
}