import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final String url = "jdbc:mysql://127.0.0.1:3306/hotel_db";
    private static final String user = "root";
    private static final String password = "Kesava@45";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println(e.getMessage());
        }

        try {
            Connection connection = DriverManager.getConnection(url, user, password);
            while (true) {
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM");
                Scanner scanner = new Scanner(System.in);
                System.out.println("1. Reserve a room");
                System.out.println("2. View a reservation");
                System.out.println("3. Get room number");
                System.out.println("4. update reservation");
                System.out.println("5. Delete reservation");
                System.out.println("0. Exit");
                System.out.println("Choose an option");
                int ch = scanner.nextInt();
                switch (ch) {
                    case 1:
                        reserveRoom(connection, scanner);
                        break;
                    case 2:
                        viewReservation(connection);
                        break;
                    case 3:
                        getRoom(connection, scanner);
                        break;
                    case 4:
                        updateReservation(connection, scanner);
                        break;
                    case 5:
                        deleteResrvation(connection, scanner);
                        break;
                    case 0:
                         exit();
                        scanner.close();
                        return;
                    default:
                        System.out.println("Enter a valid number");
                }
            }
        }
        catch (SQLException e){
                System.out.println(e.getMessage());
                System.out.println("error");
        }catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
}

    private static void reserveRoom(Connection connection, Scanner scanner) {
        try{
            System.out.println("Enter name : ");
            String guestName = scanner.next();
            scanner.nextLine();
            System.out.println("Enter room no : ");
            int roomNumber = scanner.nextInt();
            System.out.println("Enter contact no : ");
            String contactNumber = scanner.next();

            String sql = "insert into reservations (guest_name, room_number, contact_number)" +
                    "values('" + guestName + "'," + roomNumber + ",'" + contactNumber + "')";
            try(Statement statement = connection.createStatement()){
                int effectedRows = statement.executeUpdate(sql);
                if(effectedRows>0){
                    System.out.println("Room reserved scucessfully");
                }else{
                    System.out.println("reservation failed");
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void viewReservation(Connection connection) throws SQLException{
        try {
            String sql ="select reservation_id, guest_name, room_number, contact_number, reservation_date from reservations";

            try(Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)){
                while (resultSet.next()){
                    int reservationID = resultSet.getInt("reservation_id");
                    String guestName = resultSet.getString("guest_name");
                    int roomNumber = resultSet.getInt("room_number");
                    String contactNumber = resultSet.getString("contact_number");
                    String reservationDate = resultSet.getString("reservation_date");

                    System.out.printf("%d | %s | %d | %s | %s%n",
                            reservationID, guestName, roomNumber, contactNumber, reservationDate);
                }
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void getRoom(Connection connection, Scanner scanner) {
        try {
            System.out.println("Enter reservation id :");
            int reservationId = scanner.nextInt();
            System.out.println("Enter guest name: ");
            scanner.nextLine();
            String guestName = scanner.nextLine();


            String sql = "SELECT room_number FROM reservations " +
                    "WHERE reservation_id = " + reservationId +
                    " AND guest_name = '" + guestName + "'";
            try(Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)){

                if(resultSet.next()){
                    int roomNumber = resultSet.getInt("room_number");
                    System.out.println("Room number for Reservation ID "+reservationId+
                            " and Guest "+guestName+" is: "+roomNumber);
                }else {
                    System.out.println("Reservation is not found for the given guest "+ guestName);
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    private static void updateReservation(Connection connection,Scanner scanner) {
        try {
            System.out.print("Enter reservation ID to update: ");
            int reservationId = scanner.nextInt();
            scanner.nextLine(); // Consume the newline character
            if (!reservationExists(connection, reservationId)) {
                System.out.println("Reservation not found for the given ID.");
                return;
            }
            System.out.print("Enter new guest name: ");
            String newGuestName = scanner.nextLine();
            System.out.print("Enter new room number: ");
            int newRoomNumber = scanner.nextInt();
            System.out.print("Enter new contact number: ");
            String newContactNumber = scanner.next();
            String sql = "UPDATE reservations SET guest_name= '" + newGuestName + "'," +
                    "room_number = " + newRoomNumber + ", " +
                    "contact_number='" + newContactNumber + "' " +
                    "WHERE reservation_id=" + reservationId;
            try (Statement statement = connection.createStatement()) {
                int affectedRows = statement.executeUpdate(sql);
                if (affectedRows > 0) {
                    System.out.println("Reservation updated scucesfully");
                } else {
                    System.out.println("Reservation update failed");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void deleteResrvation(Connection connection,Scanner scanner){
        try {
            System.out.print("Enter reservation ID to delete: ");
            int reservationId = scanner.nextInt();
            if (!reservationExists(connection, reservationId)) {
                System.out.println("Reservation not found for the given ID.");
                return;
            }
            String sql = "DELETE FROM reservations WHERE reservation_id="+reservationId;
            try (Statement statement = connection.createStatement()) {
                int affectedRows = statement.executeUpdate(sql);
                if (affectedRows > 0) {
                    System.out.println("Reservation deleted successfully!");
                } else {
                    System.out.println("Reservation deletion failed.");
                }
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());;
        }
    }

    private static boolean reservationExists(Connection connection, int reservationId) {
        try {
            String sql = "select reservation_id from reservations where reservation_id = "+reservationId;

            try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(sql)) {
                return resultSet.next();
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
            return false;
        }
    }

    private static void exit() throws InterruptedException {
        System.out.print("Exiting System");
        int n=5;
        while(n!=0){
            System.out.print(".");
            Thread.sleep(500);
            n--;
        }
        System.out.println();
        System.out.println("Thanks for using hotel resveration system");
    }
}
