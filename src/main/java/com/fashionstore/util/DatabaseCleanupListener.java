
package com.fashionstore.util;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DatabaseCleanupListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent event) {

        AbandonedConnectionCleanupThread.checkedShutdown();

        System.out.println(
            "MySQL cleanup thread stopped successfully."
        );
    }
}
