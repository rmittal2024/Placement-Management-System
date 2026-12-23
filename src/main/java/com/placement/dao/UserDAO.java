package com.placement.dao;

import com.placement.model.User;
import java.sql.SQLException;
import java.util.List;

public interface UserDAO {
    void save(User user) throws SQLException;
    User findByEmail(String email) throws SQLException;
    List<User> findAll() throws SQLException;
    void setApproved(int userId, boolean approved) throws SQLException;
}
