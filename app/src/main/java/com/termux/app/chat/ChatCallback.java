package com.termux.app.chat;

public interface ChatCallback {
    void onResponse(String response);
    void onError(String error);
}
