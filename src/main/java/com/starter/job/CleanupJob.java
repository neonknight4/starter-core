package com.starter.job;

import com.starter.util.dao.BaseDao;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CleanupJob {

    private static final Logger LOG = Logger.getLogger(CleanupJob.class.getName());

    private static final String CLEAR_EMAIL_TOKENS_SQL =
            "UPDATE app_user SET email_token = NULL, email_token_expires_at = NULL "
            + "WHERE email_token IS NOT NULL AND email_token_expires_at < NOW()";
    private static final String DELETE_API_TOKENS_SQL =
            "DELETE FROM api_token "
            + "WHERE expires_at < NOW() AND (refresh_expires_at IS NULL OR refresh_expires_at < NOW())";

    private final AppJobLogDao jobLogDao = new AppJobLogDao();
    private final Executor executor = new Executor();

    public void run() {
        long logId = -1;
        try {
            logId = jobLogDao.insertStart("cleanup");
            int emailTokensCleared = executor.execute(CLEAR_EMAIL_TOKENS_SQL);
            int apiTokensDeleted = executor.execute(DELETE_API_TOKENS_SQL);
            String details = "email_tokens_cleared=" + emailTokensCleared
                    + ", api_tokens_deleted=" + apiTokensDeleted;
            jobLogDao.updateFinished(logId, "SUCCESS", details);
            LOG.info("Cleanup job done: " + details);
        } catch (SQLException ex) {
            LOG.log(Level.WARNING, "Cleanup job failed", ex);
            if (logId >= 0) {
                try {
                    jobLogDao.updateFinished(logId, "FAILED", ex.getMessage());
                } catch (SQLException ignored) {
                }
            }
        }
    }

    private static class Executor extends BaseDao {
        int execute(String sql) throws SQLException {
            return super.execute(sql);
        }
    }
}
