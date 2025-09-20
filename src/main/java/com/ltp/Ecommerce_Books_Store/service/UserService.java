package com.ltp.Ecommerce_Books_Store.service;

import com.ltp.Ecommerce_Books_Store.entity.User;

public interface UserService {
    void saveUser(User user);

    User getUser(long id);

    User getUser(String username);

    boolean existsByUsername(String username);
}
