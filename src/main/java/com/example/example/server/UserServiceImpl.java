package com.example.example.server;

import com.example.example.api.User;
import com.example.example.api.UserService;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class UserServiceImpl implements UserService {

    private final AtomicLong idGenerator = new AtomicLong(3);

    private final Map<Long,User> userMap = new ConcurrentHashMap<>();

    public UserServiceImpl(){
        userMap.put(1L,new User(1L,"Alice",22));
        userMap.put(2L,new User(2L,"Sam",25));
        userMap.put(3L,new User(3L,"Amy",26));


    }
    @Override
    public User getUserById(Long id) {
        User user = userMap.get(id);
        if(user != null){
            return user;
        }
        return new User(id,"Unkown",0);
    }

    @Override
    public User createUser(String name, int age) {
        Long id = idGenerator.incrementAndGet();
        User user = new User(id,name,age);
        userMap.put(id,user);
        return user;
    }

    @Override
    public String sayHello(String name) {
        return "Hello" + name + "from Rpc";
    }
}
