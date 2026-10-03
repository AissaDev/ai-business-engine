package com.aibusinessengine.audit;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiExecutionLogService {
    private final AiExecutionLogRepository repository;

    public AiExecutionLogService(AiExecutionLogRepository repository) {
        this.repository = repository;
    }

    public AiExecutionLog start(String capability, String knowledgeVersion, String model,
                                int bankTransactionCount, int accountingEntryCount) {
        return repository.save(new AiExecutionLog(
                capability, knowledgeVersion, model, bankTransactionCount, accountingEntryCount));
    }

    public void completed(AiExecutionLog log, String summary) {
        log.complete(summary);
        repository.save(log);
    }

    public void failed(AiExecutionLog log, Exception exception) {
        log.fail(exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage());
        repository.save(log);
    }

    public List<AiExecutionLog> recent() {
        return repository.findTop20ByOrderByStartedAtDesc();
    }
}
