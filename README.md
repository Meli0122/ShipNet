# ShipNet

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white)
![Eclipse](https://img.shields.io/badge/IDE-Eclipse-2C2255?logo=eclipseide&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?logo=git&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)
![Markdown](https://img.shields.io/badge/Docs-Markdown-000000?logo=markdown&logoColor=white)
![Mermaid](https://img.shields.io/badge/Diagrams-Mermaid-FF3670?logo=mermaid&logoColor=white)
![Console app](https://img.shields.io/badge/UI-console-4D4D4D)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

**Team NEX** · Java OOP course · Sprint 1

ShipNet is a small console program for the front desk of a courier company. The clerk registers customers, letters and parcels, gets a price for each one, hands it to a courier and follows it until it is delivered or sent back.

---

## Team


| Name | GitHub | Main area |
|---|---|---|
| Melisa Dashja | [Meli0122]| `Shipment`, `Letter`, `Parcel`, `ShipmentStatus`, project setup |
| Morena Dokolli | [morenadokolli24-del] | `Customer`, `Address`, `Courier`, console|
| Helios Cukaj | [HeliosCukaj]| `PostOffice`, `ServiceLevel`, sample data |

Repository: https://github.com/Meli0122/ShipNet

## What the Program Does

ShipNet is a Java-based shipment management system that simulates the daily operations of a courier company. It allows employees to register customers and shipments, calculate delivery prices, assign couriers, update shipment statuses and track deliveries.

## Who Uses It

Courier company employees or clerks use the system to organize customer information, register letters and parcels, manage deliveries and track shipments.
---

## Tech and tools

| | What we used it for |
|---|---|
| **Java 8+** | The whole program. We kept to Java 8 so it runs on the lab machines without changing the project settings. |
| **Eclipse** | Writing, running and debugging. The repo is an Eclipse project (`ShipNet/`). |
| **Git + GitHub** | Version control, one branch per change, and sharing the code between the three of us. |
| **Markdown** | This README. |
| **Mermaid** | The class diagram below. GitHub draws it straight from the text, so it stays next to the code. |
| **Claude (AI assistant)** | Reviewing our code against the brief. Details in [How we used AI](#how-we-used-ai). |

---

## How to run

You need Java 8 or newer.

**In Eclipse:** *File → Import → Existing Projects into Workspace*, pick the `ShipNet` folder, then run `shipnet.Main`.

**From a terminal**, starting in the repository folder:

```bash
cd ShipNet
mkdir -p bin
javac -d bin $(find src -name "*.java")
java -cp bin shipnet.Main
```

On Windows PowerShell:

```powershell
cd ShipNet
mkdir bin -Force
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin shipnet.Main
```

The program starts with some sample data already loaded: three customers, two couriers and three shipments. `SN0001` is waiting for a courier, `SN0002` is already on the road with courier `C01`, and `SN0003` is a certified overnight letter.

---

## Menu

```
=== SHIPNET - ShipNet Central Post Office ===
 1. List shipments
 2. Register letter
 3. Register parcel
 4. Track shipment
 5. Assign courier
 6. Update shipment status
 7. Price report
 8. List customers
 9. Register customer
10. List couriers
 0. Exit
```

A few things worth knowing:

- **Assign courier** only works on a shipment that is still *Registered* and has no courier. The courier has to be on duty and can carry at most 3 shipments at a time.
- **Update shipment status** only shows the statuses the shipment is allowed to move to. It can't go *In transit* without a courier, and once it is *Delivered* or *Returned* the courier is free again.
- **Price report** shows each shipment's base price and what it would cost with every service level. The level the customer picked is marked with `*`.
- If you type something wrong, like a letter instead of a number, an option that doesn't exist or an empty answer, the program tells you what was wrong and asks again. It doesn't crash.

### Status flow

```
REGISTERED ──► IN_TRANSIT ──► OUT_FOR_DELIVERY ──► DELIVERED
                   │                 │
                   └────► RETURNED ◄─┘
```

---

## Screenshots

These are taken from real runs of the program with the sample data. What the user typed is in yellow.

**The menu, and the shipments that are there at startup**

![Main menu and list of shipments](docs/screenshots/01-menu-and-shipments.png)

**Registering a parcel.** It is 2.5 kg, but at 40 × 30 × 20 cm it counts as 4.8 kg by volume, so that's what gets charged: 4.00 + 4.8 × 1.80 + 3.00 for fragile = 15.64 EUR.

![Registering a fragile parcel](docs/screenshots/02-register-parcel.png)

**Tracking a shipment**

![Tracking shipment SN0002](docs/screenshots/03-track-shipment.png)

**Giving a letter to a courier and sending it on its way.** Once Sara has it, *In transit* becomes possible.

![Assigning courier C02 and moving SN0001 to In transit](docs/screenshots/04-assign-courier-and-status.png)

**Delivering a parcel.** Only the allowed next steps are offered, and after *Delivered* nothing can change.

![Moving SN0002 to Out for delivery, then Delivered](docs/screenshots/05-deliver-shipment.png)

**Price report.** One `calculatePrice()` for every shipment, but letters and parcels each use their own pricing rule.

![Price report for all shipments and service levels](docs/screenshots/06-price-report.png)

**Wrong input.** Nothing crashes. The program says what was wrong and asks again.

![Wrong input at the menu and while registering a letter](docs/screenshots/07-bad-input.png)

**Rules the program enforces.** You can't give a courier a shipment that is already on the road, and a shipment can't leave without a courier.

![Errors when breaking the courier and status rules](docs/screenshots/08-business-rules.png)

---

## The classes

| Class | Package | In short |
|---|---|---|
| `Main` | `shipnet` | Starts everything: creates the post office, loads the sample data, opens the menu. |
| `ShipNetConsole` | `console` | The menu. The only class that reads from the keyboard or prints anything. |
| `PostOffice` | `service` | Keeps the lists of customers, couriers and shipments. Nobody else gets the real lists, only copies. |
| `SampleData` | `service` | The data the program starts with. |
| `Shipment` | `model` | Abstract parent of every shipment: tracking number, sender, receiver, service level, status and courier. It holds the rules for changing status and assigning a courier. |
| `Letter` | `model` | A letter. Has its own weight and "certified" option, and its own way of working out the price. |
| `Parcel` | `model` | A parcel. Has weight, size and "fragile", and prices by real or volume weight. |
| `Customer` | `model` | Someone who sends or receives. The ID never changes; name, phone and address can. |
| `Address` | `model` | Street, city, postal code, country. Never changes; if a customer moves, they get a new `Address`. |
| `Courier` | `model` | A delivery person. Knows if they are on duty and how many shipments they are carrying. |
| `Validator` | `model` | Small helper so every class checks its values the same way. |
| `ServiceLevel` | `enums` | Standard, Express, Overnight. Each one carries its price multiplier and delivery days. |
| `ShipmentStatus` | `enums` | The five stages of a shipment, and which stage is allowed to come next. |

---
## Relationships

- **Hierarchy:** Abstract class `Shipment` with subclasses `Letter` and `Parcel`.
  - Overridden method: `calculatePrice()`.

- **Owns a list:** `PostOffice` holds a `List<Shipment>` and a `List<Courier>`. It is responsible for managing these lists through its own methods.

- **Enum:** `ServiceLevel` with the constants `STANDARD`, `EXPRESS` and `OVERNIGHT`, each carrying a delivery price multiplier.

- **Additional enum:** `ShipmentStatus` with the constants `REGISTERED`, `IN_TRANSIT`, `OUT_FOR_DELIVERY`, `DELIVERED` and `RETURNED`.

---

## Class diagram

```mermaid
classDiagram
  direction TB
  class ShipNetConsole {
    -PostOffice office
    -Scanner input
    +run()
    -readInt(prompt, min, max) int
    -readDouble(prompt) double
    -readYesNo(prompt) boolean
    -readText(prompt) String
  }
  class PostOffice {
    -String name
    -List~Customer~ customers
    -List~Courier~ couriers
    -List~Shipment~ shipments
    -int nextNumber
    +addCustomer(Customer c)
    +addCourier(Courier c)
    +findCustomer(int id) Customer
    +findCourier(String id) Courier
    +findShipment(String number) Shipment
    +registerLetter(...) Shipment
    +registerParcel(...) Shipment
    +assignCourier(String number, String courierId)
    +updateStatus(String number, ShipmentStatus s)
    +calculateTotal() double
    +getShipments() List~Shipment~
    +getCustomers() List~Customer~
    +getCouriers() List~Courier~
  }
  class Shipment {
    <<abstract>>
    -String trackingNumber
    -Customer sender
    -Customer receiver
    -ServiceLevel serviceLevel
    -LocalDate registrationDate
    -ShipmentStatus status
    -Courier courier
    +getTypeName()* String
    +getDetails()* String
    +calculateBasePrice()* double
    +calculatePrice() double
    +calculatePriceFor(ServiceLevel l) double
    +assignCourier(Courier c)
    +updateStatus(ShipmentStatus next)
    +getEstimatedDeliveryDate() LocalDate
    +equals(Object o) boolean
    +hashCode() int
  }
  class Letter {
    -int weightGrams
    -boolean certified
    +calculateBasePrice() double
  }
  class Parcel {
    -double weightKg
    -int lengthCm
    -int widthCm
    -int heightCm
    -boolean fragile
    +getChargeableWeightKg() double
    +calculateBasePrice() double
  }
  class Customer {
    -int id
    -String name
    -String phone
    -Address address
    +setName(String)
    +setPhone(String)
    +setAddress(Address)
    +compareTo(Customer) int
    +equals(Object o) boolean
    +hashCode() int
  }
  class Address {
    -String street
    -String city
    -String postalCode
    -String country
  }
  class Courier {
    -String courierId
    -String name
    -boolean onDuty
    -int activeShipments
    +isAvailable() boolean
    ~takeShipment()
    ~releaseShipment()
  }
  class ServiceLevel {
    <<enumeration>>
    STANDARD
    EXPRESS
    OVERNIGHT
    -String label
    -double priceMultiplier
    -int estimatedDays
  }
  class ShipmentStatus {
    <<enumeration>>
    REGISTERED
    IN_TRANSIT
    OUT_FOR_DELIVERY
    DELIVERED
    RETURNED
    +canChangeTo(ShipmentStatus next) boolean
    +isFinal() boolean
  }
  ShipNetConsole --> PostOffice : uses
  PostOffice "1" *-- "0..*" Shipment : shipments
  PostOffice "1" o-- "0..*" Customer : customers
  PostOffice "1" o-- "0..*" Courier : couriers
  Shipment <|-- Letter
  Shipment <|-- Parcel
  Shipment --> "2" Customer : sender, receiver
  Shipment --> "0..1" Courier : courier
  Shipment --> "1" ServiceLevel
  Shipment --> "1" ShipmentStatus
  Customer *-- "1" Address
```

How to read it: a filled diamond means the owner creates and controls the other object, a hollow one means it only keeps a list of them, and the hollow triangle means "extends". `Main`, `SampleData` and `Validator` are left out to keep the picture readable.

---

## How We Used AI

We used AI during the project as a tool to help us with different parts of the work. It was useful for reviewing the code, understanding the requirements and improving the overall organization of the project.

Some of the ways we used it include:

- **Requirements:** Helping us check the project against the Sprint 1 requirements.
- **Code review:** Identifying possible errors and suggesting corrections, particularly with input validation and shipment status updates.
- **Understanding the code:** Explaining certain methods and helping us understand how different classes work together.
- **Documentation:** Helping us organize the README and improve its wording and structure.

We reviewed the suggestions and made adjustments where needed. We also used the program to check that the changes worked as expected.

---

## Next: Sprint 2

- Our own exception classes instead of the built-in ones
- Saving and loading data from files
- Unit tests
- Courier management from the menu (going on and off duty)

---

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
