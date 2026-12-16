package com.tankarena.storage;

import java.util.List;

/** 定义对战战绩的写入、查询与清空操作。 */
public interface ScoreRepository {
    /**
     * 保存一条战绩。
     * @param record 要保存的战绩
     * @throws NullPointerException 战绩为空引用
     */
    void save(ScoreRecord record);

    /**
     * 按胜局差、胜方局数和对局用时查询前列战绩。
     * @param limit 最多返回的条数
     * @return 不可修改的排名列表，条数上限非正时返回空列表
     */
    List<ScoreRecord> findTopRecords(int limit);

    /**
     * 查询所有可读取的战绩。
     * @return 不可修改的战绩列表
     */
    List<ScoreRecord> findAll();

    /** 清空已保存的战绩。 */
    void clear();
}
