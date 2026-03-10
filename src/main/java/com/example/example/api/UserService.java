package com.example.example.api;

public interface UserService {

    User getUserById(Long id);

    User createUser(String name,int age);

    String sayHello(String name);


}
