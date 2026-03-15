import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Scanner;
class Ticket {

    String ticketId;
    boolean isSold = false;

    public Ticket(String id) {
        this.ticketId = id;
    }
}

class TicketPool {

    String roomName;
    List<Ticket> tickets = new ArrayList<>();

    public TicketPool(String roomName, int count) {

        this.roomName = roomName;

        for (int i = 1; i <= count; i++) {
            tickets.add(new Ticket(
                    roomName + "-" + String.format("%03d", i)
            ));
        }
    }

    public synchronized Ticket sellTicket() {

        for (Ticket t : tickets) {
            if (!t.isSold) {
                t.isSold = true;
                return t;
            }
        }

        return null;
    }

    public int soldCount() {

        int c = 0;

        for (Ticket t : tickets) {
            if (t.isSold) c++;
        }

        return c;
    }

    public int totalTickets() {
        return tickets.size();
    }
}

class BookingCounter implements Runnable {

    String name;
    TicketPool[] pools;
    boolean running = true;
    Random random = new Random();

    public BookingCounter(String name, TicketPool[] pools) {
        this.name = name;
        this.pools = pools;
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {

        System.out.println(name + " bắt đầu bán vé...");

        while (running) {

            TicketPool pool = pools[random.nextInt(pools.length)];

            Ticket ticket = pool.sellTicket();

            if (ticket != null) {
                System.out.println(name + " đã bán vé " + ticket.ticketId);
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {}
        }
    }
}


class DeadlockDetector {

    public static void detectDeadlock() {

        ThreadMXBean bean = ManagementFactory.getThreadMXBean();

        long[] threadIds = bean.findDeadlockedThreads();

        System.out.println("Đang quét deadlock...");

        if (threadIds == null) {
            System.out.println("Không phát hiện deadlock.");
        } else {
            System.out.println("Phát hiện DEADLOCK!");
        }
    }
}


class CinemaSystem {

    TicketPool[] pools;
    List<BookingCounter> counters = new ArrayList<>();
    ExecutorService executor;

    boolean running = false;

    public void start(int rooms, int ticketsPerRoom, int counterCount) {

        pools = new TicketPool[rooms];

        for (int i = 0; i < rooms; i++) {

            char roomName = (char) ('A' + i);

            pools[i] = new TicketPool(String.valueOf(roomName), ticketsPerRoom);
        }

        executor = Executors.newFixedThreadPool(counterCount);

        for (int i = 1; i <= counterCount; i++) {

            BookingCounter counter =
                    new BookingCounter("Quầy " + i, pools);

            counters.add(counter);

            executor.execute(counter);
        }

        running = true;

        System.out.println("Đã khởi tạo hệ thống với "
                + rooms + " phòng, "
                + (rooms * ticketsPerRoom) + " vé, "
                + counterCount + " quầy");
    }

    public void stop() {

        for (BookingCounter c : counters) {
            c.stop();
        }

        executor.shutdown();

        running = false;

        System.out.println("Đã tạm dừng tất cả quầy bán vé.");
    }

    public void statistics() {

        System.out.println("\n=== THỐNG KÊ HIỆN TẠI ===");

        int totalRevenue = 0;

        for (TicketPool p : pools) {

            int sold = p.soldCount();

            System.out.println("Phòng " + p.roomName
                    + ": Đã bán "
                    + sold + "/" + p.totalTickets() + " vé");

            totalRevenue += sold * 250000;
        }

        System.out.println("Tổng doanh thu: "
                + totalRevenue + " VNĐ");
    }
}


public class Ex_06 {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        CinemaSystem system = new CinemaSystem();

        while (true) {

            System.out.println("\n===== MENU =====");
            System.out.println("1. Bắt đầu mô phỏng");
            System.out.println("2. Tạm dừng mô phỏng");
            System.out.println("3. Tiếp tục mô phỏng");
            System.out.println("5. Xem thống kê");
            System.out.println("6. Phát hiện deadlock");
            System.out.println("7. Thoát");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:

                    System.out.print("Số phòng: ");
                    int rooms = sc.nextInt();

                    System.out.print("Số vé/phòng: ");
                    int tickets = sc.nextInt();

                    System.out.print("Số quầy: ");
                    int counters = sc.nextInt();

                    system.start(rooms, tickets, counters);
                    break;

                case 2:
                    system.stop();
                    break;

                case 5:
                    system.statistics();
                    break;

                case 6:
                    DeadlockDetector.detectDeadlock();
                    break;

                case 7:
                    System.out.println("Đang dừng hệ thống...");
                    System.exit(0);
            }
        }
    }
}
