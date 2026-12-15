package shipnet.model;

/**
 * A postal address. Immutable: once created it never changes, so all fields
 * are final and there are no setters. A customer who moves gets a new Address.
 */
public class Address {

    private final String street;
    private final String city;
    private final String postalCode;
    private final String country;

    public Address(String street, String city, String postalCode, String country) {
        this.street = Validator.requireText(street, "Street");
        this.city = Validator.requireText(city, "City");
        this.postalCode = Validator.requireText(postalCode, "Postal code");
        this.country = Validator.requireText(country, "Country");
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

    @Override
    public String toString() {
        return street + ", " + postalCode + " " + city + ", " + country;
    }
}