package com.cuzns.gradelab.model;

import java.util.Objects;

/**
 * 学生成绩实体：保存学号、姓名以及录入的原始成绩。
 *
 * <p>实体采用不可变设计，创建后字段不会被修改，便于在多个服务之间安全传递。</p>
 */
public class Student {
    private final String id;
    private final String name;
    private final double usualScore;
    private final double midtermScore;
    private final double finalScore;

    /**
     * 创建一个学生成绩实体。
     *
     * @param id          学号，不能为空
     * @param name        姓名，不能为空
     * @param usualScore  平时成绩，范围 0～100
     * @param midtermScore 期中成绩，范围 0～100
     * @param finalScore  期末成绩，范围 0～100
     */
    public Student(String id, String name, double usualScore,
                   double midtermScore, double finalScore) {
        this.id = requireText(id, "学号");
        this.name = requireText(name, "姓名");
        this.usualScore = requireScore(usualScore, "平时成绩");
        this.midtermScore = requireScore(midtermScore, "期中成绩");
        this.finalScore = requireScore(finalScore, "期末成绩");
    }

    /** 检查文本字段非空，并去除首尾空白。 */
    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + "不能为空");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + "不能为空");
        }
        return trimmed;
    }

    /** 检查百分制成绩是否处于合法区间。 */
    private static double requireScore(double score, String fieldName) {
        if (Double.isNaN(score) || score < 0 || score > 100) {
            throw new IllegalArgumentException(fieldName + "必须在 0～100 之间");
        }
        return score;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getUsualScore() {
        return usualScore;
    }

    public double getMidtermScore() {
        return midtermScore;
    }

    public double getFinalScore() {
        return finalScore;
    }

    /** 返回便于日志记录的学生信息，不包含计算后的总评成绩。 */
    @Override
    public String toString() {
        return "Student{id='" + id + "', name='" + name + "', usual=" + usualScore
                + ", midterm=" + midtermScore + ", final=" + finalScore + '}';
    }
}
