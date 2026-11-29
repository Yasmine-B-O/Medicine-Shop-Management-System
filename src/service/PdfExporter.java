package service;

import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import common.OpenPdf;
import dao.PharmacyUtils;
import javax.swing.table.TableModel;
import java.io.FileOutputStream;
import java.util.Date;

public class PdfExporter implements BillExporter {
    @Override
    public void export(String billId, int total, String username, String paymentMode, String transactionId, TableModel cartModel) {
        com.itextpdf.text.Document doc = new com.itextpdf.text.Document();
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(PharmacyUtils.billPath + billId + ".pdf"));
            doc.open();
            doc.add(new Paragraph("Medicine Shop Management System\n"));
            doc.add(new Paragraph("Bill ID: " + billId + "\nDate: " + new Date() + "\nTotal: " + total));
            doc.add(new Paragraph("Payment: " + paymentMode + "\nTransaction: " + transactionId));
            doc.add(new Paragraph("**************************************************"));

            PdfPTable tbl = new PdfPTable(6);
            tbl.addCell("ID"); tbl.addCell("Name"); tbl.addCell("Company"); tbl.addCell("Price"); tbl.addCell("Units"); tbl.addCell("Total");
            for (int i = 0; i < cartModel.getRowCount(); i++) {
                for (int j = 0; j < 6; j++) tbl.addCell(cartModel.getValueAt(i, j).toString());
            }
            doc.add(tbl);
            doc.close();
            OpenPdf.openById(billId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}