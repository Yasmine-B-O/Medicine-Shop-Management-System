package dao;

public class DAOFactory {
    public static UserDAO getUserDAO() {
        return new UserDAO();
    }

    public static MedicineDAO getMedicineDAO() {
        return new MedicineDAO();
    }

    public static BillDAO getBillDAO() {
        return new BillDAO();
    }
}
