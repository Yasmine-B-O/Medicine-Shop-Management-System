package model;

public class Medicine {
    private Integer medicinePk; //Primary key from DB
    private String uniqueId;
    private String name;
    private String companyName;
    private Long quantity;
    private Long price;
    private String expDate; //Format: yyyy-MM-dd

    public Medicine() { }

    public Medicine(String uniqueId, String name, String companyName, Long quantity, Long price, String expDate) {
        this.uniqueId = uniqueId;
        this.name = name;
        this.companyName = companyName;
        this.quantity = quantity;
        this.price = price;
        this.expDate = expDate;
    }

    public Integer getMedicinePk() { return medicinePk; }
    public void setMedicinePk(Integer medicinePk) { this.medicinePk = medicinePk; }

    public String getUniqueId() { return uniqueId; }
    public void setUniqueId(String uniqueId) { this.uniqueId = uniqueId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public Long getQuantity() { return quantity; }
    public void setQuantity(Long quantity) { this.quantity = quantity; }

    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }

    public String getExpDate() { return expDate; }
    public void setExpDate(String expDate) { this.expDate = expDate; }
}
