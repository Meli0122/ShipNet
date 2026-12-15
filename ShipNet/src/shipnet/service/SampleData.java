package shipnet.service;

import shipnet.enums.ServiceLevel;
import shipnet.enums.ShipmentStatus;
import shipnet.model.Address;
import shipnet.model.Courier;
import shipnet.model.Customer;
import shipnet.model.Shipment;

/**
 * Creates the data the program starts with, so every menu option has
 * something to show at once. Everything goes through PostOffice methods,
 * so the same rules apply as for data typed in the console.
 */
public final class SampleData {

    private SampleData() {
    }

    public static void load(PostOffice office) {
        Address a1 = new Address("Rruga e Durresit 10", "Tirana", "1001", "Albania");
        Address a2 = new Address("Rruga Kole Idromeno 5", "Shkoder", "4001", "Albania");
        Address a3 = new Address("Bulevardi Epidamn 22", "Durres", "2001", "Albania");

        Customer c1 = new Customer(1, "Arta Hoxha", "+355 69 123 4567", a1);
        Customer c2 = new Customer(2, "Erion Kola", "+355 68 234 5678", a2);
        Customer c3 = new Customer(3, "Lira Gjoni", "+355 67 345 6789", a3);
        office.addCustomer(c1);
        office.addCustomer(c2);
        office.addCustomer(c3);

        office.addCourier(new Courier("C01", "Dritan Leka"));
        office.addCourier(new Courier("C02", "Sara Marku"));

        // SN0001: a plain letter, still waiting for a courier
        office.registerLetter(c1, c2, ServiceLevel.STANDARD, 100, false);

        // SN0002: a fragile parcel, already on its way with courier C01
        Shipment parcel = office.registerParcel(c2, c1, ServiceLevel.EXPRESS, 3.5, 30, 20, 15, true);
        office.assignCourier(parcel.getTrackingNumber(), "C01");
        office.updateStatus(parcel.getTrackingNumber(), ShipmentStatus.IN_TRANSIT);

        // SN0003: a certified overnight letter
        office.registerLetter(c3, c1, ServiceLevel.OVERNIGHT, 180, true);
    }
}
