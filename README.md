# ShipNet

ShipNet is a Java console application for registering and tracking letters and parcels.

## Features

- Register customers, letters, and parcels
- Assign couriers and update shipment status
- Calculate shipment prices and estimated delivery dates
- Apply courier availability and shipment capacity rules

## Run

From the repository root:

```bash
javac -d /tmp/shipnet-classes $(find ShipNet/src -name "*.java")
java -cp /tmp/shipnet-classes shipnet.Main
