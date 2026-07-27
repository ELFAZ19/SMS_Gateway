package com.elfaz19.smsgateway.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.elfaz19.smsgateway.database.AppDatabase;
import com.elfaz19.smsgateway.database.dao.LogDao;
import com.elfaz19.smsgateway.database.entities.LogEntity;
import com.elfaz19.smsgateway.utils.AppExecutors;
import com.elfaz19.smsgateway.utils.DateTimeUtils;

import java.util.List;

public class LogRepository {

    private final LogDao logDao;
    private final AppExecutors executors;

    public LogRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.logDao = db.logDao();
        this.executors = AppExecutors.getInstance();
    }

    public LiveData<List<LogEntity>> getAllLive() {
        return logDao.getAllLive();
    }

    public void clearLogs(Runnable onComplete) {
        executors.diskIO().execute(() -> {
            logDao.deleteAll();
            if (onComplete != null) {
                executors.mainThread().execute(onComplete);
            }
        });
    }

    public void exportLogsAsString(LogExportCallback callback) {
        executors.diskIO().execute(() -> {
            List<LogEntity> logs = logDao.getAllSync();
            StringBuilder sb = new StringBuilder();
            sb.append("=== SMS GATEWAY LOG EXPORT ===\n");
            sb.append("Exported At: ").append(DateTimeUtils.getCurrentIsoTimestamp()).append("\n");
            sb.append("Total Records: ").append(logs != null ? logs.size() : 0).append("\n\n");

            if (logs != null) {
                for (LogEntity log : logs) {
                    sb.append("[").append(DateTimeUtils.formatDisplay(log.getTimestamp())).append("] ")
                            .append(log.getDirection()).append(" | ")
                            .append(log.getSender()).append(" | Status: ")
                            .append(log.getStatus()).append(" | ServerStatus: ")
                            .append(log.getServerStatus()).append("\n")
                            .append("  Message: ").append(log.getMessage()).append("\n")
                            .append("  Details: ").append(log.getDetails()).append("\n")
                            .append("----------------------------------------\n");
                }
            }

            String content = sb.toString();
            if (callback != null) {
                executors.mainThread().execute(() -> callback.onExportComplete(content));
            }
        });
    }

    public interface LogExportCallback {
        void onExportComplete(String exportContent);
    }
}
