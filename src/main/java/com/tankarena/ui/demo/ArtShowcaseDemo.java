package com.tankarena.ui.demo;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.render.ArenaSceneRenderer;
import com.tankarena.ui.theme.ArenaTheme;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;

/** 提供可交互美术演示和可重复的离屏四格 PNG 导出入口。 */
public final class ArtShowcaseDemo {
    private static final String WINDOW_TITLE = "Tactical Tank Arena - 美术与特效预览";
    private static final int SHEET_COLUMNS = 2;
    private static final double[] SHEET_TIMES = {0, 0.10, 0.22, 0.45};
    private static final String[] SHEET_LABELS = {"炮口闪光", "跳弹与受击", "击毁白闪", "烟环与碎片"};

    /** 禁止实例化演示入口。 */
    private ArtShowcaseDemo() {
    }

    /**
     * 解析启动选项，运行 Swing 窗口或导出 PNG。
     * @param args 可选的 {@code --export-sheet <path>} 参数
     */
    public static void main(String[] args) {
        if (args.length > 0 && "--export-sheet".equals(args[0])) {
            if (args.length < 2) {
                System.err.println("用法：ArtShowcaseDemo --export-sheet <path>");
                System.exit(1);
            }
            try {
                Path target = Path.of(args[1]).toAbsolutePath().normalize();
                exportSheet(target);
                System.out.println(target);
            } catch (IOException | InvalidPathException exception) {
                System.err.println("无法导出预览图：" + exception.getMessage());
                System.exit(1);
            }
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("窗口模式需要图形环境，可使用 --export-sheet <path> 导出 PNG。");
            return;
        }
        SwingUtilities.invokeLater(ArtShowcaseDemo::showWindow);
    }

    /** 创建窗口并启动 Swing 事件线程上的定时更新。 */
    private static void showWindow() {
        JFrame window = new JFrame(WINDOW_TITLE);
        ShowcasePanel panel = new ShowcasePanel();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setContentPane(panel);
        window.setResizable(false);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        panel.start();
    }

    /**
     * 使用同一场景渲染器生成四格 PNG。
     * @param target 输出文件路径
     * @throws IOException 无法写入 PNG 时抛出
     */
    private static void exportSheet(Path target) throws IOException {
        int width = GameConfig.WINDOW_WIDTH;
        int height = GameConfig.WINDOW_HEIGHT;
        BufferedImage sheet = new BufferedImage(SHEET_COLUMNS * width, 2 * height, BufferedImage.TYPE_INT_RGB);
        ArenaSceneRenderer renderer = new ArenaSceneRenderer();
        ShowcaseTimeline timeline = new ShowcaseTimeline();
        Graphics2D graphics = sheet.createGraphics();
        try {
            int completedSteps = 0;
            for (int index = 0; index < SHEET_TIMES.length; index++) {
                double time = SHEET_TIMES[index];
                int frame = (int) Math.round(time * GameConfig.TARGET_FPS);
                while (completedSteps < frame) {
                    timeline.step();
                    completedSteps++;
                }
                Graphics2D tile = (Graphics2D) graphics.create(index % SHEET_COLUMNS * width,
                        index / SHEET_COLUMNS * height, width, height);
                try {
                    renderer.render(tile, timeline.snapshot(), timeline.effects());
                    paintBadge(tile, "t=" + String.format(Locale.ROOT, "%.2fs", time),
                            GameConfig.WINDOW_WIDTH - 22, true);
                    paintBadge(tile, SHEET_LABELS[index], 24, false);
                    tile.setColor(ArenaTheme.PERIMETER);
                    tile.drawRect(0, 0, width - 1, height - 1);
                } finally {
                    tile.dispose();
                }
            }
        } finally {
            graphics.dispose();
        }
        if (!ImageIO.write(sheet, "png", target.toFile())) {
            throw new IOException("当前环境没有可用的 PNG 编码器");
        }
    }

    /**
     * 绘制小型战术标签，用于帧时间和键位提示。
     * @param graphics 目标画布
     * @param text 标签文字
     * @param anchorX 标签的对齐横坐标
     * @param rightAligned 是否以右边缘对齐
     */
    private static void paintBadge(Graphics2D graphics, String text, int anchorX, boolean rightAligned) {
        Graphics2D badge = (Graphics2D) graphics.create();
        try {
            ArenaTheme.applyHighQualityHints(badge);
            badge.setFont(ArenaTheme.LABEL_FONT);
            int width = badge.getFontMetrics().stringWidth(text) + 24;
            int x = rightAligned ? anchorX - width : anchorX;
            badge.setColor(ArenaTheme.withAlpha(ArenaTheme.HUD_BACKGROUND, 236));
            badge.fillRoundRect(x, 23, width, 26, 7, 7);
            badge.setColor(ArenaTheme.PERIMETER);
            badge.drawRoundRect(x, 23, width, 26, 7, 7);
            badge.setColor(ArenaTheme.BLUE_PRIMARY);
            badge.fillRect(x, 30, 2, 12);
            badge.setColor(ArenaTheme.HUD_TEXT);
            badge.drawString(text, x + 12, 40);
        } finally {
            badge.dispose();
        }
    }

