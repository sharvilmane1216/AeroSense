package com.aerosense.model;

import java.util.HashMap;
import java.util.Map;

public class SignUpModel {

    String name;
    String email;
    String password;
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    

    public SignUpModel(String name, String email, String password) {

        this.name = name;
        this.email = email;
        this.password = password;
    }
    
    public Map<String,String> getMap() {
        Map<String,String> data = new HashMap<>();

        data.put("name", name);
        data.put("email", email);
        data.put("password", password);

        return data;
    }
    
}
