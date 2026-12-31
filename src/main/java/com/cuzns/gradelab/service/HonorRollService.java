package com.cuzns.gradelab.service;

import com.cuzns.gradelab.model.GradeReport;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * 优秀学生荣誉榜：从总评结果中筛选优秀学生并按总评从高到低排列。
 *
 * <p>该功能由协作分支的模拟合作者补充，用于演示多人迭代开发。</p>
 */
public class HonorRollService {
    private static final Logger LOGGER = LogManager.getLogger(HonorRollService.class);

    /** 入选荣誉榜的最低总评成绩。 */
    public static final double HONOR_THRESHOLD = 90.0;

    /**
     * 筛选并排序优秀学生。
     *
     * <p>总评相同时按学号升序排列，保证输出顺序稳定。返回新列表，
     * 不修改调用者传入的原始成绩列表。</p>
     *
     * @param reports 全部学生的总评结果
     * @return 总评不低于 90 分的学生，按总评降序、学号升序排列
     */
    public List<GradeReport> selectHonorStudents(List<GradeReport> reports) {
        Objects.requireNonNull(reports, "成绩列表不能为空");
        return reports.stream()
                .filter(report -> report.totalScore() >= HONOR_THRESHOLD)
                .sorted(Comparator.comparingDouble(GradeReport::totalScore)
                        .reversed()
                        .thenComparing(report -> report.student().getId()))
                .toList();
    }

    /**
     * 生成适合控制台展示的荣誉榜文本。
     *
     * @param reports 全部学生的总评结果
     * @return 荣誉榜；若无人达到优秀标准则返回说明文字
     */
    public String formatHonorRoll(List<GradeReport> reports) {
        List<GradeReport> honorStudents = selectHonorStudents(reports);
        LOGGER.info("荣誉榜筛选完成，共有 {} 名学生达到优秀标准", honorStudents.size());
        if (honorStudents.isEmpty()) {
            return "荣誉榜：本次没有总评达到 90 分的优秀学生。\n";
        }

        StringBuilder builder = new StringBuilder();
        builder.append("荣誉榜（总评 ≥ 90 分）\n");
        builder.append("名次  学号       姓名        总评\n");
        builder.append("-----------------------------------\n");
        int rank = 1;
        for (GradeReport report : honorStudents) {
            builder.append(String.format("%-4d  %-10s %-8s %6.1f%n",
                    rank++, report.student().getId(), report.student().getName(),
                    report.totalScore()));
        }
        return builder.toString();
    }
}
