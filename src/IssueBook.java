import java.io.Serial;
import java.io.Serializable;

public class IssueBook implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private int userId;
    private int bookId;

    public IssueBook(int userId, int bookId) {
        this.userId = userId;
        this.bookId = bookId;
    }

    public int getUserId() {
        return userId;
    }

    public int getBookId() {
        return bookId;
    }
}
