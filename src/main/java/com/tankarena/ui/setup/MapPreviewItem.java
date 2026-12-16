package com.tankarena.ui.setup;

import java.util.List;
import java.util.Objects;

/** 保存部署界面所需的地图信息和字符网格。 */
public final class MapPreviewItem {
    static final int GRID_COLUMNS = 24;
    static final int GRID_ROWS = 15;

    private static final List<MapPreviewItem> DEFAULT_MAPS = List.of(
            new MapPreviewItem("01_crossfire", "01_crossfire 交叉火力",
                    "中央掩体切分射线，两翼通道适合绕后。", "交叉射界", List.of(
                            "########################",
                            "#......................#",
                            "#......................#",
                            "#..E.###...............#",
                            "#......................#",
                            "#.......###............#",
                            "#..........##..........#",
                            "#.1..##....PP....##..2.#",
                            "#..........##..........#",
                            "#............###.......#",
                            "#......................#",
                            "#...............###.E..#",
                            "#......................#",
                            "#......................#",
                            "########################")),
            new MapPreviewItem("02_ricochet_hall", "02_ricochet_hall 跳弹回廊",
                    "平行墙面形成狭长通道，可借反弹攻击掩体后的目标。", "跳弹通道", List.of(
                            "########################",
                            "#......................#",
                            "#........#.............#",
                            "#..E.....#.............#",
                            "#....############......#",
                            "#......................#",
                            "#......................#",
                            "#.1######..PP..######2.#",
                            "#......................#",
                            "#......................#",
                            "#......############....#",
                            "#.............#.....E..#",
                            "#.............#........#",
                            "#......................#",
                            "########################")),
            new MapPreviewItem("03_fortress_core", "03_fortress_core 装甲堡垒",
                    "内圈四面设有入口，争夺中央补给时留意侧翼。", "中央争夺", List.of(
                            "########################",
                            "#......................#",
                            "#......................#",
                            "#..E...................#",
                            "#......####..####......#",
                            "#......#........#......#",
                            "#......#........#......#",
                            "#.1........PP........2.#",
                            "#......#........#......#",
                            "#......#........#......#",
                            "#......####..####......#",
                            "#...................E..#",
                            "#......................#",
                            "#......................#",
                            "########################")),
            new MapPreviewItem("04_twin_pillars", "04_twin_pillars 双柱阵地",
                    "两座厚掩体隔开侧翼，穿越中间空地时容易暴露。", "双柱掩体", List.of(
                            "########################",
                            "#......................#",
                            "#......................#",
                            "#..E...................#",
                            "#......##......##......#",
                            "#......##......##......#",
                            "#......##......##......#",
                            "#.1....##..PP..##....2.#",
                            "#......##......##......#",
                            "#......##......##......#",
                            "#......##......##......#",
                            "#...................E..#",
                            "#......................#",
                            "#......................#",
                            "########################")));

    private final String mapId;
    private final String displayName;
    private final String description;
    private final String tacticalTag;
    private final List<String> gridRows;

    /**
     * 创建地图预览并保存网格的不可变副本。
     * @param mapId 地图标识
     * @param displayName 地图名称
     * @param description 战术说明
     * @param tacticalTag 战术标签
     * @param gridRows 由 15 行、每行 24 个地图字符组成的网格
     * @throws NullPointerException 任一参数或网格行为空
     * @throws IllegalArgumentException 网格尺寸或字符不合法
     */
    public MapPreviewItem(String mapId, String displayName, String description, String tacticalTag,
            List<String> gridRows) {
        this.mapId = Objects.requireNonNull(mapId, "mapId");
        this.displayName = Objects.requireNonNull(displayName, "displayName");
        this.description = Objects.requireNonNull(description, "description");
        this.tacticalTag = Objects.requireNonNull(tacticalTag, "tacticalTag");
        this.gridRows = List.copyOf(gridRows);
        if (this.gridRows.size() != GRID_ROWS) {
            throw new IllegalArgumentException("地图必须包含 15 行");
        }
        for (String row : this.gridRows) {
            if (row.length() != GRID_COLUMNS || !row.matches("[#.12EP]+")) {
                throw new IllegalArgumentException("地图每行必须包含 24 个有效字符");
            }
        }
    }

    /**
     * 获取地图标识。
     * @return 地图标识
     */
    public String getMapId() {
        return mapId;
    }

    /**
     * 获取地图名称。
     * @return 地图名称
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * 获取战术说明。
     * @return 战术说明
     */
    public String getDescription() {
        return description;
    }

    /**
     * 获取战术标签。
     * @return 战术标签
     */
    public String getTacticalTag() {
        return tacticalTag;
    }

    /**
     * 获取地图字符网格。
     * @return 不可变的网格行列表
     */
    public List<String> getGridRows() {
        return gridRows;
    }

    /**
     * 获取默认的四张战术地图。
     * @return 不可变的默认地图列表
     */
    public static List<MapPreviewItem> defaultSamples() {
        return DEFAULT_MAPS;
    }
}
