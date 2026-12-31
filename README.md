# maven-git-lab

编程实践（二）——基于 Maven 与 Git 的学生成绩管理程序。项目读取
`src/main/resources/scores.csv` 中的平时、期中、期末成绩，按权重计算总评、
评定五级制等级，并在控制台输出成绩汇总表。

## 功能

- 使用 Apache Commons CSV 读取 UTF-8 编码的成绩数据；
- 按“平时 20% + 期中 30% + 期末 50%”计算总评，结果保留一位小数；
- 按 90/80/70/60 分界线评定优秀、良好、中等、及格、不及格；
- 自动筛选总评不低于 90 分的优秀学生，并按成绩生成荣誉榜；
- 使用 Apache Commons Lang 校验输入，使用 Log4j 2 记录运行日志；
- 使用 JUnit 5 对核心计算与 CSV 读取进行自动化测试；
- 使用 Maven 统一管理依赖、编译、测试、打包与运行。

## 目录结构

```text
maven-git-lab/
├── pom.xml                                  Maven 项目描述文件
├── README.md                                项目说明
├── .gitignore                               忽略构建产物与本地 IDE 文件
├── .gitattributes                           统一文本换行规则
├── src/
│   ├── main/
│   │   ├── java/com/cuzns/gradelab/
│   │   │   ├── App.java                     程序入口
│   │   │   ├── model/
│   │   │   │   ├── Student.java             学生成绩实体
│   │   │   │   └── GradeReport.java         总评与等级汇总结果
│   │   │   └── service/
│   │   │       ├── GradeService.java        读取、计算、评级与统计
│   │   │       └── HonorRollService.java    优秀学生筛选与荣誉榜
│   │   └── resources/
│   │       ├── scores.csv                   主程序使用的成绩数据
│   │       └── log4j2.xml                   Log4j 2 日志配置
│   └── test/
│       ├── java/com/cuzns/gradelab/service/  JUnit 5 测试源码
│       └── resources/                       测试专用数据
└── target/                                  Maven 生成的构建产物（不提交）
```

## 环境

- JDK 17 及以上（本机使用 JDK 27，编译目标为 Java 17）；
- Apache Maven 3.10.3（由 Apache 官网下载的二进制发行包）；
- Git 2.40 及以上。

## 构建与运行

```bash
# 清理并执行测试，然后把类和资源编译到 target/classes
mvn clean test

# 打包可执行 JAR；maven-dependency-plugin 同时把运行时依赖复制到 target/lib
mvn package

# 方式一：先编译，再由 Maven 执行插件运行
mvn compile exec:java

# 方式二：运行生成的 JAR（target/lib 必须与 JAR 保持相对位置）
java -jar target/maven-git-lab-1.0.0.jar

# 查看依赖树与运行时类路径，验证依赖已由 Maven 自动解析
mvn dependency:tree
mvn dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
```

## 团队协作约定

1. 开始修改前先执行 `git pull`，确保本地分支包含远端最新提交；
2. 每次提交只完成一个明确目标，提交说明统一使用 `feat`、`fix`、`test`、`docs`、`chore` 等前缀；
3. 提交前执行 `mvn clean test`，确认全部自动化测试通过，且不提交 `target/`、密码或账号令牌；
4. 推送前再次拉取远端变更，出现冲突时由相关人员协商解决后再提交；
5. 使用 `git log --oneline --graph --decorate` 查看版本历史，使用 `git show <提交号>` 查看某次变更；
6. 需要撤销已经进入历史的提交时优先使用 `git revert`，它会生成新的反向提交，不破坏团队共享的历史。

## 成绩规则

总评成绩 = 平时成绩 × 20% + 期中成绩 × 30% + 期末成绩 × 50%。

| 总评成绩 | 等级 |
| --- | --- |
| 90～100 | 优秀 |
| 80～89.9 | 良好 |
| 70～79.9 | 中等 |
| 60～69.9 | 及格 |
| 0～59.9 | 不及格 |

## 示例输出

```text
                学生成绩汇总表
课程：Java 程序设计    总评 = 平时×20% + 期中×30% + 期末×50%
学号       姓名        平时    期中    期末     总评  等级
---------------------------------------------------------------
2025001    张晨          88.0    84.0    90.0     87.8  良好
2025002    李雨桐        92.0    89.0    95.0     92.6  优秀
2025003    王浩然        76.0    72.0    80.0     76.8  中等
2025004    赵思琪        85.0    91.0    88.0     88.3  良好
---------------------------------------------------------------
班级平均分：86.4
```
