package com.example.demo.question;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MultipleChoiceQuestionController {
    private final MultipleChoiceQuestionService questionService;

    public MultipleChoiceQuestionController(MultipleChoiceQuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/multiple-choice/questions/{page}")
    public PageResponse getQuestionsByPage(@PathVariable int page) {
        return questionService.getQuestionsByPage(page);
    }

    // 新增：随机获取50道多选题接口
    @GetMapping("/multiple-choice/questions/random")
    public PageResponse getRandomQuestions() {
        return questionService.getRandomQuestions();
    }
}