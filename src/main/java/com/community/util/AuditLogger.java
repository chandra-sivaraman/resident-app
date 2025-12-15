package com.community.util;

import org.apache.log4j.*;

public class AuditLogger {
    private static final String AUDIT_PATH = "logs/audit_%s.log";
    
    public static Logger getLogger(String userId) {
        Logger logger = Logger.getLogger("audit." + userId);
        
        try {
            // Create file appender for this user
            FileAppender appender = new FileAppender(
                new PatternLayout("%d{yyyy-MM-dd HH:mm:ss} - %m%n"),
                String.format(AUDIT_PATH, userId),
                true);
            
            logger.removeAllAppenders();
            logger.addAppender(appender);
            logger.setLevel(Level.INFO);
            
        } catch (Exception e) {
            System.err.println("Error creating audit logger: " + e.getMessage());
        }
        
        return logger;
    }
}

