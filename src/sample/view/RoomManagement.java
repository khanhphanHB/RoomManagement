/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample.view;

import java.util.Scanner;
import sample.controllers.RoomController;

/**
 *
 * @author ASUS
 */
public class RoomManagement {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        RoomController controller = new RoomController();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("1. Import Room Data from File");
            System.out.println("11. List Available Files");
            System.out.println("2. Display Available Room List");
            System.out.println("3. Enter Guest Information");
            System.out.println("4. Update Guest Stay Information");
            System.out.println("5. Search Guest by National ID");
            System.out.println("6. Delete Guest Reservation Before Arrival");
            System.out.println("7. List Vacant Rooms");
            System.out.println("8. Search Room Booking by Date and Room ID");
            System.out.println("9. Revenue Report by Room Type");
            System.out.println("10. Save Guest Information");
            System.out.println("12. Display All Guest Bookings");
            System.out.println("13. Display customer was booking");
            System.out.println("14. Display customer by Birthdate");
            System.out.println("0. Quit");
            System.out.println("Input your choice: ");
            choice = Integer.parseInt(sc.nextLine());

            switch (choice) {
                case 1:
                    String fileName = "Active_Room_List.txt";
                    System.out.println("Importing room data from default file: " + fileName);
                    controller.importRoomData(fileName);
                    break;
                case 11:
                    controller.listAvailableFiles();
                    break;
                case 2:
                    controller.displayAvailableRooms();
                    break;
                case 3:
                    controller.addGuest();
                    break;
                case 4:
                    controller.updateGuestInfo(sc);
                    break;
                case 5:
                    controller.searchGuestByID(sc);
                    break;
                case 6:
                    controller.deleteGuestBeforeArrival(sc);
                    break;
                case 7:
                    controller.listVacantRooms();
                    break;
                case 8:
                    controller.searchRoomBookingByDateAndID(sc);
                    break;
                case 9:
                    controller.revenueByRoomType(sc);
                    break;
                case 10:
                    controller.saveGuestInfoToFile();
                    break;
                case 12:
                    controller.showCUS(sc);
                    break;
                case 13:
                    controller.displayAllGuestBookings();
                    break;
                case 14:
                    controller.FilterByBirthDate();
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 0);

    }

}
