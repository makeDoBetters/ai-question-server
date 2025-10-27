package com.example.demo.question;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EssayQuestionController {
    private final EssayQuestionService questionService;

    public EssayQuestionController(EssayQuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/essay/questions/{page}")
    public PageResponse<EssayQuestion> getQuestionsByPage(@PathVariable int page) {
        return questionService.getQuestionsByPage(page);
    }
}