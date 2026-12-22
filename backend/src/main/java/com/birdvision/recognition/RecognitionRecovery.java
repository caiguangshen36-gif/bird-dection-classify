package com.birdvision.recognition;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 启动兜底：把上次进程在「已建 PROCESSING 记录、尚未推理完成」之间崩溃而残留的
 * 孤儿记录置为 FAILED，避免它们永远停在"处理中"。与 recognize() 的非事务结构互补——
 * 不在 AI 推理期间占用数据库事务，而是用启动清扫来兜底。
 */
@Component
public class RecognitionRecovery implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RecognitionRecovery.class);

    private final RecognitionRecordRepository recordRepository;

    public RecognitionRecovery(RecognitionRecordRepository recordRepository) {
        this.recordRepository = recordRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<RecognitionRecord> orphans = recordRepository.findByStatus(RecognitionRecord.Status.PROCESSING);
        if (orphans.isEmpty()) {
            return;
        }
        for (RecognitionRecord record : orphans) {
            record.setStatus(RecognitionRecord.Status.FAILED);
            record.setErrorMessage("服务重启，识别任务中断");
        }
        recordRepository.saveAll(orphans);
        log.warn("[识别] 已把 {} 条孤儿 PROCESSING 记录置为 FAILED", orphans.size());
    }
}
