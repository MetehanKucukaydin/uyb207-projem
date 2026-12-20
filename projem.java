import java.util.*;

public class projem {

    static class Process {
        String pid;
        int arrivalTime;
        int burstTime;
        int remainingTime;
        int completionTime;
        int waitingTime;
        int turnaroundTime;

        Process(String pid, int arrivalTime, int burstTime) {
            this.pid = pid;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.remainingTime = burstTime;
        }
    }

    public static void main(String[] args) {
        List<Process> fcfsList = List.of(
                new Process("P1", 0, 5),
                new Process("P2", 1, 3),
                new Process("P3", 2, 8),
                new Process("P4", 3, 6)
        );

        List<Process> rrList = List.of(
                new Process("P1", 0, 5),
                new Process("P2", 1, 3),
                new Process("P3", 2, 8),
                new Process("P4", 3, 6)
        );

        runFCFS(copyProcesses(fcfsList));
        System.out.println();
        runRoundRobin(copyProcesses(rrList), 2);
    }

    private static List<Process> copyProcesses(List<Process> source) {
        List<Process> copy = new ArrayList<>();
        for (Process p : source) {
            copy.add(new Process(p.pid, p.arrivalTime, p.burstTime));
        }
        return copy;
    }

    private static void runFCFS(List<Process> processes) {
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));
        int currentTime = 0;
        StringBuilder gantt = new StringBuilder();

        for (Process p : processes) {
            if (currentTime < p.arrivalTime) {
                currentTime = p.arrivalTime;
            }
            gantt.append("[").append(currentTime).append(" ").append(p.pid).append(" ");
            currentTime += p.burstTime;
            gantt.append(currentTime).append("] ");

            p.completionTime = currentTime;
            p.turnaroundTime = p.completionTime - p.arrivalTime;
            p.waitingTime = p.turnaroundTime - p.burstTime;
        }

        printResults("=== FCFS (First-Come, First-Served) ===", gantt.toString(), processes);
    }

    private static void runRoundRobin(List<Process> processes, int quantum) {
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));
        Queue<Process> queue = new LinkedList<>();
        int index = 0;
        int currentTime = 0;
        int completed = 0;
        StringBuilder gantt = new StringBuilder();

        while (completed < processes.size()) {
            while (index < processes.size() && processes.get(index).arrivalTime <= currentTime) {
                queue.add(processes.get(index));
                index++;
            }

            if (queue.isEmpty()) {
                currentTime = processes.get(index).arrivalTime;
                continue;
            }

            Process current = queue.poll();
            int execTime = Math.min(quantum, current.remainingTime);

            gantt.append("[").append(currentTime).append(" ").append(current.pid).append(" ");
            currentTime += execTime;
            current.remainingTime -= execTime;
            gantt.append(currentTime).append("] ");

            while (index < processes.size() && processes.get(index).arrivalTime <= currentTime) {
                queue.add(processes.get(index));
                index++;
            }

            if (current.remainingTime > 0) {
                queue.add(current);
            } else {
                current.completionTime = currentTime;
                current.turnaroundTime = current.completionTime - current.arrivalTime;
                current.waitingTime = current.turnaroundTime - current.burstTime;
                completed++;
            }
        }

        printResults("=== Round Robin (Quantum = " + quantum + ") ===", gantt.toString(), processes);
    }

    private static void printResults(String title, String gantt, List<Process> processes) {
        System.out.println(title);
        System.out.println("Gantt: " + gantt.trim());
        System.out.printf("%-4s %-7s %-7s %-7s %-7s %-7s%n", "PID", "AT", "BT", "CT", "TAT", "WT");

        double avgTat = 0;
        double avgWt = 0;
        for (Process p : processes) {
            System.out.printf("%-4s %-7d %-7d %-7d %-7d %-7d%n",
                    p.pid, p.arrivalTime, p.burstTime, p.completionTime, p.turnaroundTime, p.waitingTime);
            avgTat += p.turnaroundTime;
            avgWt += p.waitingTime;
        }
        System.out.printf("Ortalama TAT: %.2f | Ortalama WT: %.2f%n",
                avgTat / processes.size(), avgWt / processes.size());
    }
}
