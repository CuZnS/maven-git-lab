package com.cuzns.gradelab.service;

import com.cuzns.gradelab.model.GradeReport;
import com.cuzns.gradelab.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GradeService 的单元测试：覆盖权重计算、等级边界、CSV 读取和异常情况。
 */
@DisplayName("成绩服务单元测试")
class GradeServiceTest {
    private final GradeService service = new GradeService();

    @Test
    @DisplayName("总评应按平时20%、期中30%、期末50%计算")
    void shouldCalculateWeightedTotalScore() {
        // 80×0.2 + 90×0.3 + 100×0.5 = 16 + 27 + 50 = 93.0
        Student student = new Student("T001", "测试甲", 80, 90, 100);
        GradeReport report = service.evaluate(student);

        assertEquals(93.0, report.totalScore(), 0.0001);
        assertEquals("优秀", report.grade());
    }

    @ParameterizedTest(name = "总评 {0} 分对应 {1}")
    @CsvSource({
            "100, 优秀", "90, 优秀",
            "89.9, 良好", "80, 良好",
            "79.9, 中等", "70, 中等",
            "69.9, 及格", "60, 及格",
            "59.9, 不及格", "0, 不及格"
    })
    @DisplayName("等级评定应正确处理各档边界")
    void shouldGradeAtBoundaries(double score, String expectedGrade) {
        assertEquals(expectedGrade, service.gradeFor(score));
    }

    @Test
    @DisplayName("应从类路径 CSV 正确读取测试资源")
    void shouldLoadStudentsFromClasspath() throws IOException {
        List<Student> students = service.loadStudents("test-scores.csv");

        assertEquals(3, students.size());
        Student first = students.get(0);
        assertEquals("T001", first.getId());
        assertEquals("测试甲", first.getName());
        assertEquals(80.0, first.getUsualScore(), 0.0001);
        assertEquals(90.0, first.getMidtermScore(), 0.0001);
        assertEquals(100.0, first.getFinalScore(), 0.0001);
    }

    @Test
    @DisplayName("批量计算与平均分统计结果应正确")
    void shouldEvaluateAllAndAverageScore() throws IOException {
        List<Student> students = service.loadStudents("test-scores.csv");
        List<GradeReport> reports = service.evaluateAll(students);

        assertEquals(3, reports.size());
        // 93.0 + 73.0 + 55.5 = 221.5，平均分 73.8（四舍五入保留一位小数）
        assertEquals(93.0, reports.get(0).totalScore(), 0.0001);
        assertEquals(73.0, reports.get(1).totalScore(), 0.0001);
        assertEquals(55.5, reports.get(2).totalScore(), 0.0001);
        assertEquals(73.8, service.averageScore(reports), 0.0001);
    }

    @Test
    @DisplayName("格式化报表应包含表头、学生姓名和班级平均分")
    void shouldFormatReport() throws IOException {
        List<GradeReport> reports = service.evaluateAll(service.loadStudents("test-scores.csv"));
        String report = service.formatReport(reports);

        assertTrue(report.contains("学号"));
        assertTrue(report.contains("测试甲"));
        assertTrue(report.contains("班级平均分：73.8"));
    }

    @Test
    @DisplayName("资源不存在时应抛出带说明的 IOException")
    void shouldRejectMissingResource() {
        IOException exception = assertThrows(IOException.class,
                () -> service.loadStudents("not-exists.csv"));
        assertTrue(exception.getMessage().contains("找不到成绩资源"));
    }

    @Test
    @DisplayName("成绩超出 0～100 时应拒绝创建实体")
    void shouldRejectOutOfRangeScore() {
        assertThrows(IllegalArgumentException.class,
                () -> new Student("T004", "越界成绩", 101, 80, 90));
        assertThrows(IllegalArgumentException.class,
                () -> new Student("T005", "负分", 80, -1, 90));
    }

    @Test
    @DisplayName("空成绩列表不能计算平均分")
    void shouldRejectEmptyAverage() {
        assertThrows(IllegalArgumentException.class, () -> service.averageScore(List.of()));
    }
}
