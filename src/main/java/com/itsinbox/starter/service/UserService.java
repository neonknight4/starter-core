package com.itsinbox.starter.service;

import com.itsinbox.starter.dao.UserDao;
import com.itsinbox.starter.model.User;
import java.sql.SQLException;
import java.util.List;

public class UserService {
    private final UserDao userDao = new UserDao();

    public List<User> findAllUsers() throws SQLException {
        return userDao.findAll();
    }
}
