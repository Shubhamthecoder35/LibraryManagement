import java.io.Serial;
import java.io.Serializable;

public class User implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static int user_count = 0;

    private int userId;
    private String password;
    private String role;  //(Admin/User)

    public User(String password, String role) {
        this.userId = ++user_count;
        this.password = password;
        this.role = role;
    }

    public static void syncCounter(int currentMaxId) {
        // keep auto-generated ids above any loaded ids
        user_count = Math.max(user_count, currentMaxId);
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", password='" + password + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
