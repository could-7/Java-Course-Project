package com.tankarena.ui.demo;

import com.tankarena.config.GameConfig;
import com.tankarena.ui.menu.MenuAction;
import com.tankarena.ui.menu.PersonaMenuPanel;
import com.tankarena.ui.theme.ArenaTheme;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/** 提供交互式主菜单预览和确定性的四格 PNG 导出。 */
public final class MenuShowcaseDemo {
    private static final String WINDOW_TITLE = "Tactical Tank Arena - P5 风格主菜单预览";
    private static final String[] SHEET_LABELS = {"1 默认主菜单", "2 选单张力切换", "3 确认冲击反馈", "4 预告信彩蛋"};
    private static final Color BADGE_INK = new Color(0x0A0A0D);
    private static final Color BADGE_PAPER = new Color(0xF8FAFC);

    /** 禁止实例化预览入口。 */
    private MenuShowcaseDemo() {
    }

    /**
     * 解析启动参数，在图形环境中打开预览或直接导出四格 PNG。
     * @param args 可传入 {@code --export-sheet <path>} 指定 PNG 输出路径
     */
    public static void main(String[] args) {
        if (args.length > 0 && "--export-sheet".equals(args[0])) {
            if (args.length < 2) {
                System.err.println("用法：MenuShowcaseDemo --export-sheet <path>");
                System.exit(1);
                return;
            }
            try {
                Path target = Path.of(args[1]).toAbsolutePath().normalize();
                exportSheet(target);
                System.out.println(target);
            } catch (IOException | InvalidPathException exception) {
                System.err.println("无法导出菜单预览图：" + exception.getMessage());
                System.exit(1);
            }
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("窗口模式需要图形环境，可用 --export-sheet <path> 导出 PNG。");
            return;
        }
        SwingUtilities.invokeLater(MenuShowcaseDemo::showWindow);
    }

    /** 打开固定尺寸预览，在 Swing 事件线程中按固定时间步更新动画。 */
    private static void showWindow() {
        PersonaMenuPanel panel = new PersonaMenuPanel();
        panel.setMenuListener((action, mode, difficulty, mapName) -> {
            if (action == MenuAction.EXIT) {
                panel.showStatusToast("已触发退出操作（预览模式保持窗口开启）");
            }
        });
        JFrame window = new JFrame(WINDOW_TITLE);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setContentPane(panel);
        window.setResizable(false);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        panel.requestFocusInWindow();

        Timer timer = new Timer(1000 / GameConfig.TARGET_FPS, event -> {
            panel.stepSimulation(GameConfig.FIXED_TIME_STEP);
            panel.repaint();
        });
        timer.start();
    }

    /**
     * 使用同一菜单实例和固定时间步绘制四种状态。
     * @param target PNG 输出路径
     * @throws IOException 无法写出 PNG 时抛出
     */
    private static void exportSheet(Path target) throws IOException {
        int width = GameConfig.WINDOW_WIDTH;
        int height = GameConfig.WINDOW_HEIGHT;
        BufferedImage sheet = new BufferedImage(2 * width, 2 * height, BufferedImage.TYPE_INT_RGB);
        PersonaMenuPanel panel = new PersonaMenuPanel();
        Graphics2D graphics = sheet.createGraphics();
        try {
            paintTile(graphics, panel, 0);
            panel.moveSelection(1);
            panel.cycleOption(2);
            advance(panel, 7);
            paintTile(graphics, panel, 1);
            panel.moveSelection(1);
            panel.cycleOption(1);
            panel.confirmSelection();
            advance(panel, 1);
            paintTile(graphics, panel, 2);
            panel.triggerCallingCard();
            advance(panel, 36);
            paintTile(graphics, panel, 3);
        } finally {
            graphics.dispose();
        }
        if (!ImageIO.write(sheet, "png", target.toFile())) {
            throw new IOException("当前环境没有可用的 PNG 编码器");
        }
    }

    /**
     * 将菜单动画推进若干固定帧。
     * @param panel 预览菜单
     * @param frames 推进的帧数
     */
    private static void advance(PersonaMenuPanel panel, int frames) {
        for (int index = 0; index < frames; index++) {
            panel.stepSimulation(GameConfig.FIXED_TIME_STEP);
        }
    }

    /**
     * 绘制单格画面并在左上角加上标记。
     * @param graphics 四格大图画布
     * @param panel 预览菜单
     * @param index 从左上到右下的格子索引
     */
    private static void paintTile(Graphics2D graphics, PersonaMenuPanel panel, int index) {
        int width = GameConfig.WINDOW_WIDTH;
        int height = GameConfig.WINDOW_HEIGHT;
        Graphics2D tile = (Graphics2D) graphics.create(index % 2 * width, index / 2 * height, width, height);
        try {
            panel.renderTo(tile);
            ArenaTheme.applyHighQualityHints(tile);
            tile.setFont(ArenaTheme.LABEL_FONT.deriveFont(14f));
            int right = 37 + tile.getFontMetrics().stringWidth(SHEET_LABELS[index]);
            tile.setColor(BADGE_PAPER);
            tile.fill(new Polygon(new int[]{10, right + 8, right, 15}, new int[]{9, 9, 38, 38}, 4));
            tile.setColor(BADGE_INK);
            tile.fill(new Polygon(new int[]{14, right + 3, right - 3, 18}, new int[]{12, 12, 34, 34}, 4));
            tile.setColor(ArenaTheme.BLUE_PRIMARY);
            tile.fillRect(18, 16, 3, 14);
            tile.setColor(BADGE_PAPER);
            tile.drawString(SHEET_LABELS[index], 26, 28);
            tile.setColor(BADGE_INK);
            tile.drawRect(0, 0, width - 1, height - 1);
        } finally {
            tile.dispose();
        }
    }
}
