package com.blog.service.user;

import com.blog.model.User;

public interface UserService {
    User save(User user);
    User getByUserName(String username);
    void deleteAll();
}
