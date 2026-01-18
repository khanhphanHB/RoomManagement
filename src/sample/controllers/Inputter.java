package sample.controllers;
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 *
 * @author PHAN HOA BAO KHANH
 */
public class Inputter implements Acceptable {

    private static Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static int inputInt(String mess) {
        while (true) {
            String temp = inputString(mess);
            if (Acceptable.isValid(temp, Acceptable.INTEGER_VALID)) {
                return Integer.parseInt(temp);
            }
            System.out.println(" Invalid integer. Please enter again.");
        }
    }

    public static double inputDouble(String mess) {
        while (true) {
            String temp = inputString(mess);
            if (Acceptable.isValid(temp, Acceptable.DOUBLE_VALID)) {
                return Double.parseDouble(temp);
            }
            System.out.println(" Invalid number. Please enter again.");
        }
    }

    public static String inputString(String mess) {
        System.out.println(mess);
        return sc.nextLine().trim();
    }

    public static LocalDate inputDate(String mess, boolean mustFuture) {
        while (true) {
            String dateStr = inputString(mess);
            try {
                LocalDate date = LocalDate.parse(dateStr, DATE_FORMATTER);
                if (mustFuture && !date.isAfter(LocalDate.now())) {
                    System.out.println("Date must be in the future!");
                } else {
                    return date;
                }
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format! Please enter again (dd/MM/yyyy).");
            }
        }
    }

    public static String inputGender() {
        while (true) {
            String g = inputString("Gender (M/F): ").trim().toUpperCase();
            if (g.equals("M")) return "Male";
            if (g.equals("F")) return "Female";
            System.out.println("Invalid gender! Enter M or F.");
        }
    }
}
