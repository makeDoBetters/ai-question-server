package com.example.demo.question;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Base64;

@Service
public class EssayQuestionService {
    private static final int SHEET_INDEX = 2; // 第三个sheet（索引从0开始）
    private static final int PAGE_SIZE = 6; // 每页6条数据

    public PageResponse<EssayQuestion> getQuestionsByPage(int page) {
        List<EssayQuestion> allQuestions = readQuestionsFromExcel();
        int startIndex = (page - 1) * PAGE_SIZE;
        int endIndex = Math.min(startIndex + PAGE_SIZE, allQuestions.size());

        List<EssayQuestion> pageQuestions = allQuestions.subList(startIndex, endIndex);
        int totalPages = (int) Math.ceil((double) allQuestions.size() / PAGE_SIZE);

        return new PageResponse<>(pageQuestions, totalPages, page);
    }

    private List<EssayQuestion> readQuestionsFromExcel() {
        List<EssayQuestion> questions = new ArrayList<>();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("mnt/理论知识题库(1).xlsx");
             XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            XSSFSheet sheet = workbook.getSheetAt(SHEET_INDEX);
            Map<String, String> pictureBase64Map = getPictureBase64Map(workbook, sheet);

            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) { // 跳过表头行
                XSSFRow row = sheet.getRow(rowNum);
                if (row == null || row.getCell(1).getCellType() == CellType.BLANK) continue;

                XSSFCell questionCell = row.getCell(1); // B列是问题
                XSSFCell answerCell = row.getCell(2);    // C列是回答
                if (questionCell == null || answerCell == null) continue;

                String question = questionCell.getStringCellValue();
                String cellKey = "R" + rowNum + "C" + answerCell.getColumnIndex();
                String answer;

                // 优先判断答案是否为 DISPIMG 格式的图片占位符
                String answerStr = answerCell.getStringCellValue().trim();
                if (answerStr.startsWith("=DISPIMG(\"ID_")) {
                    // 替换为固定文本"见题库图片"
                    answer = "见题库图片";
                } 
                // 原有图片处理逻辑（可选保留，若需兼容其他图片格式）
                else if (pictureBase64Map.containsKey(cellKey)) {
                    answer = "见题库图片"; // 若有嵌入图片也统一显示该文本
                } 
                // 普通文字答案
                else {
                    answer = answerStr;
                }

                questions.add(new EssayQuestion(question, answer));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return questions;
    }

    // 提取sheet中所有图片（仅作为兼容处理，实际返回固定文本）
    private Map<String, String> getPictureBase64Map(XSSFWorkbook workbook, XSSFSheet sheet) {
        Map<String, String> pictureMap = new HashMap<>();
        XSSFDrawing drawing = sheet.getDrawingPatriarch();
        if (drawing == null) return pictureMap;

        for (XSSFShape shape : drawing.getShapes()) {
            if (shape instanceof XSSFPicture) {
                XSSFPicture picture = (XSSFPicture) shape;
                XSSFClientAnchor anchor = picture.getClientAnchor();
                int rowNum = anchor.getRow1();
                int colIndex = anchor.getCol1();
                String cellKey = "R" + rowNum + "C" + colIndex;
                // 无需转换Base64，仅标记有图片即可
                pictureMap.put(cellKey, "有图片");
            }
        }
        return pictureMap;
    }
}