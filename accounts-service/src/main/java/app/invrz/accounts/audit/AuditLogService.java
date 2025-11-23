package app.invrz.accounts.audit;

import java.time.LocalDateTime;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {
    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    public void record(String event, String actor, Map<String, Object> details) {
        log.info("[AUDIT] event={}, actor={}, time={}, details={}",
                 event, actor, LocalDateTime.now(), details);
    }
}