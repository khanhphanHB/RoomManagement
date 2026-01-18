/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample.controllers;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import sample.dto.Guest;
import sample.dto.Room;
import sample.utils.FileUtils;

/**
 *
 * @author ASUS
 */
public class RoomController {
    public void showCUS(Scanner sc) {
        loadGuest();
        System.out.print("Enter phone number to search: ");
        String phone = sc.nextLine().trim();
        List<Guest> foundGuests = new ArrayList<>();
        for (Guest g : guests) {
            if (g.getPhone().equals(phone)) {
                foundGuests.add(g);
            }
        }
        if (foundGuests.isEmpty()) {
            System.out.println("No guest found with phone number: " + phone);
            return;
        }
        Guest guest = foundGuests.get(0);
        System.out.println("--- Guest Info ---");
        System.out.println("NationalID: " + guest.getNationalID());
        System.out.println("Name: " + guest.getFullName());
        System.out.println("Birthdate: " + guest.getBirthDate());
        System.out.println("Gender: " + guest.getGender());
        System.out.println("Phone: " + guest.getPhone());

        System.out.println("--- Booked Rooms ---");
        System.out.printf("%-6s | %-18s | %-10s | %-7s | %-8s | %-12s | %-12s\n",
            "RoomID", "RoomName", "Type", "Rate", "Capacity", "StartDate", "RentalDays");
        System.out.println("-------+--------------------+------------+---------+----------+------------+------------");
        for (Guest g : foundGuests) {
            String roomName = "";
            String type = "";
            double rate = 0.0;
            int capacity = 0;
            for (Room r : roomList) {
                if (r.getRoomID().equalsIgnoreCase(g.getRoomID())) {
                    roomName = r.getRoomName();
                    type = r.getType();
                    rate = r.getDailyRate();
                    capacity = r.getCapacity();
                    break;
                }
            }
            System.out.printf("%-6s | %-18s | %-10s | %-7.1f | %-8d | %-12s | %-12d\n",
                g.getRoomID(), roomName, type, rate, capacity, g.getStartDate(), g.getRentalDays()
            );
        }
    }
    public void searchRoomBookingByDateAndID(Scanner sc) {
        loadGuest();
        if (roomList == null || roomList.isEmpty()) {
            System.out.println("No room data loaded!");
            return;
        }
        System.out.print("Enter month and year (MM-yyyy): ");
        String monthYearStr = sc.nextLine().trim();
        int month, year;
        try {
            String[] parts = monthYearStr.split("-");
            if (parts.length != 2) throw new Exception();
            month = Integer.parseInt(parts[0]);
            year = Integer.parseInt(parts[1]);
        } catch (Exception e) {
            System.out.println("Invalid format! Please enter as MM-yyyy.");
            return;
        }
        System.out.print("Enter Room ID: ");
        String roomID = sc.nextLine().trim();
        boolean found = false;
        for (Guest g : guests) {
            if (g.getRoomID().equalsIgnoreCase(roomID)) {
                LocalDate start = g.getStartDate();
                LocalDate end = start.plusDays(g.getRentalDays() - 1);
                // Nếu phòng có booking trong tháng/năm đó
                if ((start.getMonthValue() == month && start.getYear() == year) ||
                    (end.getMonthValue() == month && end.getYear() == year) ||
                    (start.getYear() == year && end.getYear() == year && start.getMonthValue() < month && end.getMonthValue() > month)) {
                    for (Room r : roomList) {
                        if (r.getRoomID().equalsIgnoreCase(roomID)) {
                            System.out.println("Room Info:");
                            System.out.printf("%-6s | %-18s | %-10s | %-7s | %-8s | %-40s\n",
                                "RoomID", "RoomName", "Type", "Rate", "Capacity", "Furniture");
                            System.out.println("-------+--------------------+------------+---------+----------+---------------------------------------------------------------------");
                            System.out.printf("%-6s | %-18s | %-10s | %-7.1f | %-8d | %-40s\n",
                                r.getRoomID(), r.getRoomName(), r.getType(), r.getDailyRate(), r.getCapacity(), r.getFurniture());
                            found = true;
                            break;
                        }
                    }
                }
            }
        }
        if (!found) {
            System.out.println("No booking found for room " + roomID + " in month " + month + "/" + year);
        }
    }
    

