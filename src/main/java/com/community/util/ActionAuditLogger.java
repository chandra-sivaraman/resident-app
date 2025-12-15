package com.community.util;

import org.apache.log4j.Logger;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ActionAuditLogger {
    private final Logger logger;
    private final String userId;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");

    public ActionAuditLogger(String userId) {
        this.userId = userId;
        this.logger = AuditLogger.getLogger(userId);
    }

    public void logAction(String component, String action, String details) {
        String timestamp = DATE_FORMAT.format(new Date());
        String logMessage = String.format("%s|%s|%s|%s|%s",
            timestamp,
            userId,
            component,
            action,
            details
        );
        logger.info(logMessage);
    }

    public void logButtonClick(String buttonName, String screenName) {
        logAction(screenName, "BUTTON_CLICK", buttonName);
    }

    public void logLogin() {
        logAction("LOGIN", "USER_LOGIN", "User logged in successfully");
    }

    public void logLogout() {
        logAction("LOGIN", "USER_LOGOUT", "User logged out");
    }

    public void logFormSubmit(String formName, String details) {
        logAction(formName, "FORM_SUBMIT", details);
    }

    public void logError(String component, String errorDetails) {
        logAction(component, "ERROR", errorDetails);
    }
}

