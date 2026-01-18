package sample.dto;

import java.io.Serializable;
import java.time.LocalDate;

public class Guest implements Serializable {
    private String nationalID;
    private String fullName;
    private LocalDate birthDate;
    private String gender;
    private String phone;
    private String roomID;
    private int rentalDays;
    private LocalDate startDate;
    private String coTenant;

    public Guest(String nationalID, String fullName, LocalDate birthDate, String gender,
                 String phone, String roomID, int rentalDays, LocalDate startDate, String coTenant) {
        this.nationalID = nationalID;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.gender = gender;
        this.phone = phone;
        this.roomID = roomID;
        this.rentalDays = rentalDays;
        this.startDate = startDate;
        this.coTenant = coTenant;
    }

    public String getNationalID() {
        return nationalID;
    }

    public void setNationalID(String nationalID) {
        this.nationalID = nationalID;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getGender() {
        if (gender == null || gender.isEmpty()) return gender;
        return gender.substring(0, 1).toUpperCase() + gender.substring(1).toLowerCase();
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRoomID() {
        return roomID;
    }

    public void setRoomID(String roomID) {
        this.roomID = roomID;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    public void setRentalDays(int rentalDays) {
        this.rentalDays = rentalDays;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getCoTenant() {
        return coTenant;
    }

    public void setCoTenant(String coTenant) {
        this.coTenant = coTenant;
    }



    @Override
    public String toString() {
        return "Guest{" + "nationalID=" + nationalID + ", fullName=" + fullName + ", birthDate=" + birthDate + ", gender=" + getGender() + ", phone=" + phone + ", roomID=" + roomID + ", rentalDays=" + rentalDays + ", startDate=" + startDate + ", coTenant=" + coTenant + '}';
    }

   
}