    private List<Room> roomList;
    private List<Guest> guests = new ArrayList<>();
    private static final String GUEST_FILE = "guest.dat";
    public void importRoomData(String fileName) {
        roomList = FileUtils.loadRoomsFromFile(fileName);
    }

    public void displayAvailableRooms() {
        loadGuest();
        if (roomList == null || roomList.isEmpty()) {
            System.out.println("Room list is currently empty, not loaded yet.");
            return;
        }

        System.out.println("\nActive Room List");
        System.out.printf("%-6s | %-18s | %-10s | %-7s | %-8s | %-40s\n",
                "RoomID", "RoomName", "Type", "Rate", "Capacity", "Furniture");
        System.out.println("-------+--------------------+------------+---------+----------+---------------------------------------------------------------------");
        for (Room room : roomList) {
            System.out.println(room);
        }
    }

    public void addGuest() {
        loadGuest();
        System.out.println("=== ENTER GUEST INFORMATION ===");

        String id = "";
        while(true){
            id= Inputter.inputString("Enter your nation ID: ");
            if(!Acceptable.isValid(id, Acceptable.NATIONAL_ID_VALID)){
                System.out.println("invalid format nation ID, ty again!");
                continue;
            }
            break;
        }

        String name = "";
        while (true) {
            name = Inputter.inputString("Enter Full Name: ").trim();
            if (!Acceptable.isValid(name, Acceptable.FULL_NAME_VALID)) {
                System.out.println("Invalid name! Only letters, max 25 chars.");
                continue;
            }
            break;
        }

        LocalDate dob = null;
        while (true) {
            String dobStr = Inputter.inputString("Enter Birthdate (yyyy-MM-dd): ").trim();
            try {
                dob = LocalDate.parse(dobStr);
                if (dob.isAfter(LocalDate.now())) {
                    System.out.println("Birthdate must be in the past or today!");
                    continue;
                }
                break;
            } catch (Exception e) {
                System.out.println("Invalid date format! Use yyyy-MM-dd.");
            }
        }

        String gender = "";
        while (true) {
            gender = Inputter.inputString("Enter Gender (Male/Female): ").trim();
            if (!Acceptable.isValid(gender, Acceptable.GENDER_VALID)) {
                System.out.println("Invalid gender! Must be 'Male' or 'Female'.");
                continue;
            }
            break;
        }

        String phone = "";
        while (true) {
            phone = Inputter.inputString("Enter Phone number (10 digits): ").trim();
            if (!Acceptable.isValid(phone, Acceptable.PHONE_VALID)) {
                System.out.println("Invalid phone! Must be 10 digits, start with 0.");
                continue;
            }
            break;
        }

        LocalDate start = null;
        while (true) {
            String startStr = Inputter.inputString("Enter Start Date (yyyy-MM-dd): ").trim();
            try {
                start = LocalDate.parse(startStr);
                break;
            } catch (Exception e) {
                System.out.println("Invalid date format! Use yyyy-MM-dd.");
            }
        }

        int days = 0;
        while (true) {
            String daysStr = Inputter.inputString("Enter Number of Rental Days: ").trim();
            if (!Acceptable.isValid(daysStr, Acceptable.POSITIVE_INT_VALID)) {
                System.out.println("Invalid number! Must be positive integer.");
                continue;
            }
            days = Integer.parseInt(daysStr);
            break;
        }

        List<String> bookedRoomIDs = new ArrayList<>();
        LocalDate newStart = start;
        LocalDate newEnd = start.plusDays(days - 1);
        for (Room r : roomList) {
            for (Guest g : guests) {
                if (g.getRoomID().equalsIgnoreCase(r.getRoomID())) {
                    LocalDate oldStart = g.getStartDate();
                    LocalDate oldEnd = oldStart.plusDays(g.getRentalDays() - 1);
                    if (!(newEnd.isBefore(oldStart) || newStart.isAfter(oldEnd))) {
                        bookedRoomIDs.add(r.getRoomID());
                        break;
                    }
                }
            }
        }
        if (roomList == null || roomList.isEmpty()) {
            System.out.println("No room data loaded!");
            return;
        }
        System.out.println("Available rooms for " + start + " (" + days + " days):");
        for (Room r : roomList) {
            boolean booked = bookedRoomIDs.contains(r.getRoomID());
            String status = booked ? "(has been booked)" : "(vacant)";
            System.out.println(r.getRoomID() + " - " + r.getRoomName() + " " + status);
        }
        String roomID = "";
        while (true) {
            roomID = Inputter.inputString("Enter Room ID: ").trim();
            boolean found = false;
            boolean isBooked = false;
            for (Room r : roomList) {
                if (r.getRoomID().equalsIgnoreCase(roomID)) {
                    found = true;
                    isBooked = bookedRoomIDs.contains(r.getRoomID());
                    break;
                }
            }
            if (!found) {
                System.out.println("Room ID not found!");
                continue;
            }
            if (isBooked) {
                System.out.println("This room has been booked, pls choose another room.");
                continue;
            }
            break;
        }

        String co = "";
        String ans = Inputter.inputString("Do you want to enter Co-tenant name? (y/n): ").trim();
        if (ans.equalsIgnoreCase("y")) {
            co = Inputter.inputString("Enter Co-tenant name: ").trim();
        }

        Guest g = new Guest(id, name, dob, gender, phone, roomID, days, start, co);

        String saveAns = Inputter.inputString("Do you want to save this guest information? (y/n): ").trim();
        if (saveAns.equalsIgnoreCase("y")) {
            guests.add(g);
            saveGuestInfoToFile();
            System.out.println("\nGuest registered successfully for room " + roomID);
            System.out.println("Rental from " + start + " for " + days + " days");
        } else {
            System.out.println("Guest information was not saved.");
        }
    }

