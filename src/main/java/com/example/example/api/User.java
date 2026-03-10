package com.example.example.api;

import com.example.core.registry.ServiceRegistry;

import java.io.Serializable;

public class User implements Serializable {

     private Long id;
     private String name;
     private int age;

     public User(){

     }

     public User( Long id, String name, int age){
         this.id = id;
         this.age = age;
         this.name = name;
     }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
