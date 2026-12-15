package shipnet.service;

import shipnet.enums.ServiceLevel;
import shipnet.model.*;

public class SampleData {
    public static void load(PostOffice office) {
        Address a1 = new Address("Rruga e Durresit 10", "Tirana","1001", "Albania");
        Address a2 = new Address("Rruga Kole Idromeno 5", "Shkoder", "4001", "Albania");

        Customer c1 = new Customer(1, "Arta Hoxha", "+355 69 123 4567", a1);
        Customer c2 = new Customer(2, "Erion Kola", "+355 68 234 5678", a2);
        office.addCustomer(c1);
        office.addCustomer(c2);

        office.addCourier(new Courier("C01", "Dritan Leka"));
        office.addCourier(new Courier("C02", "Sara Marku"));

        office.registerLetter(c1, c2, ServiceLevel.STANDARD, 100, false);
      office.registerParcel(c2, c1, ServiceLevel.EXPRESS, 3.5, 30, 20, 15, true);
    }
}
