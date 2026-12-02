import java.util.concurrent.CountDownLatch;

class BusReservation {
    boolean seatBooked = false;
    CountDownLatch latch;

    BusReservation(CountDownLatch latch) {
        this.latch = latch;
    }

    void bookWithoutSync(String name) {
        if (!seatBooked) {
            System.out.println(name + " checking seat...");

            latch.countDown();
            try {
                latch.await();
                Thread.sleep(100);
            } catch (Exception e) {}

            seatBooked = true;
            System.out.println(name + " booked the seat!");
        } else {
            System.out.println(name + " failed to book.");
        }
    }


    synchronized void bookWithSync(String name) {
        if (!seatBooked) {
            seatBooked = true;
            System.out.println(name + " booked the seat!");
        } else {
            System.out.println(name + " failed. Seat already booked.");
        }
    }
}

public class Mainthread {
    public static void main(String[] args) throws Exception {

        System.out.println("WITHOUT SYNCHRONIZATION:");

        CountDownLatch latch = new CountDownLatch(2);
        BusReservation b1 = new BusReservation(latch);

        Thread t1 = new Thread(() -> b1.bookWithoutSync("Customer 1"));
        Thread t2 = new Thread(() -> b1.bookWithoutSync("Customer 2"));

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("\nWITH SYNCHRONIZATION:");

        BusReservation b2 = new BusReservation(null);

        Thread t3 = new Thread(() -> b2.bookWithSync("Customer 1"));
        Thread t4 = new Thread(() -> b2.bookWithSync("Customer 2"));

        t3.start();
        t4.start();

        t3.join();
        t4.join();
    }
}
