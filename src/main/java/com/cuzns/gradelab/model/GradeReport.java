package com.cuzns.gradelab.model;

import java.util.Locale;
import java.util.Objects;

/**
 * 单名学生的成绩汇总结果，包括原始成绩、总评成绩和等级。
 *
 * @param student    学生原始成绩
 * @param totalScore 按权重计算并保留一位小数的总评成绩
 * @param grade      总评对应的五级制等级
 */
public record GradeReport(Student student, double totalScore, String grade) {

    /** 对汇总结果进行基本校验，防止传入不完整的数据。 */
    public GradeReport {
        Objects.requireNonNull(student, "学生信息不能为空");
        Objects.requireNonNull(grade, "等级不能为空");
    }

    /** 返回一行对齐的文本，供控制台报表直接输出。 */
    public String toTableRow() {
        return String.format(Locale.ROOT, "%-10s %-8s %7.1f %7.1f %7.1f %8.1f  %-6s",
                student.getId(), student.getName(), student.getUsualScore(),
                student.getMidtermScore(), student.getFinalScore(), totalScore, grade);
    }
}