    /** 承载演示、键位和固定时间步更新的 Swing 画布。 */
    private static final class ShowcasePanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final double MAX_FRAME_SECONDS = 0.08;
        // 定时器提前唤醒，降低 Windows 将 16 毫秒延迟向上取整的影响。
        private static final int TIMER_DELAY_MILLISECONDS = 1000 / GameConfig.TARGET_FPS - 2;

        private final ArenaSceneRenderer renderer = new ArenaSceneRenderer();
        private final ShowcaseTimeline timeline = new ShowcaseTimeline();
        private final Timer timer = new Timer(TIMER_DELAY_MILLISECONDS, event -> tick());
        private final BufferedImage frameBuffer = new BufferedImage(GameConfig.WINDOW_WIDTH,
                GameConfig.WINDOW_HEIGHT, BufferedImage.TYPE_INT_RGB);
        private long lastUpdate;
        private double accumulatedSeconds;
        private boolean showHints = true;

        /** 设置 960 × 648 内容尺寸并注册窗口级按键。 */
        ShowcasePanel() {
            setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
            for (int index = 1; index <= 5; index++) {
                int action = index;
                bind(KeyEvent.VK_0 + index, "effect-" + index, () -> timeline.trigger(action));
            }
            bind(KeyEvent.VK_SPACE, "pause", timeline::togglePause);
            bind(KeyEvent.VK_R, "reset", () -> {
                timeline.reset();
                accumulatedSeconds = 0;
                lastUpdate = System.nanoTime();
            });
            bind(KeyEvent.VK_H, "hints", () -> showHints = !showHints);
        }

        /** 启动以系统单调时间为准的动画定时器。 */
        void start() {
            lastUpdate = System.nanoTime();
            timer.start();
        }

        /**
         * 将窗口级 Swing 按键映射到演示动作。
         * @param keyCode Swing 按键编号
         * @param name 动作映射名称
         * @param action 按键触发的操作
         */
        private void bind(int keyCode, String name, Runnable action) {
            InputMap input = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap actions = getActionMap();
            input.put(KeyStroke.getKeyStroke(keyCode, 0), name);
            actions.put(name, new KeyAction(action));
        }

        /** 收集实际经过的时间，并用固定步长补齐更新。 */
        private void tick() {
            long now = System.nanoTime();
            accumulatedSeconds += Math.min(MAX_FRAME_SECONDS, (now - lastUpdate) / 1_000_000_000.0);
            lastUpdate = now;
            if (accumulatedSeconds < GameConfig.FIXED_TIME_STEP) {
                return;
            }
            while (accumulatedSeconds >= GameConfig.FIXED_TIME_STEP) {
                timeline.step();
                accumulatedSeconds -= GameConfig.FIXED_TIME_STEP;
            }
            repaint();
        }

        /**
         * 绘制当前快照和可隐藏的键位提示。
         * @param graphics Swing 提供的画布
         */
        @Override
        protected void paintComponent(Graphics graphics) {
            // 将透明图层在内存中合成，窗口只需接收一次完整的不透明画面。
            Graphics2D canvas = frameBuffer.createGraphics();
            try {
                renderer.render(canvas, timeline.snapshot(), timeline.effects());
                if (showHints) {
                    paintBadge(canvas, "1 开火   2 跳弹   3 受击   4 击毁   5 拾取", 24, false);
                }
            } finally {
                canvas.dispose();
            }
            graphics.drawImage(frameBuffer, 0, 0, null);
        }

        /** 运行已绑定的演示动作并立即请求重绘。 */
        private final class KeyAction extends AbstractAction {
            private static final long serialVersionUID = 1L;
            private final Runnable action;

            /**
             * 将一个演示操作包装成 Swing 动作。
             * @param action 需要调用的操作
             */
            KeyAction(Runnable action) {
                this.action = action;
            }

            /**
             * 执行演示操作后刷新画面。
             * @param event Swing 按键事件
             */
            @Override
            public void actionPerformed(ActionEvent event) {
                action.run();
                repaint();
            }
        }
    }
}
