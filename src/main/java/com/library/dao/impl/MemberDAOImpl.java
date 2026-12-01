package com.library.dao.impl;

import com.library.dao.MemberDAO;
import com.library.database.DatabaseConnection;
import com.library.model.Member;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAOImpl implements MemberDAO {
    @Override
    public List<Member> findAll(String search) throws SQLException {
        String sql = "SELECT id, full_name, email, phone, address, registration_date, status FROM members "
                + "WHERE (? = '' OR full_name LIKE ? OR email LIKE ? OR phone LIKE ?) ORDER BY full_name";
        String term = search == null ? "" : search.trim();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, term);
            statement.setString(2, "%" + term + "%");
            statement.setString(3, "%" + term + "%");
            statement.setString(4, "%" + term + "%");
            try (ResultSet result = statement.executeQuery()) {
                List<Member> members = new ArrayList<>();
                while (result.next()) {
                    members.add(new Member(result.getInt("id"), result.getString("full_name"),
                            result.getString("email"), result.getString("phone"), result.getString("address"),
                            result.getDate("registration_date").toLocalDate(), result.getString("status")));
                }
                return members;
            }
        }
    }

    @Override
    public void save(Member member) throws SQLException {
        if (member.id() == 0) {
            String sql = "INSERT INTO members (full_name, email, phone, address, registration_date, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, member);
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE members SET full_name=?, email=?, phone=?, address=?, registration_date=?, status=? WHERE id=?";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                bind(statement, member);
                statement.setInt(7, member.id());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Member not found.");
                }
            }
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM members WHERE id = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Member not found.");
            }
        }
    }

    private static void bind(PreparedStatement statement, Member member) throws SQLException {
        statement.setString(1, member.fullName());
        statement.setString(2, member.email());
        statement.setString(3, member.phone());
        statement.setString(4, member.address());
        statement.setDate(5, Date.valueOf(member.registrationDate()));
        statement.setString(6, member.status());
    }
}