    public void updateGuestInfo(Scanner sc) {
        loadGuest();
        System.out.println("=== UPDATE GUEST INFORMATION ===");

        System.out.print("Enter National ID to update: ");
        String id = sc.nextLine();

        Guest guestToUpdate = null;

        for (Guest g : guests) {
            if (g.getNationalID().equals(id)) {
                guestToUpdate = g;
                break;
            }
        }

        if (guestToUpdate == null) {
            System.out.println("No guest found with the requested ID !");
            return;
        }

        System.out.println("\nCurrent Guest Info:");
        System.out.println("Name: " + guestToUpdate.getFullName());
        System.out.println("Phone: " + guestToUpdate.getPhone());
        System.out.println("Rental Days: " + guestToUpdate.getRentalDays());
        System.out.println("Co-tenant: " + guestToUpdate.getCoTenant());
        System.out.print("Enter new phone number: ");
        String newPhone = sc.nextLine();
        guestToUpdate.setPhone(newPhone);
        System.out.print("Enter new number of rental days: ");
        int newDays = Integer.parseInt(sc.nextLine());
        guestToUpdate.setRentalDays(newDays);
        System.out.print("Enter new co-tenant name (optional): ");
        String newCoTenant = sc.nextLine();
        guestToUpdate.setCoTenant(newCoTenant);
        System.out.println("Guest information updated for ID: " + id);
    }

    public void searchGuestByID(Scanner sc) {
        loadGuest();
        System.out.println("=== SEARCH GUEST BY NATIONAL ID ===");
        System.out.print("Enter National ID (12 digits): ");
        String id = sc.nextLine();

        Guest foundGuest = null;
        for (Guest g : guests) {
            if (g.getNationalID().equals(id)) {
                foundGuest = g;
                break;
            }
        }

        if (foundGuest == null) {
            System.out.println("No guest found with the requested ID '" + id + "'");
            return;
        }
        saveGuestInfoToFile();
        Room guestRoom = null;
        for (Room r : roomList) {
            if (r.getRoomID().equalsIgnoreCase(foundGuest.getRoomID())) {
                guestRoom = r;
                break;
            }
        }
        System.out.println("----------------------------------------------------------------");
        System.out.println("Guest information [National ID: " + foundGuest.getNationalID() + "]");
        System.out.println("----------------------------------------------------------------");
        System.out.println(" Full name     : " + foundGuest.getFullName());
        System.out.println(" Phone number  : " + foundGuest.getPhone());
        System.out.println(" Birth day     : " + foundGuest.getBirthDate());
        System.out.println(" Gender        : " + foundGuest.getGender());
        System.out.println("----------------------------------------------------------------");
        System.out.println(" Rental room   : " + foundGuest.getRoomID());
        System.out.println(" Check in      : " + foundGuest.getStartDate());
        System.out.println(" Rental days   : " + foundGuest.getRentalDays());
        System.out.println(" Check out     : " + foundGuest.getStartDate().plusDays(foundGuest.getRentalDays()));
        System.out.println("----------------------------------------------------------------");
        if (guestRoom != null) {
            System.out.println("Room information:");
            System.out.println(" + ID       : " + guestRoom.getRoomID());
            System.out.println(" + Room     : " + guestRoom.getRoomName());
            System.out.println(" + Type     : " + guestRoom.getType());
            System.out.println(" + Daily rate: $" + guestRoom.getDailyRate());
            System.out.println(" + Capacity : " + guestRoom.getCapacity());
            System.out.println(" + Furniture: " + guestRoom.getFurniture());
        }
    }

