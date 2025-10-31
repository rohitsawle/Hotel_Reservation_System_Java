import java.sql.*;
import java.util.Scanner;

public class HotelReservationSystem {
    // Database credentials
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/hotel_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Rohit@11";

    public static void main(String[] args) {
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found!");
            return;
        }

        try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             Scanner scanner = new Scanner(System.in)) {

            createTableIfNotExists(connection);

            while (true) {
                System.out.println("\n========= HOTEL MANAGEMENT SYSTEM =========");
                System.out.println("1. Reserve a Room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number by Guest Name");
                System.out.println("4. Update Reservation");
                System.out.println("5. Delete Reservation");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                int choice;
                try {
                    choice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    continue;
                }

                switch (choice) {
                    case 1 -> reserveRoom(connection, scanner);
                    case 2 -> viewReservations(connection);
                    case 3 -> getRoomNumber(connection, scanner);
                    case 4 -> updateReservation(connection, scanner);
                    case 5 -> deleteReservation(connection, scanner);
                    case 0 -> {
                         exit();
                        scanner.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    // Create table if not exists
    private static void createTableIfNotExists(Connection connection) throws SQLException {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS reservations (
                reservation_id INT AUTO_INCREMENT PRIMARY KEY,
                guest_name VARCHAR(100) NOT NULL,
                room_number INT NOT NULL,
                contact_number VARCHAR(20),
                reservation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
        }
    }

    // Reserve a room
    private static void reserveRoom(Connection connection, Scanner scanner) {
        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine();

        System.out.print("Enter room number: ");
        int roomNumber = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter contact number: ");
        String contactNumber = scanner.nextLine();

        String sql = "INSERT INTO reservations (guest_name, room_number, contact_number) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, guestName);
            pstmt.setInt(2, roomNumber);
            pstmt.setString(3, contactNumber);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Reservation successful!");
            } else {
                System.out.println("❌ Reservation failed.");
            }
        } catch (SQLException e) {
            System.out.println("Error while reserving room: " + e.getMessage());
        }
    }

    // View all reservations
    private static void viewReservations(Connection connection) {
        String sql = "SELECT * FROM reservations ORDER BY reservation_id";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n==================== CURRENT RESERVATIONS ====================");
            System.out.printf("%-15s %-20s %-15s %-20s %-25s%n",
                    "Reservation ID", "Guest Name", "Room Number", "Contact Number", "Reservation Date");
            System.out.println("--------------------------------------------------------------------------");

            boolean hasResults = false;
            while (rs.next()) {
                hasResults = true;
                System.out.printf("%-15d %-20s %-15d %-20s %-25s%n",
                        rs.getInt("reservation_id"),
                        rs.getString("guest_name"),
                        rs.getInt("room_number"),
                        rs.getString("contact_number"),
                        rs.getTimestamp("reservation_date").toString());
            }

            if (!hasResults) {
                System.out.println("No reservations found.");
            }
            System.out.println("================================================================\n");

        } catch (SQLException e) {
            System.out.println("Error fetching reservations: " + e.getMessage());
        }
    }

    // Get room number by guest name
    private static void getRoomNumber(Connection connection, Scanner scanner) {
        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine();

        String sql = "SELECT room_number FROM reservations WHERE guest_name = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, guestName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                System.out.println("Room number for " + guestName + " is: " + rs.getInt("room_number"));
            } else {
                System.out.println("No reservation found for guest: " + guestName);
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving room number: " + e.getMessage());
        }
    }

    // Update reservation details
    private static void updateReservation(Connection connection, Scanner scanner) {
        System.out.print("Enter Reservation ID to update: ");
        int reservationId = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter new guest name: ");
        String guestName = scanner.nextLine();

        System.out.print("Enter new room number: ");
        int roomNumber = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter new contact number: ");
        String contactNumber = scanner.nextLine();

        String sql = "UPDATE reservations SET guest_name = ?, room_number = ?, contact_number = ? WHERE reservation_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, guestName);
            pstmt.setInt(2, roomNumber);
            pstmt.setString(3, contactNumber);
            pstmt.setInt(4, reservationId);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Reservation updated successfully!");
            } else {
                System.out.println("❌ Reservation not found or update failed.");
            }
        } catch (SQLException e) {
            System.out.println("Error updating reservation: " + e.getMessage());
        }
    }

    // Delete reservation
    private static void deleteReservation(Connection connection, Scanner scanner) {
        System.out.print("Enter Reservation ID to delete: ");
        int reservationId = Integer.parseInt(scanner.nextLine());

        String sql = "DELETE FROM reservations WHERE reservation_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, reservationId);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Reservation deleted successfully!");
            } else {
                System.out.println("❌ No reservation found with that ID.");
            }
        } catch (SQLException e) {
            System.out.println("Error deleting reservation: " + e.getMessage());
        }
    }

    public static void exit() throws InterruptedException {
        System.out.println("Exiting System!");
        int i = 5;
        while (i != 0){
            System.out.println(".");
            Thread.sleep(450);
            i--;
        }
        System.out.println();
        System.out.println("Thank you for Using Hotel Reservation System!!!");
    }
}
