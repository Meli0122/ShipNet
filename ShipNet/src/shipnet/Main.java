package shipnet;

import shipnet.console.ShipNetConsole;
import shipnet.service.PostOffice;
import shipnet.service.SampleData;

/**
 * Entry point. It only creates the post office, loads the sample data and
 * launches the console; it contains no business logic.
 */
public class Main {

    public static void main(String[] args) {
        PostOffice postOffice = new PostOffice("ShipNet Central Post Office");
        SampleData.load(postOffice);
        new ShipNetConsole(postOffice).run();
    }
}
