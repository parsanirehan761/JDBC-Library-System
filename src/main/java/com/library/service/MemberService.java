package com.library.service;

import com.library.dao.MemberDAO;
import com.library.model.Member;
import com.library.util.ValidationUtil;

import java.sql.SQLException;
import java.util.List;

public class MemberService {
    private final MemberDAO memberDAO;

    public MemberService(MemberDAO memberDAO) {
        this.memberDAO = memberDAO;
    }

    public List<Member> search(String search) throws SQLException {
        return memberDAO.findAll(search);
    }

    public void save(Member member) throws SQLException {
        ValidationUtil.requireText(member.fullName(), "Full name");
        ValidationUtil.validateEmail(member.email());
        ValidationUtil.validatePhone(member.phone());
        if (member.registrationDate() == null) {
            throw new IllegalArgumentException("Registration date is required.");
        }
        memberDAO.save(member);
    }

    public void delete(int id) throws SQLException {
        memberDAO.delete(id);
    }
}
