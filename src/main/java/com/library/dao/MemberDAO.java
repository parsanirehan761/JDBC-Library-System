package com.library.dao;

import com.library.model.Member;

import java.sql.SQLException;
import java.util.List;

public interface MemberDAO {
    List<Member> findAll(String search) throws SQLException;

    void save(Member member) throws SQLException;

    void delete(int id) throws SQLException;
}
