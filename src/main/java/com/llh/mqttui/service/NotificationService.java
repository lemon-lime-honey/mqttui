package com.llh.mqttui.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    public void showInfoNotification(String title, String message) {
        System.out.println("INFO: " + title + " - " + message);
    }

    public void showErrorNotification(String title, String message) {
        System.out.println("ERROR: " + title + " - " + message);
    }

    public void showSuccessNotification(String title, String message) {
        System.out.println("SUCCESS: " + title + " - " + message);
    }

    public void showWarningNotification(String title, String message) {
        System.out.println("WARNING: " + title + " - " + message);
    }
}