package com.adplatform.chat.listener;

import com.adplatform.chat.service.MessageService;
import com.adplatform.chat.service.UserService;
import com.adplatform.chat.service.impl.MessageServiceImpl;
import com.adplatform.chat.service.impl.UserServiceImpl;
import com.adplatform.chat.util.UserTimeoutChecker;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {
    private UserTimeoutChecker timeoutChecker;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // 初始化服务
        UserService userService = new UserServiceImpl();
        MessageService messageService = new MessageServiceImpl();

        sce.getServletContext().setAttribute("userService", userService);
        sce.getServletContext().setAttribute("messageService", messageService);

        // 启动超时检查线程
        timeoutChecker = new UserTimeoutChecker(sce.getServletContext());
        timeoutChecker.start();

        System.out.println("聊天室2.0应用启动成功！");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // 停止超时检查线程
        if (timeoutChecker != null) {
            timeoutChecker.stop();
        }

        System.out.println("聊天室2.0应用关闭！");
    }
}