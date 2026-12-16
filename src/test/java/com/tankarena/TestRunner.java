package com.tankarena;

/**
 * 项目纯 Java 断言测试统一入口。
 * 仅依次委托调用三大模块测试套件，避免三人并行开发时产生合并冲突。
 * 运行方式：{@code java -ea -cp "out/main;out/test" com.tankarena.TestRunner}
 */
public final class TestRunner {

    /**
     * 私有构造方法，禁止外部实例化测试入口类。
     */
    private TestRunner() {
    }

    /**
     * 启动并运行全部模块单元测试。
     *
     * @param args 命令行参数（当前未使用）
     * @throws IllegalStateException 如果 JVM 未通过 {@code -ea} 开启断言检查
     */
    public static void main(String[] args) {
        verifyAssertionsEnabled();

        EngineTests.runAll();
        AiMapTests.runAll();
        UiStorageTests.runAll();

        System.out.println("========================================");
        System.out.println("全部单元测试通过！");
        System.out.println("========================================");
    }

    /**
     * 校验当前 JVM 已启用 {@code assert} 断言，避免误在未开启 {@code -ea} 时得出假通过结果。
     *
     * @throws IllegalStateException 如果未启用断言
     */
    private static void verifyAssertionsEnabled() {
        boolean assertionsEnabled = false;
        assert (assertionsEnabled = true);
        if (!assertionsEnabled) {
            throw new IllegalStateException("未开启 Java 断言，请使用 java -ea 参数运行测试。");
        }
    }
}
