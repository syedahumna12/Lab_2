public class ThreadLifecycle {
    public static void main(String[] args) throws Exception {
        CalcThread calc = new CalcThread();
        LogThread log = new LogThread(calc);
        TickThread tick = new TickThread();

        System.out.println("Calc state before start: " + calc.getState());  // NEW

        calc.start();   // start: thread moves to RUNNABLE and run() begins
        tick.start();

        Thread.sleep(100);
        System.out.println("Calc state while running: " + calc.getState()); // TIMED_WAITING (it is sleeping)

        calc.join();    // join: main waits here until calc has finished
        System.out.println("Calc state after join: " + calc.getState());    // TERMINATED

        log.start();    // log starts only after calc is finished (dependency)
        log.join();

        tick.stopThread();  // stop: ask the tick thread to stop
        tick.join();
        System.out.println("All threads finished");
    }
}

// Thread 1: does a calculation (adds 1 to 5)
class CalcThread extends Thread {
    int result = 0;

    public void run() {
        for (int i = 1; i <= 5; i++) {
            result += i;
            System.out.println("Calc: added " + i + ", total = " + result);
            try { Thread.sleep(300); } catch (InterruptedException e) { }  // sleep: wait 300 ms
        }
        System.out.println("Calc: done");
    }
}

// Thread 2: logs the result, so it must run after CalcThread finishes
class LogThread extends Thread {
    CalcThread calc;

    LogThread(CalcThread calc) { this.calc = calc; }

    public void run() {
        System.out.println("Log: saving result " + calc.result);
    }
}

// Thread 3: keeps running until it is stopped with a flag
class TickThread extends Thread {
    volatile boolean running = true;

    public void run() {
        while (running) {
            System.out.println("Tick: running...");
            try { Thread.sleep(400); } catch (InterruptedException e) { }
        }
        System.out.println("Tick: stopped");
    }

    void stopThread() { running = false; }  // stop: sets the flag so the loop ends
}