    public void deleteGuestBeforeArrival(Scanner sc) {
        loadGuest();
        System.out.println("=== DELETE GUEST RESERVATION ===");
        System.out.print("Enter National ID to delete: ");
        String id = sc.nextLine();

        Guest guestToDelete = null;
        for (Guest g : guests) {
            if (g.getNationalID().equals(id)) {
                guestToDelete = g;
                break;
            }
        }

        if (guestToDelete == null) {
            System.out.println("------------------------------------------------------------");
            System.out.println("Booking details for ID '" + id + "' could not be found");
            return;
        }

        LocalDate today = LocalDate.now();
        if (!guestToDelete.getStartDate().isAfter(today)) {
            System.out.println("------------------------------------------------------------");
            System.out.println("The room booking for this guest cannot be cancelled !");
            return;
        }

        
        Room guestRoom = null;
        for (Room r : roomList) {
            if (r.getRoomID().equalsIgnoreCase(guestToDelete.getRoomID())) {
                guestRoom = r;
                break;
            }
        }

        
        System.out.println("----------------------------------------------------------------");
        System.out.println("Guest information [National ID: " + guestToDelete.getNationalID() + "]");
        System.out.println("----------------------------------------------------------------");
        System.out.println(" Full name     : " + guestToDelete.getFullName());
        System.out.println(" Phone number  : " + guestToDelete.getPhone());
        System.out.println(" Birth day     : " + guestToDelete.getBirthDate());
        System.out.println(" Gender        : " + guestToDelete.getGender());
        System.out.println("----------------------------------------------------------------");
        System.out.println(" Rental room   : " + guestToDelete.getRoomID());
        System.out.println(" Check in      : " + guestToDelete.getStartDate());
        System.out.println(" Rental days   : " + guestToDelete.getRentalDays());
        System.out.println(" Check out     : ");
        System.out.println("----------------------------------------------------------------");

        if (guestRoom != null) {
            System.out.println("Room information:");
            System.out.println(" + ID        : " + guestRoom.getRoomID());
            System.out.println(" + Room      : " + guestRoom.getRoomName());
            System.out.println(" + Type      : " + guestRoom.getType());
            System.out.println(" + Daly rate : $" + guestRoom.getDailyRate());
            System.out.println(" + Capacity  : " + guestRoom.getCapacity());
            System.out.println(" + Funiture  : " + guestRoom.getFurniture());
            System.out.println("----------------------------------------------------------------");
        }

        System.out.print("Do you really want to cancel this guest's room booking ? [Y/N]: ");
        String confirm = sc.nextLine().trim();

        if (confirm.equalsIgnoreCase("Y")) {
            guests.remove(guestToDelete);
            System.out.println("... System message ...");
            System.out.println("The booking associated with ID " + id + " has been successfully canceled.");
        } else {
            System.out.println("Cancellation aborted.");
        }
    }

    public void listVacantRooms() {
    System.out.println("=== LIST VACANT ROOMS ===");
    loadGuest();

    LocalDate today = LocalDate.now();
    List<Room> vacantRooms = new ArrayList<>();

        for (Room room : roomList) {
            boolean isOccupied = false;

            for (Guest guest : guests) {
                if (guest.getRoomID().equalsIgnoreCase(room.getRoomID())) {
                    LocalDate checkIn = guest.getStartDate();
                    LocalDate checkOut = checkIn.plusDays(guest.getRentalDays());

                    if (!today.isBefore(checkIn) && today.isBefore(checkOut)) {
                        isOccupied = true;
                        break;
                    }
                }
            }

            if (!isOccupied) {
                vacantRooms.add(room);
            }
        }

        if (vacantRooms.isEmpty()) {
            System.out.println("All rooms have currently been rented out; no rooms are available");
            return;
        }

       
        System.out.println("\nAvailable Room List");
        System.out.println("RoomID | RoomName           | Type       | Rate   | Capacity | Furniture");
        System.out.println("-------+--------------------+------------+--------+----------+-----------------------------");

        for (Room room : vacantRooms) {
            System.out.printf("%-6s | %-20s | %-10s | %-6.1f | %-8d | %s\n",
                    room.getRoomID(), room.getRoomName(), room.getType(),
                    room.getDailyRate(), room.getCapacity(), room.getFurniture());
        }
    }

