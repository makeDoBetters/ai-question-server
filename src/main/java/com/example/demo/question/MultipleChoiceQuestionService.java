package com.example.demo.question;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class MultipleChoiceQuestionService {
    private static final String FILE_PATH = "/mnt/理论知识题库(1).xlsx";
    private static final int SHEET_INDEX = 1; // 第二个 sheet
    private static final int PAGE_SIZE = 9;

    public PageResponse getQuestionsByPage(int page) {
        List<MultipleChoiceQuestion> allQuestions = readQuestionsFromExcel();
        int startIndex = (page - 1) * PAGE_SIZE;
        int endIndex = Math.min(startIndex + PAGE_SIZE, allQuestions.size());

        List<MultipleChoiceQuestion> pageQuestions = allQuestions.subList(startIndex, endIndex);
        int totalPages = (int) Math.ceil((double) allQuestions.size() / PAGE_SIZE);

        return new PageResponse(pageQuestions, totalPages, page);
    }

    // 新增：随机获取50道多选题
    public PageResponse getRandomQuestions() {
        List<MultipleChoiceQuestion> allQuestions = readQuestionsFromExcel();
        List<MultipleChoiceQuestion> randomPool = new ArrayList<>(allQuestions);
        Collections.shuffle(randomPool); // 随机打乱顺序
        int limit = Math.min(50, randomPool.size()); // 最多返回50道
        List<MultipleChoiceQuestion> randomQuestions = randomPool.subList(0, limit);
        // 随机出题不分页，totalPages和currentPage均设为1
        return new PageResponse(randomQuestions, 1, 1);
    }

    private List<MultipleChoiceQuestion> readQuestionsFromExcel() {
        List<MultipleChoiceQuestion> questions = new ArrayList<>();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("mnt/理论知识题库(1).xlsx");
             XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            XSSFSheet sheet = workbook.getSheetAt(SHEET_INDEX);
            for (Row row : sheet) {
                if (row.getRowNum() == 0 || (row.getCell(7) != null && row.getCell(7).getCellType() != CellType.BLANK)) {
                    continue; // 跳过表头
                }
                // 1. 读取题目（假设在 B 列，索引 1）
                String question = row.getCell(1).getStringCellValue();

                // 2. 读取选项（假设选项 A-D 分别在 C-F 列，索引 2-5）
                List<String> options = new ArrayList<>();
                for (int i = 2; i <= 5; i++) {
                    Cell optionCell = row.getCell(i);
                    if (optionCell != null) {
                        options.add(optionCell.getStringCellValue());
                    }
                }

                // 3. 读取正确答案（假设在 G 列，索引 6）并转换为数字索引
                String correctAnswerStr = row.getCell(6).getStringCellValue();
                List<Integer> correctAnswerIndices = new ArrayList<>();
                for (char c : correctAnswerStr.toCharArray()) {
                    if (Character.isLetter(c)) {
                        correctAnswerIndices.add(charToIndex(Character.toUpperCase(c)));
                    }
                }
                questions.add(new MultipleChoiceQuestion(question, options, correctAnswerIndices));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return questions;
    }

    private int charToIndex(char c) {
        return Character.toUpperCase(c) - 'A';
    }
}