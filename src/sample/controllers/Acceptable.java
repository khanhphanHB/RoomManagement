/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sample.controllers;

/**
 *
 * @author PHAN HOA BAO KHANH
 */
public interface Acceptable {

    public final String INTEGER_VALID = "^-?\\d+$";
    public final String DOUBLE_VALID = "^-?\\d+(\\.\\d+)?$";
    public final String NATIONAL_ID_VALID = "^0\\d{11}$";
    public final String FULL_NAME_VALID = "^[A-Za-zÀ-ỹ][\\p{L}\\s]{1,24}$";
    public final String GENDER_VALID = "^(Male|Female)$";
    public final String PHONE_VALID = "^0\\d{9}$";
    public final String ROOM_ID_VALID = "^[A-Za-z]\\d{1,4}$";
    public final String POSITIVE_INT_VALID = "^[1-9]\\d*$";

    public static boolean isValid(String data, String pattern) {
        return data.matches(pattern);
    }
}
