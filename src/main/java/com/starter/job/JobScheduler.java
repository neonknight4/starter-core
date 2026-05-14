package com.starter.job;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

@WebListener
public class JobScheduler implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(JobScheduler.class.getName());
    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "starter-job-scheduler");
            t.setDaemon(true);
            return t;
        });
        CleanupJob cleanupJob = new CleanupJob();
        scheduler.scheduleAtFixedRate(cleanupJob::run, 5, 60, TimeUnit.MINUTES);
        LOG.info("Job scheduler started. Cleanup job runs every 60 minutes (first run in 5 min).");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}