    public void monthlyRevenueReport(Scanner sc) {
        loadGuest();
        System.out.println("=== MONTHLY REVENUE REPORT ===");
        System.out.print("Enter target month (MM/yyyy): ");
        String input = sc.nextLine();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yyyy");
        YearMonth targetMonth;
       

        try {
            targetMonth = YearMonth.parse(input, formatter);
        } catch (Exception e) {
            System.out.println(" Invalid month format!");
            return;
        }

        List<String[]> reportData = new ArrayList<>();

        for (Guest g : guests) {
            LocalDate checkIn = g.getStartDate();
            YearMonth guestMonth = YearMonth.from(checkIn);
            Room room = findRoomByID(g.getRoomID());
            if (guestMonth.equals(targetMonth)) {
                if (room != null) {
                    double amount = room.getDailyRate() * g.getRentalDays();
                    reportData.add(new String[]{
                        room.getRoomID(), room.getRoomName(), room.getType(),
                        String.format("%.2f", room.getDailyRate()), String.format("%.2f", amount)
                    });
                }
            }
        }

        if (reportData.isEmpty()) {
            System.out.println("There is no data on guests who have rented rooms.");
            return;
        }
        
                System.out.println("\nMonthly Revenue Report - '" + input + "'");
                System.out.println("---------------------------------------------------------------");
                System.out.println("RoomID  | Room Name         | Room type | DailyRate |  Amount ");
                System.out.println("--------+-------------------+-----------+-----------+----------");
            

        for (String[] line : reportData) {
            System.out.printf("%-8s| %-18s| %-10s| %-10s| %-8s\n",
                    line[0], line[1], line[2], line[3], line[4]);
        }
        if (reportData.isEmpty () 
        ) {
            System.out.println("There is no data on guests who have rented rooms.");
        return;
    }

    System.out.println (

    "\nMonthly Revenue Report - '" + input + "'");
    System.out.println (

    "---------------------------------------------------------------");
    System.out.println (

    "RoomID  | Room Name         | Room type | DailyRate |  Amount ");
    System.out.println (
    "--------+-------------------+-----------+-----------+----------");

    for (String[] line : reportData

    
        ) {
            System.out.printf("%-8s| %-18s| %-10s| %-10s| %-8s\n",
                line[0], line[1], line[2], line[3], line[4]);
    }
    }

    
      
    /* public void showCUS() {
         String phone = Inputter.inputString("Enter number phone: ");
        for (Guest g : guests) {
            for(Room r : roomList){
            if(g.getPhone().equals(phone)){
            System.out.println("----------------------------------------------------------------");
            System.out.println("Guest information [National ID: " + g.getNationalID() + "]");
            System.out.println("----------------------------------------------------------------");
            System.out.println(" Full name     : " + g.getFullName());
            System.out.println(" Phone number  : " + g.getPhone());
            System.out.println(" Birth day     : " + g.getBirthDate());
            System.out.println(" Gender        : " + g.getGender());
            System.out.println("----------------------------------------------------------------");
            System.out.println(" Rental room   : " + g.getRoomID());
            System.out.println(" Check in      : " + g.getStartDate());
            System.out.println(" Rental days   : " + g.getRentalDays());
            System.out.println(" Check out     : " + g.getStartDate() + g.getRentalDays());
            System.out.println("----------------------------------------------------------------");
            
            System.out.println("Room information:");
            System.out.println(" + ID        : " + r.getRoomID());
            System.out.println(" + Room      : " + r.getRoomName());
            System.out.println(" + Type      : " + r.getType());
            System.out.println(" + Daly rate : $" + r.getDailyRate());
            System.out.println(" + Capacity  : " + r.getCapacity());
            System.out.println(" + Funiture  : " + r.getFurniture());
            System.out.println("----------------------------------------------------------------");
            }
            }
        }
    }*/
    
      

