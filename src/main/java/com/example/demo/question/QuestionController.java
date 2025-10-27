package com.example.demo.question;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class QuestionController {
    @Autowired
    private QuestionService questionService;

    @GetMapping("/questions/{page}")
    public Map<String, Object> getQuestions(@PathVariable int page) {
        return questionService.getQuestions(page);
    }

    // 新增：随机获取70道题接口
    @GetMapping("/questions/random")
    public Map<String, Object> getRandomQuestions() {
        return questionService.getRandomQuestions();
    }
}