package com.cuzns.gradelab;

import com.cuzns.gradelab.model.GradeReport;
import com.cuzns.gradelab.model.Student;
import com.cuzns.gradelab.service.GradeService;
import com.cuzns.gradelab.service.HonorRollService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 程序入口：加载类路径中的成绩 CSV，计算总评后输出格式化报表。
 */
public final class App {
    private static final Logger LOGGER = LogManager.getLogger(App.class);

    /** 工具类不需要创建实例。 */
    private App() {
    }

    /**
     * 启动学生成绩管理程序。
     *
     * @param args 命令行参数（当前版本不需要参数）
     */
    public static void main(String[] args) {
        LOGGER.info("学生成绩管理程序启动");
        GradeService service = new GradeService();
        try {
            // 1. 从 src/main/resources 读取数据；打包后由 Maven 放入 target/classes。
            List<Student> students = service.loadStudents("scores.csv");
            // 2. 计算总评与等级，再生成控制台报表。
            List<GradeReport> reports = service.evaluateAll(students);
            // 报表中包含中文，显式使用 UTF-8，避免 Windows 默认代码页造成乱码。
            PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
            out.println();
            out.println("                学生成绩汇总表");
            out.println("课程：Java 程序设计    总评 = 平时×20% + 期中×30% + 期末×50%");
            out.print(service.formatReport(reports));
            // 3. 在成绩汇总表之后追加优秀学生荣誉榜，展示协作新增功能。
            out.println();
            out.print(new HonorRollService().formatHonorRoll(reports));
            out.flush();
            LOGGER.info("成绩报表输出完成，共 {} 条记录", reports.size());
        } catch (IOException exception) {
            // 读取失败时记录完整异常，并返回非零退出码，便于脚本或构建工具判断。
            LOGGER.error("读取成绩数据失败：{}", exception.getMessage(), exception);
            System.exit(1);
        }
    }
}
