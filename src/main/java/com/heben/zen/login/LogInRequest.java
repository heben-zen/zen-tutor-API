package com.heben.zen.login;

public class LogInRequest {
    private final String username;
    private final String password;
    private final String token;

    LogInRequest(String username, String password, String token){
        this.username = username;
        this.password = password;
        this.token = token;
    }

    LogInRequest(){
        this.username = null;
        this.password = null;
        this.token = null;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
    public String getToken() {
        return token;
    }
}
