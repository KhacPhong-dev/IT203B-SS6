import service.TicketPool;
import thread.BookingCounter;
import thread.TicketSupplier;

public class BTTH {

    public static void main(String[] args) throws InterruptedException {

        TicketPool roomA = new TicketPool("A", 10);
        TicketPool roomB = new TicketPool("B", 10);

        BookingCounter counter1 = new BookingCounter("Quầy 1", roomA, roomB);
        BookingCounter counter2 = new BookingCounter("Quầy 2", roomA, roomB);
        BookingCounter counter3 = new BookingCounter("Quầy 3", roomA, roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);
        Thread t3 = new Thread(counter3);

        TicketSupplier supplier =
                new TicketSupplier(roomA, roomB, 5, 5000, 2);

        Thread supplierThread = new Thread(supplier);

        t1.start();
        t2.start();
        t3.start();
        supplierThread.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("\n===== TỔNG KẾT =====");

        System.out.println(counter1.getCounterName() + " bán: " + counter1.getTotalSold());
        System.out.println(counter2.getCounterName() + " bán: " + counter2.getTotalSold());
        System.out.println(counter3.getCounterName() + " bán: " + counter3.getTotalSold());

        System.out.println("Vé còn lại phòng A: " + roomA.getAvailableCount());
        System.out.println("Vé còn lại phòng B: " + roomB.getAvailableCount());
    }
}
