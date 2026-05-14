package com.starter.job;

import com.starter.util.dao.BaseDao;
import java.sql.SQLException;

public class AppJobLogDao extends BaseDao {

    private static final String INSERT_SQL =
            "INSERT INTO app_job_log (job_name, started_at, status) VALUES (?, NOW(), 'RUNNING')";
    private static final String UPDATE_SQL =
            "UPDATE app_job_log SET finished_at = NOW(), status = ?, details = ? WHERE id = ?";

    public long insertStart(String jobName) throws SQLException {
        return executeAndGetId(INSERT_SQL, jobName);
    }

    public void updateFinished(long id, String status, String details) throws SQLException {
        execute(UPDATE_SQL, status, details, id);
    }
}
