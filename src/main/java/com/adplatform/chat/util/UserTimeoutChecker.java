package com.adplatform.chat.util;

import com.adplatform.chat.model.User;
import com.adplatform.chat.service.UserService;
import jakarta.servlet.ServletContext;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class UserTimeoutChecker {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final ServletContext servletContext;
    private static final long CHECK_INTERVAL = 10; // 检查间隔：10秒
    private static final long TIMEOUT = 30 * 1000; // 超时时间：30秒

    public UserTimeoutChecker(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::checkTimeout,
                CHECK_INTERVAL, CHECK_INTERVAL, TimeUnit.SECONDS);
        System.out.println("用户超时检查线程已启动，每" + CHECK_INTERVAL + "秒检查一次");
    }

    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
        System.out.println("用户超时检查线程已停止");
    }

    private void checkTimeout() {
        try {
            UserService userService = (UserService) servletContext.getAttribute("userService");
            if (userService == null) return;

            List<User> timeoutUsers = userService.checkAndRemoveTimeoutUsers(TIMEOUT);

            for (User user : timeoutUsers) {
                System.out.println("检测到用户超时: " + user.getUsername());
                // 手动使session失效（触发UserSessionListener）
                try {
                    // 注意：这里无法直接获取HttpSession，由UserService移除后，session超时后会自动触发listener
                } catch (Exception e) {
                    System.err.println("处理超时用户时出错: " + e.getMessage());
                }
            }

            if (!timeoutUsers.isEmpty()) {
                System.out.println("本次检查移除了" + timeoutUsers.size() + "个超时用户");
            }
        } catch (Exception e) {
            System.err.println("超时检查任务执行失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}