import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.*;

public class Main {
    private static final String BOOKS_FILE = "books.ser";
    private static final String USERS_FILE = "users.ser";
    private static final String ISSUES_FILE = "issues.ser";

    private static <T> void saveList(List<T> list, String filePath) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(list);
            System.out.println("Saved to " + filePath);
        } catch (IOException e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (List<T>) ois.readObject();
        } catch (FileNotFoundException e) {
            return null; // no prior data yet
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Load failed for " + filePath + ": " + e.getMessage());
            return null;
        }
    }

    private static int findMaxBookId(List<Book> books) {
        int max = 0;
        for (Book b : books) {
            max = Math.max(max, b.getBookId());
        }
        return max;
    }

    private static int findMaxUserId(List<User> users) {
        int max = 0;
        for (User u : users) {
            max = Math.max(max, u.getUserId());
        }
        return max;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        List<Book> bookList = loadList(BOOKS_FILE);
        List<User> userList = loadList(USERS_FILE);
        List<IssueBook> issueBookList = loadList(ISSUES_FILE);

        if (bookList == null) {
            bookList = new ArrayList<>();
        }
        if (userList == null) {
            userList = new ArrayList<>();
        }
        if (issueBookList == null) {
            issueBookList = new ArrayList<>();
        }

        // sync counters so auto-generated ids stay unique after loading
        Book.syncCounter(findMaxBookId(bookList));
        User.syncCounter(findMaxUserId(userList));

        // seed defaults if nothing is loaded
        if (bookList.isEmpty()) {
            bookList.add(new Book("The Great Gatsby", "F. Scott Fitzgerald", 10.99, 5));
            bookList.add(new Book("To Kill a Mockingbird", "Harper Lee", 12.99, 3));
            bookList.add(new Book("1984", "George Orwell", 15.99, 7));
        }
        if (userList.isEmpty()) {
            userList.add(new User("admin123", "Admin"));
            userList.add(new User("user123", "User"));
        }

        // Emulate login session
        System.out.println("===== ADMIN LOGIN =====");
        System.out.print("Enter User Id: ");
        int loginId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Password: ");
        String loginPassword = sc.nextLine();

        User loggedInAdmin = null;

        for (User u : userList) {
            if (u.getUserId() == loginId &&
                    u.getPassword().equals(loginPassword) &&
                    u.getRole().equalsIgnoreCase("Admin")) {
                loggedInAdmin = u;
                break;
            }
        }

        if (loggedInAdmin == null) {
            System.out.println("❌ Access Denied! Only Admin can proceed.");
            return;
        }

        System.out.println("✅ Admin login successful!");

        int choice;
        // display menu and get user's choice
        do {
            System.out.println("Menu:");
            System.out.println("1. Add a Book");
            System.out.println("2. View Book Details");
            System.out.println("3. View All Book Details");
            System.out.println("4. Delete a Book");
            System.out.println("5. Update a Book");
            System.out.println("6. Search a Book");
            System.out.println("7. Add a User");
            System.out.println("8. View All Users");
            System.out.println("9. Issue a Book");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            //Execute the selected operation
            switch (choice) {
                case 1:
                    System.out.println("How do you wish to create the Book Id: ");
                    System.out.println("1. Auto Generate Id and Add no other Details");
                    System.out.println("2. Auto Generate Id and Add other Details");
                    System.out.println("3. Provide Book Id");
                    System.out.print("Enter your choice: ");
                    int book_id_choice = sc.nextInt();
                    sc.nextLine();

                    if (book_id_choice == 1) {
                        // create a default book
                        Book b = new Book();
                        bookList.add(b);
                    } else if (book_id_choice == 2) {

                        System.out.println("Enter Book Name: ");
                        String bookName = sc.nextLine();

                        System.out.println("Enter Writer Name: ");
                        String writerName = sc.nextLine();

                        System.out.println("Enter Book Price: ");
                        double price = sc.nextDouble();

                        System.out.println("Enter Book Quantity: ");
                        int quantity = sc.nextInt();

                        sc.nextLine(); // to consume the leftover newline

                        Book b = new Book(bookName, writerName, price, quantity);
                        bookList.add(b);
                    } else if (book_id_choice == 3) {
                        System.out.println("Enter Book Id: ");
                        int bookId = sc.nextInt();
                        sc.nextLine();

                        System.out.println("Enter Book Name: ");
                        String bookName = sc.nextLine();

                        System.out.println("Enter Writer Name: ");
                        String writerName = sc.nextLine();

                        System.out.println("Enter Book Price: ");
                        double price = sc.nextDouble();

                        System.out.println("Enter Book Quantity: ");
                        int quantity = sc.nextInt();

                        sc.nextLine(); // to consume the leftover newline

                        Book b = new Book(bookId, bookName, writerName, price, quantity);
                        bookList.add(b);
                    }
                    break;
                case 2:
                    System.out.println("Enter Book Array Position Index: ");
                    int idx_book = sc.nextInt();
                    System.out.println(bookList.get(idx_book).toString());
                    break;
                case 3:
                    for (Book b : bookList) {
                        System.out.println(b.toString());
                        System.out.println("----------------------------");
                    }
                    break;
                case 4:
                    System.out.println("Enter Book Id to Delete: ");
                    int id_to_del = sc.nextInt();

                    if (bookList.removeIf(b -> id_to_del == b.getBookId()))
                        System.out.println("Book deleted");
                    else System.out.println("Invalid Book Id");
                    break;
                case 5:
                    // Inside case 5:
                    System.out.println("Enter Book Id to Update: ");
                    int id_to_upd = sc.nextInt();
                    sc.nextLine();

                    Book bookToUpdate = null;
                    for (Book b : bookList) {
                        if (b.getBookId() == id_to_upd) {
                            bookToUpdate = b;
                            break;
                        }
                    }

                    if (bookToUpdate != null) {
                        System.out.println("Current details: " + bookToUpdate);
                        System.out.println("What do you want to update?");
                        System.out.println("1. Name\n2. Writer\n3. Price\n4. Quantity");
                        int updateChoice = sc.nextInt();
                        sc.nextLine();

                        switch (updateChoice) {
                            case 1:
                                System.out.print("Enter new name: ");
                                bookToUpdate.setBookName(sc.nextLine());
                                break;
                            case 2:
                                System.out.print("Enter new writer: ");
                                bookToUpdate.setWriterName(sc.nextLine());
                                break;
                            case 3:
                                System.out.print("Enter new price: ");
                                bookToUpdate.setPrice(sc.nextDouble());
                                sc.nextLine();
                                break;
                            case 4:
                                System.out.print("Enter new quantity: ");
                                bookToUpdate.setQuantity(sc.nextInt());
                                sc.nextLine();
                                break;
                            default:
                                System.out.println("Invalid update choice.");
                        }
                        System.out.println("Book updated.");
                    } else {
                        System.out.println("Book Id not found.");
                    }
                    break;
                case 6:
                    System.out.println("Enter Query to Search: ");
                    String query = sc.nextLine().toLowerCase();

                    List<Book> searchResults = new ArrayList<>();
                    for (Book b : bookList) {
                        if (b.getBookName().toLowerCase().contains(query) ||
                            b.getWriterName().toLowerCase().contains(query)) {
                            searchResults.add(b);
                        }
                    }

                    if (searchResults.isEmpty()) {
                        System.out.println("No books found matching the query.");
                    } else {
                        System.out.println("Search Results:");
                        for (Book b : searchResults) {
                            System.out.println(b);
                            System.out.println("----------------------------");
                        }
                    }
                    break;
                case 7:
                    System.out.println("Enter User Password: ");
                    String userPassword = sc.nextLine();
                    System.out.println("Enter User Role (Admin/User): ");
                    String userRole = sc.nextLine();

                    User newUser = new User(userPassword, userRole);
                    userList.add(newUser);

                    System.out.println("User added successfully.");
                    break;
                case 8:
                    for (User u : userList) {
                        System.out.println(u.toString());
                        System.out.println("----------------------------");
                    }
                    break;
                case 9:
                    System.out.println("Enter Book Id to Issue: ");
                    int bookIdToIssue = sc.nextInt();
                    System.out.println("Enter User Id to Issue To: ");
                    int userIdToIssue = sc.nextInt();

                    // Check if book exists
                    Book bookToIssue = null;
                    for (Book b : bookList) {
                        if (b.getBookId() == bookIdToIssue) {
                            bookToIssue = b;
                            break;
                        }
                    }

                    if (bookToIssue == null) {
                        System.out.println("Book Id not found.");
                        break;
                    }

                    // Check if user exists
                    User userToIssue = null;
                    for (User u : userList) {
                        if (u.getUserId() == userIdToIssue) {
                            userToIssue = u;
                            break;
                        }
                    }

                    if (userToIssue == null) {
                        System.out.println("User Id not found.");
                        break;
                    }

                    // Check if there is enough quantity
                    if (bookToIssue.getQuantity() <= 0) {
                        System.out.println("Book is out of stock.");
                        break;
                    }

                    // Book is already issued to the user
                    boolean alreadyIssued = false;
                    for (IssueBook ib : issueBookList) {
                        if (ib.getBookId() == bookIdToIssue && ib.getUserId() == userIdToIssue) {
                            alreadyIssued = true;
                            break;
                        }
                    }
                    if (alreadyIssued) {
                        System.out.println("This book is already issued to the user.");
                        break;
                    }

                    IssueBook issueBook = new IssueBook(userIdToIssue, bookIdToIssue);
                    issueBookList.add(issueBook);
                    bookToIssue.setQuantity(bookToIssue.getQuantity() - 1); // Decrease quantity
                    System.out.println("Book issued successfully.");
                    break;
                default:
                    // invalid choice
                    System.out.println("Invalid choice, please try again.");
                    break;
            }
        } while (choice != 10);

        // Persist data before exit
        saveList(bookList, BOOKS_FILE);
        saveList(userList, USERS_FILE);
        saveList(issueBookList, ISSUES_FILE);
    }
}