    public void revenueByRoomType(Scanner sc) {
        loadGuest();
        System.out.println("=== REVENUE REPORT BY ROOM TYPE ===");
        System.out.print("Enter room type: ");
        String type = sc.nextLine().trim();
        boolean valid = roomList.stream().anyMatch(r -> r.getType().equalsIgnoreCase(type));
        if (!valid) {
            System.out.println("Invalid room type !");
            return;
        }

        double total = 0;
        for (Guest g : guests) {
            Room r = findRoomByID(g.getRoomID());
            if (r != null && r.getType().equalsIgnoreCase(type)) {
                total += r.getDailyRate() * g.getRentalDays();
            }
        }

        System.out.println("\nRevenue Report by Room Type");
        System.out.println("----------------------------");
        System.out.printf("  Room type  | Amount\n");
        System.out.println("----------------------------");
        System.out.printf("  %-10s| $%,.2f\n", type, total);
    }
    
    public void loadGuest() {
    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("guestInfo.dat"))) {
            List<Guest> loadedGuest = (List<Guest>) ois.readObject();
            guests.clear();
            guests.addAll(loadedGuest);
            System.out.println("Customer data loaded successfully!");
        } catch (IOException e) {
            if (e instanceof FileNotFoundException) {
                System.out.println("No previous customer data file found. Starting with empty list.");
            } else {
                System.err.println("Error reading customer data: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Customer data format is invalid. " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void saveGuestInfoToFile() {
        System.out.println("=== SAVE GUEST INFORMATION ===");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("guestInfo.dat"))) {
            oos.writeObject(guests);
            System.out.println("Guest information has been successfully saved to guestInfo.dat.");
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private Room findRoomByID(String id) {
        loadGuest();
        for (Room r : roomList) {
            if (r.getRoomID().equalsIgnoreCase(id)) {
                return r;
            }
        }
        return null;
    }

    public void displayAllGuestBookings() {
        loadGuest();
        if (guests.isEmpty()) {
            System.out.println("No guest bookings found.");
            return;
        }
        System.out.println("                                            === ALL GUEST BOOKINGS ===                                            ");
        System.out.printf("%-14s | %-20s | %-12s | %-8s | %-12s | %-8s | %-20s | %-12s | %-10s\n",
            "NationalID", "Name", "Birthdate", "Gender", "Phone", "RoomID", "RoomName", "StartDate", "RentalDays");
        System.out.println("---------------+----------------------+--------------+----------+--------------+----------+----------------------+--------------+------------");
        for (Guest g : guests) {
            String roomName = "";
            if (roomList != null) {
                for (Room r : roomList) {
                    if (r.getRoomID().equalsIgnoreCase(g.getRoomID())) {
                        roomName = r.getRoomName();
                        break;
                    }
                }
            }
            System.out.printf("%-14s | %-20s | %-12s | %-8s | %-12s | %-8s | %-20s | %-12s | %-10d\n",
                g.getNationalID(),
                g.getFullName(),
                g.getBirthDate(),
                g.getGender(),
                g.getPhone(),
                g.getRoomID(),
                roomName,
                g.getStartDate(),
                g.getRentalDays()
            );
        }
    }
    public void FilterByBirthDate(){
        loadGuest();
        DateTimeFormatter date = DateTimeFormatter.ofPattern("MM/yyyy");
        String birthdate= Inputter.inputString("Enter birthdate(MM/yyyy): ");
       YearMonth checkMonth;
       try {
            checkMonth = YearMonth.parse(birthdate, date);
        } catch (Exception e) {
            System.out.println(" Invalid month format!");
            return;
        }
       List<Guest> checkGuest = new ArrayList<>();
       for(Guest g : guests){
           LocalDate checkBirth = g.getBirthDate();
           YearMonth MonthCheck=YearMonth.from(checkBirth);
           if(MonthCheck.equals(checkMonth)){
               checkGuest.add(g);
           }
       }
        for(Guest guest : checkGuest){
        
            System.out.println("--- Guest Info ---");
            System.out.println("NationalID: " + guest.getNationalID());
            System.out.println("Room ID: " + guest.getRoomID());
            System.out.println("Name: " + guest.getFullName());
            System.out.println("Birthdate: " + guest.getBirthDate());
            System.out.println("Gender: " + guest.getGender());
            System.out.println("Phone: " + guest.getPhone());
            System.out.println("check-in: " + guest.getStartDate());
            System.out.println("check out: "+guest.getStartDate().plusDays(guest.getRentalDays()));
            System.out.println();
        }
        /*System.out.println("--- Booked Rooms ---");
        System.out.printf("%-6s | %-18s | %-10s | %-7s | %-8s | %-12s | %-12s\n",
            "RoomID", "RoomName", "Type", "Rate", "Capacity", "StartDate", "RentalDays");
        System.out.println("-------+--------------------+------------+---------+----------+------------+------------");
        for (Guest g : checkGuest) {
            String roomName = "";
            String type = "";
            double rate = 0.0;
            int capacity = 0;
            for (Room r : roomList) {
                if (r.getRoomID().equalsIgnoreCase(g.getRoomID())) {
                    roomName = r.getRoomName();
                    type = r.getType();
                    rate = r.getDailyRate();
                    capacity = r.getCapacity();
                    break;
                }
            }
            System.out.printf("%-6s | %-18s | %-10s | %-7.1f | %-8d | %-12s | %-12d\n",
                g.getRoomID(), roomName, type, rate, capacity, g.getStartDate(), g.getRentalDays()
            );
        }*/
    }
    public void listAvailableFiles() {
        System.out.println("=== AVAILABLE FILES IN PROJECT ===");
        File projectRoot = new File(".");
        System.out.println("Project root files:");
        listFilesInDirectory(projectRoot);
        File dataDir = new File("src/data");
        if (dataDir.exists()) {
            System.out.println("\nFiles in src/data:");
            listFilesInDirectory(dataDir);
        }
        File srcDir = new File("src");
        if (srcDir.exists()) {
            System.out.println("\nFiles in src:");
            listFilesInDirectory(srcDir);
        }
    }
    /*public void searchGuestByStartDate(List<Guest> guestList) {
        Scanner sc = new Scanner(System.in);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        System.out.print("Nhập ngày đặt phòng (yyyy-MM-dd): ");
        String inputDate = sc.nextLine();

        try {
            LocalDate searchDate = LocalDate.parse(inputDate, formatter);
            boolean found = false;

            for (Guest guest : guestList) {
                if (guest.getStartDate().equals(searchDate)) {
                    System.out.println("Thông tin khách:");
                    System.out.println("ID: " + guest.getNationalID());
                    System.out.println("Tên: " + guest.getFullName());
                    System.out.println("Phòng: " + guest.getRoomID());
                    System.out.println("Ngày bắt đầu: " + guest.getStartDate());
                    System.out.println("-----------------------------");
                    found = true;
                }
            }

            if (!found) {
                System.out.println("Không tìm thấy khách nào đặt vào ngày " + inputDate);
            }

        } catch (Exception e) {
            System.out.println("Ngày nhập không hợp lệ! Định dạng đúng là yyyy-MM-dd.");
        }
    }
    public void sortGuestsByRoomPrice(List<Guest> guestList, List<Room> roomList) {
    // Tạo map để tra nhanh giá phòng theo RoomID
    Map<String, Double> roomPriceMap = new HashMap<>();
    for (Room room : roomList) {
        roomPriceMap.put(room.getRoomID(), room.getDailyRate());
    }

    // Sort guestList dựa trên giá phòng
    guestList.sort((g1, g2) -> {
        double price1 = roomPriceMap.getOrDefault(g1.getRoomID(), 0.0);
        double price2 = roomPriceMap.getOrDefault(g2.getRoomID(), 0.0);
        return Double.compare(price1, price2);
    });

    // Hiển thị danh sách sau khi sắp xếp
    System.out.println("Danh sách khách hàng sau khi sắp xếp theo giá phòng (tăng dần):");
    for (Guest guest : guestList) {
        double price = roomPriceMap.getOrDefault(guest.getRoomID(), 0.0);
        System.out.printf("ID: %s | Tên: %s | Phòng: %s | Giá: %.2f%n",
                guest.getNationalID(), guest.getFullName(), guest.getRoomID(), price);
    }
}*/
    private void listFilesInDirectory(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile()) {
                    System.out.println("  [FILE] " + file.getName());
                } else if (file.isDirectory()) {
                    System.out.println("  [DIR] " + file.getName() + "/");
                }
            }
        }
    }

}
