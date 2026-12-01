package com.smartcommunitygarden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MemberDAO {

    // CREATE
    public boolean addMember(Member member) throws SQLException {

        String sql = """
                INSERT INTO members
                (member_id, full_name, phone_number, active)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, member.getMemberId());
            ps.setString(2, member.getFullName());
            ps.setString(3, member.getPhoneNumber());
            ps.setBoolean(4, member.isActive());

            return ps.executeUpdate() == 1;
        }
    }

    // READ - find a member by ID
    public Member getMemberById(String memberId)
            throws SQLException {

        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapMember(rs);
                }
            }
        }

        return null;
    }

    // READ - list all members
    public ArrayList<Member> getAllMembers() throws SQLException {

        ArrayList<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM members ORDER BY member_id";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                members.add(mapMember(rs));
            }
        }

        return members;
    }

    // UPDATE
    public boolean updateMember(Member member) throws SQLException {

        String sql = """
                UPDATE members
                SET full_name = ?, phone_number = ?, active = ?
                WHERE member_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, member.getFullName());
            ps.setString(2, member.getPhoneNumber());
            ps.setBoolean(3, member.isActive());
            ps.setString(4, member.getMemberId());

            return ps.executeUpdate() == 1;
        }
    }

    // DELETE
    public boolean deleteMember(String memberId) throws SQLException {

        String sql = "DELETE FROM members WHERE member_id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, memberId);

            return ps.executeUpdate() == 1;
        }
    }

    // Convert database row into a Java Member object
    private Member mapMember(ResultSet rs) throws SQLException {

        Member member = new Member(
                rs.getString("member_id"),
                rs.getString("full_name"),
                rs.getString("phone_number")
        );

        member.setActive(rs.getBoolean("active"));

        return member;
    }
}
