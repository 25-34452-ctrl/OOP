package Main;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** All database work for checking a guest in. Assumes you have DBConnection.getConnection(). */
public class PassDAO {

    public enum Result { OK, INVALID, NOT_CLAIMED, NAME_MISMATCH, ALREADY_USED, ERROR }

    /** What the check found, so the screen can show the right message. */
    public static class Check {
        public Result result;
        public String label;   // for example BE-2026-0125-A001 (safe to show)
        public String type;    // ATTENDEE or VIP
        public String name;    // the name registered for this pass
        Check(Result result) { this.result = result; }
    }

    /** Step 1: is this pass real, unused, and does the typed name match the registered name? */
    public Check verify(String typedName, String typedCode) {
        String sql = "SELECT pass_label, pass_type, attendee_name, pass_status "
                   + "FROM passes WHERE pass_no = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, PassCode.normalize(typedCode));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new Check(Result.INVALID);
                }
                Check c = new Check(Result.OK);
                c.label = rs.getString("pass_label");
                c.type = rs.getString("pass_type");
                c.name = rs.getString("attendee_name");
                String status = rs.getString("pass_status");

                if (status.equals("USED")) {
                    c.result = Result.ALREADY_USED;
                } else if (c.name == null) {
                    c.result = Result.NOT_CLAIMED;
                } else if (!clean(c.name).equals(clean(typedName))) {
                    c.result = Result.NAME_MISMATCH;
                }
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Check(Result.ERROR);
        }
    }

    /**
     * Step 2: after staff confirm the ID, mark the pass USED and write the log.
     * Both happen together or not at all. The WHERE part makes sure a pass can only be used once.
     */
    public boolean admit(String typedCode, String admittedBy) {
        String code = PassCode.normalize(typedCode);
        String use = "UPDATE passes SET pass_status = 'USED' "
                   + "WHERE pass_no = ? AND pass_status = 'ASSIGNED'";
        String log = "INSERT INTO attendance_logs(pass_no, attendee_name, admitted_by, "
                   + "check_in_date, check_in_time) "
                   + "SELECT pass_no, attendee_name, ?, CURDATE(), CURTIME() FROM passes WHERE pass_no = ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement p1 = con.prepareStatement(use);
                 PreparedStatement p2 = con.prepareStatement(log)) {
                p1.setString(1, code);
                if (p1.executeUpdate() == 0) {
                    con.rollback();
                    return false; // already used, or not claimed
                }
                p2.setString(1, admittedBy);
                p2.setString(2, code);
                p2.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** "  Maria   SANTOS " and "maria santos" count as the same name. */
    private static String clean(String name) {
        return name == null ? "" : name.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
