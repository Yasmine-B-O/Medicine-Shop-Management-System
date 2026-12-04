package service;
import javax.swing.table.TableModel;
public interface BillExporter {
    void export(String billId, int total, String username, String paymentMode,
                String transactionId, TableModel cartModel) throws Exception;
}