package com.example.eridama;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("name")
    private String name;
    
    @SerializedName("code")
    private String code;
    
    @SerializedName("_id")
    private String id;
    
    public User() {}
    
    public User(String name, String code, String id) {
        this.name = name;
        this.code = code;
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
}
