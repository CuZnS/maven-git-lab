package com.cuzns.gradelab.service;

import com.cuzns.gradelab.model.GradeReport;
import com.cuzns.gradelab.model.Student;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * 成绩管理核心服务：负责读取 CSV 数据、计算总评、评定等级与统计平均分。
 */
public class GradeService {
    private static final Logger LOGGER = LogManager.getLogger(GradeService.class);

    /** 课程总评构成：平时 20%、期中 30%、期末 50%。 */
    public static final double WEIGHT_USUAL = 0.20;
    public static final double WEIGHT_MIDTERM = 0.30;
    public static final double WEIGHT_FINAL = 0.50;

    /**
     * 从类路径资源读取学生成绩。
     *
     * <p>CSV 第一行是表头，列依次为 id、name、usual、midterm、final。
     * 资源文件由 Maven 从 src/main/resources 复制到 target/classes，
     * 因此这里通过类加载器读取，而不是依赖本机绝对路径。</p>
     *
     * @param resourceName 类路径下的资源名，例如 scores.csv
     * @return 按文件顺序保存的学生列表
     * @throws IOException 文件不存在、格式不正确或成绩越界时抛出
     */
    public List<Student> loadStudents(String resourceName) throws IOException {
        if (StringUtils.isBlank(resourceName)) {
            throw new IllegalArgumentException("资源文件名不能为空");
        }

        InputStream input = getClass().getClassLoader().getResourceAsStream(resourceName);
        if (input == null) {
            throw new IOException("类路径中找不到成绩资源：" + resourceName);
        }

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();
        List<Student> students = new ArrayList<>();
        try (InputStream in = input;
             Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {
            for (CSVRecord record : parser) {
                students.add(parseStudent(record));
            }
        }

        if (students.isEmpty()) {
            throw new IOException("成绩资源中没有任何学生记录：" + resourceName);
        }
        LOGGER.info("已从类路径资源 {} 加载 {} 条学生成绩记录", resourceName, students.size());
        return students;
    }

    /** 将一行 CSV 记录转换为学生实体，并把格式错误转换为带行号的异常。 */
    private Student parseStudent(CSVRecord record) throws IOException {
        try {
            String id = record.get("id");
            String name = record.get("name");
            double usual = Double.parseDouble(record.get("usual"));
            double midterm = Double.parseDouble(record.get("midterm"));
            double finalScore = Double.parseDouble(record.get("final"));
            return new Student(id, name, usual, midterm, finalScore);
        } catch (RuntimeException exception) {
            throw new IOException("第 " + (record.getRecordNumber() + 1)
                    + " 行成绩数据格式错误：" + exception.getMessage(), exception);
        }
    }

    /**
     * 计算一名学生的总评与等级。
     *
     * @param student 学生原始成绩
     * @return 汇总结果
     */
    public GradeReport evaluate(Student student) {
        Objects.requireNonNull(student, "学生信息不能为空");
        double total = student.getUsualScore() * WEIGHT_USUAL
                + student.getMidtermScore() * WEIGHT_MIDTERM
                + student.getFinalScore() * WEIGHT_FINAL;
        total = Math.round(total * 10.0) / 10.0;
        return new GradeReport(student, total, gradeFor(total));
    }

    /** 批量计算总评并保持输入顺序。 */
    public List<GradeReport> evaluateAll(List<Student> students) {
        Objects.requireNonNull(students, "学生列表不能为空");
        List<GradeReport> reports = new ArrayList<>(students.size());
        for (Student student : students) {
            reports.add(evaluate(student));
        }
        LOGGER.info("已完成 {} 名学生的总评计算", reports.size());
        return reports;
    }

    /**
     * 按五级制评定总评等级。
     * 90 分及以上为优秀，80～89.9 为良好，70～79.9 为中等，
     * 60～69.9 为及格，60 分以下为不及格。
     */
    public String gradeFor(double totalScore) {
        if (totalScore < 0 || totalScore > 100) {
            throw new IllegalArgumentException("总评成绩必须在 0～100 之间");
        }
        if (totalScore >= 90) {
            return "优秀";
        }
        if (totalScore >= 80) {
            return "良好";
        }
        if (totalScore >= 70) {
            return "中等";
        }
        if (totalScore >= 60) {
            return "及格";
        }
        return "不及格";
    }

    /** 计算班级总评平均分，结果保留一位小数。 */
    public double averageScore(List<GradeReport> reports) {
        if (reports == null || reports.isEmpty()) {
            throw new IllegalArgumentException("没有可统计的成绩");
        }
        double sum = reports.stream().mapToDouble(GradeReport::totalScore).sum();
        return Math.round(sum / reports.size() * 10.0) / 10.0;
    }

    /** 生成适合在控制台打印的完整报表文本。 */
    public String formatReport(List<GradeReport> reports) {
        Objects.requireNonNull(reports, "成绩列表不能为空");
        StringBuilder builder = new StringBuilder();
        builder.append("学号       姓名        平时    期中    期末     总评  等级\n");
        builder.append("---------------------------------------------------------------\n");
        for (GradeReport report : reports) {
            builder.append(report.toTableRow()).append('\n');
        }
        builder.append("---------------------------------------------------------------\n");
        builder.append(String.format(Locale.ROOT, "班级平均分：%.1f%n", averageScore(reports)));
        return builder.toString();
    }
}
