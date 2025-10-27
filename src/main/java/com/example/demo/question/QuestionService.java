package com.example.demo.question;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuestionService {
    private List<Question> questions = new ArrayList<>();
    private static Map<String, Integer> correctAnswerIndexMap = Map.of("A", 0, "B", 1, "C", 2, "D", 3);

    public QuestionService() {
        try {
            // 使用类加载器获取文件输入流
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("mnt/理论知识题库(1).xlsx");
            if (inputStream == null) {
                throw new IOException("文件未找到");
            }
            XSSFWorkbook workbook = new XSSFWorkbook(inputStream);
            XSSFSheet sheet = workbook.getSheetAt(0);

            for (Row row : sheet) {
                if (row.getRowNum() == 0 || (row.getCell(7) != null && row.getCell(7).getCellType() != CellType.BLANK)) {
                    continue; // 跳过表头
                }
                String question = row.getCell(1).getStringCellValue();
                String[] options = new String[4];
                for (int i = 0; i < 4; i++) {
                    Cell optionCell = row.getCell(i + 2);
                    if (optionCell != null) {
                        if (optionCell.getCellType() == CellType.STRING) {
                            options[i] = optionCell.getStringCellValue();
                        } else if (optionCell.getCellType() == CellType.NUMERIC) {
                            options[i] = String.valueOf(optionCell.getNumericCellValue());
                        } else if (optionCell.getCellType() == CellType.BOOLEAN) {
                            options[i] = String.valueOf(optionCell.getBooleanCellValue());
                        } else if (optionCell.getCellType() == CellType.BLANK) {
                            options[i] = "";
                        } else {
                            options[i] = "";
                        }
                    }
                }
                String correctAnswer = row.getCell(6).getStringCellValue();
                questions.add(new Question(question, options, correctAnswerIndexMap.get(correctAnswer)));
            }

            workbook.close();
            inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Object> getQuestions(int page) {
        int startIndex = (page - 1) * 9;
        int endIndex = Math.min(startIndex + 9, questions.size());
        int pageSize = questions.size() % 9 == 0 ? questions.size() / 9 : questions.size() / 9 + 1;
        Map<String, Object> result = new HashMap<>();
        result.put("questions", questions.subList(startIndex, endIndex));
        result.put("pageSize", pageSize);
        result.put("page", page);
        return result;
    }

    // 新增：随机获取70道题
    public Map<String, Object> getRandomQuestions() {
        // 1. 创建原始题库的副本（避免打乱原列表顺序）
        List<Question> randomPool = new ArrayList<>(questions);

        // 2. 打乱顺序（随机化）
        Collections.shuffle(randomPool);

        // 3. 确定返回数量：最多70道，若总题数不足则返回全部
        int limit = Math.min(70, randomPool.size());
        List<Question> randomQuestions = randomPool.subList(0, limit);

        // 4. 封装结果（保持与分页接口类似的格式）
        Map<String, Object> result = new HashMap<>();
        result.put("questions", randomQuestions);
        result.put("total", randomQuestions.size()); // 实际返回的题数
        return result;
    }
}