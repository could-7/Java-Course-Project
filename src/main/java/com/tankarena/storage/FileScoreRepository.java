package com.tankarena.storage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** 使用本地 UTF-8 CSV 文件保存战绩。 */
public final class FileScoreRepository implements ScoreRepository {
    private static final System.Logger LOGGER = System.getLogger(FileScoreRepository.class.getName());
    private static final Object FILE_LOCK = new Object();
    // 合法 UTF-8 不会解码为孤立的代理字符，用它标记含有损坏字节的行。
    private static final String INVALID_UTF8 = "\uD800";

    private final Path filePath;

    /** 使用工作目录中的默认战绩文件。 */
    public FileScoreRepository() {
        this(Paths.get("data", "scores.csv"));
    }

    /**
     * 使用指定的战绩文件。
     * @param filePath CSV 文件路径
     * @throws NullPointerException 文件路径为空引用
     */
    public FileScoreRepository(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "filePath");
    }

    /**
     * 在文件末尾追加战绩，按需创建父目录。
     * @param record 要保存的战绩
     * @throws NullPointerException 战绩为空引用
     */
    @Override
    public void save(ScoreRecord record) {
        String line = Objects.requireNonNull(record, "record").toCsvLine();
        synchronized (FILE_LOCK) {
            try {
                Path parent = filePath.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                try (SeekableByteChannel file = Files.newByteChannel(filePath, StandardOpenOption.CREATE,
                        StandardOpenOption.READ, StandardOpenOption.WRITE)) {
                    long end = file.size();
                    if (end > 0) {
                        ByteBuffer lastByte = ByteBuffer.allocate(1);
                        file.position(end - 1);
                        file.read(lastByte);
                        if (lastByte.get(0) != '\n' && lastByte.get(0) != '\r') {
                            line = "\n" + line;
                        }
                    }
                    file.position(end);
                    ByteBuffer bytes = StandardCharsets.UTF_8.encode(line + "\n");
                    while (bytes.hasRemaining()) {
                        file.write(bytes);
                    }
                }
            } catch (IOException exception) {
                LOGGER.log(System.Logger.Level.WARNING, "无法保存战绩", exception);
            }
        }
    }

    /**
     * 读取并排序有效战绩。
     * @param limit 最多返回的条数
     * @return 不可修改的排名列表，条数上限非正时返回空列表
     */
    @Override
    public List<ScoreRecord> findTopRecords(int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return findAll().stream().sorted(ScoreRecord.RANKING_ORDER).limit(limit).toList();
    }

    /**
     * 按文件中的顺序读取有效战绩，跳过空行、表头与损坏行。
     * @return 不可修改的战绩列表，文件不存在时返回空列表
     */
    @Override
    public List<ScoreRecord> findAll() {
        List<ScoreRecord> records = new ArrayList<>();
        synchronized (FILE_LOCK) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(Files.newInputStream(filePath),
                    StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPLACE)
                            .replaceWith(INVALID_UTF8)))) {
                String line;
                boolean firstLine = true;
                while ((line = reader.readLine()) != null) {
                    if (firstLine && line.startsWith("\uFEFF")) {
                        line = line.substring(1);
                    }
                    firstLine = false;
                    if (line.contains(INVALID_UTF8)) {
                        continue;
                    }
                    ScoreRecord record = ScoreRecord.fromCsvLine(line);
                    if (record != null) {
                        records.add(record);
                    }
                }
            } catch (NoSuchFileException exception) {
                return List.of();
            } catch (IOException exception) {
                LOGGER.log(System.Logger.Level.WARNING, "无法读取战绩", exception);
            }
        }
        return List.copyOf(records);
    }

    /** 删除战绩文件，文件缺失时视为已清空。 */
    @Override
    public void clear() {
        synchronized (FILE_LOCK) {
            try {
                Files.deleteIfExists(filePath);
            } catch (IOException exception) {
                LOGGER.log(System.Logger.Level.WARNING, "无法清空战绩", exception);
            }
        }
    }
}
