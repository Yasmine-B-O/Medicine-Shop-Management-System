/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.io.File;

/**
 *
 * @author saswat
 */
public class PharmacyUtils {
    // Ensure paths end with "\\" to prevent file path errors
    public static String billPath = "D:\\CREATIVE TECHNO COLLEGE\\3rd Sem\\JAVA PROJECT\\Medicine_Shop_Management_System\\Bills\\";
    public static String excelBillPath = "D:\\CREATIVE TECHNO COLLEGE\\3rd Sem\\JAVA PROJECT\\Medicine_Shop_Management_System\\ExcelBills\\";

    // Create directories if they do not exist
    static {
        new File(billPath).mkdirs();
        new File(excelBillPath).mkdirs();
    }
}
