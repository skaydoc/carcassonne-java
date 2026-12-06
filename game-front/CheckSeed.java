import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class CheckSeed {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, seed FROM parties ORDER BY id DESC LIMIT 5");
            while(rs.next()) {
                System.out.printf("Partie #%d | Seed: %d%n", rs.getInt("id"), rs.getLong("seed"));
            }
            rs.close(); stmt.close(); conn.close();
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
