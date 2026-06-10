package com.hospital.frontend.proxy;

import com.google.gson.JsonObject;

public interface NotificationListener {
    void onNotification(JsonObject notification);
}
