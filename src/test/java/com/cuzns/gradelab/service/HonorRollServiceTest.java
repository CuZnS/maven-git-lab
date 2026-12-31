package com.cuzns.gradelab.service;

import com.cuzns.gradelab.model.GradeReport;
import com.cuzns.gradelab.model.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * HonorRollService 的单元测试：验证优秀线、排序稳定性与空结果提示。
 */
@DisplayName("荣誉榜服务单元测试")
class HonorRollServiceTest {
    private final HonorRollService service = new HonorRollService();

    @Test
    @DisplayName("应只保留总评90分及以上的学生并按总评降序排列")
    void shouldSelectAndSortHonorStudents() {
        List<GradeReport> reports = List.of(
                new GradeReport(new Student("S003", "测试丙", 80, 80, 80), 80.0, "良好"),
                new GradeReport(new Student("S001", "测试甲", 90, 90, 90), 90.0, "优秀"),
                new GradeReport(new Student("S004", "测试丁", 95, 95, 95), 95.0, "优秀"),
                new GradeReport(new Student("S002", "测试乙", 89.9, 89.9, 89.9), 89.9, "良好"));

        List<GradeReport> result = service.selectHonorStudents(reports);

        assertEquals(2, result.size());
        assertEquals("S004", result.get(0).student().getId());
        assertEquals("S001", result.get(1).student().getId());
        assertTrue(result.stream().allMatch(report -> report.totalScore() >= 90.0));
    }

    @Test
    @DisplayName("总评相同时应按学号升序排列")
    void shouldUseStableTieBreaker() {
        List<GradeReport> reports = List.of(
                new GradeReport(new Student("S010", "测试庚", 90, 90, 90), 90.0, "优秀"),
                new GradeReport(new Student("S002", "测试乙", 90, 90, 90), 90.0, "优秀"));

        List<GradeReport> result = service.selectHonorStudents(reports);

        assertEquals(List.of("S002", "S010"),
                result.stream().map(report -> report.student().getId()).toList());
    }

    @Test
    @DisplayName("无人达到优秀线时应输出友好提示")
    void shouldShowEmptyMessage() {
        List<GradeReport> reports = List.of(
                new GradeReport(new Student("S005", "测试戊", 70, 70, 70), 70.0, "中等"));

        String text = service.formatHonorRoll(reports);

        assertTrue(text.contains("没有"));
        assertTrue(text.contains("90 分"));
    }

    @Test
    @DisplayName("成绩列表为 null 时应快速失败")
    void shouldRejectNullReports() {
        assertThrows(NullPointerException.class, () -> service.selectHonorStudents(null));
    }
}
