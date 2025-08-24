package com.fracs.notification_service.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.corundumstudio.socketio.SocketIOServer;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SocketIOServerRunner implements CommandLineRunner {

    @Autowired
    private SocketIOServer socketIOServer;

    @Override
    public void run(String... args) throws Exception {
        socketIOServer.start();
        log.info("SocketIO server started successfully");
    }

    @PreDestroy
    public void onDestroy() {
        if (socketIOServer != null) {
            socketIOServer.stop();
            log.info("SocketIO server stopped successfully");
        }
    }
}