package dao;


import java.io.File;

public class PharmacyUtils {

    private static final String ROOT =
            System.getProperty("user.home") + File.separator + "PharmacyBills" + File.separator;

    public static final String billPath = ROOT + "Bills" + File.separator;
    public static final String excelBillPath = ROOT + "ExcelBills" + File.separator;

    static {
        new File(billPath).mkdirs();
        new File(excelBillPath).mkdirs();
    }

    private PharmacyUtils() { }
}
