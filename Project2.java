import java.io.*;
import java.util.Random;
import java.util.Scanner;

public class Project2 {
    public static void makeFiles(int size) {
        Random rand = new Random();

        int W = 0;
        int numItems = 0;
        int[] weights = null;
        int[] values = null;

        try (FileWriter writer = new FileWriter("knapsack.csv")) {
            int n = 0;
            while (n < 30) {
                if (size == 1) {
                    // small
                    W = rand.nextInt(9) + 2;
                    numItems = rand.nextInt(6) + 3;
                    weights = new int[numItems];
                    values = new int[numItems];

                    for (int i = 0; i < numItems; i++) {
                        int weight = rand.nextInt(7) + 1;
                        weights[i] = weight;
                        int value = rand.nextInt(5) + 1;
                        values[i] = value;
                    }
                } else if (size == 2) {
                    // medium
                    W = rand.nextInt(30) + 11;
                    numItems = rand.nextInt(15) + 9;
                    weights = new int[numItems];
                    values = new int[numItems];

                    for (int i = 0; i < numItems; i++) {
                        int weight = rand.nextInt(20) + 1;
                        weights[i] = weight;
                        int value = rand.nextInt(10) + 1;
                        values[i] = value;
                    }
                } else if (size == 3) {
                    // large
                    W = rand.nextInt(60) + 31;
                    numItems = rand.nextInt(35) + 16;
                    weights = new int[numItems];
                    values = new int[numItems];

                    for (int i = 0; i < numItems; i++) {
                        int weight = rand.nextInt(25) + 1;
                        weights[i] = weight;
                        int value = rand.nextInt(20) + 1;
                        values[i] = value;
                    }
                } else {
                    System.out.println("Error in input");
                    return;
                }

                writer.write(W + "\n");

                for (int i = 0; i < numItems; i++) {
                    writer.write(String.format("%d, %d, \n", weights[i], values[i]));
                }

                writer.write("\n");
                n++;
            }
        } catch(IOException e){
            System.out.println("Error in writing file");
        }
    }

    // putting all the data into one array for computation
    public static int[][][] readFile(String fileName, int[] capacities){
        // number of items in each instance
        int[] itemCounts = new int[30];

        // first pass for capacity
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            int instance = 0;

            while (instance < 30) {
                do {
                    line = reader.readLine();
                    if (line == null) break;
                } while (line.trim().isEmpty());

                if (line == null) break;

                int count = 0;
                capacities[instance] = Integer.parseInt(line.trim());

                while ((line = reader.readLine()) != null  && !line.trim().isEmpty()) {
                    count ++;
                }
                itemCounts[instance] = count;
                instance++;
            }
        }
        catch (IOException e) {
            System.out.println("Error in first part");
        }

        int[][][] allItems = new int[30][][];
        for (int i = 0; i < 30; i++) {
            allItems[i] = new int[itemCounts[i]][2];
        }

        // second pass for weights and values
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            int instance = 0;

            while (instance < 30) {
                // Skip leading blank lines
                do {
                    line = reader.readLine();
                    if (line == null) break;
                }
                while (line.trim().isEmpty());
                    if (line == null) break;

                    capacities[instance] = Integer.parseInt(line.trim());
                    int itemIndex = 0;
                    while((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                        String[] parts = line.split(",");
                        if (parts.length < 2) {
                            continue;
                        }
                        try {
                            int weight = Integer.parseInt(parts[0].trim());
                           int value = Integer.parseInt(parts[1].trim());
                            if (itemIndex < allItems[instance].length) {
                                allItems[instance][itemIndex][0] = weight;
                                allItems[instance][itemIndex][1] = value;
                                itemIndex++;
                            }
                        }
                        catch (NumberFormatException e) {
                            // skips
                            continue;
                        }
                    }
                    instance++;
                }
            }
            catch (IOException e) {
                System.out.println("Error in second part");
            }
        return allItems;
    }

    // initialization of the starting matrix
   public static int[][] knapsackInitial(int numItems, int W) {
       int[][] sack = new int[numItems + 1][W + 1];

       for (int i = 0; i <= numItems; i++) {
           sack[i][0] = 0;
       }
       for (int j = 0; j <= W; j++) {
           sack[0][j] = 0;
       }
       for (int i = 1; i <= numItems; i++) {
           for (int j = 1; j <= W; j++) {
               sack[i][j] = -1;
           }
       }
       return sack;
   }

   // DP with memory
    public static int knapsackRecursive(int[][] sack, int i, int j, int[] weights, int[] values) {
        if (sack[i][j] == -1) {
            if (j < weights[i - 1]) {
                sack[i][j] = knapsackRecursive(sack, i - 1, j, weights, values);
            }
            else {
                int exclude = knapsackRecursive(sack,i - 1, j, weights, values);
                int include = values[i - 1] + knapsackRecursive(sack, i - 1, j - weights[i - 1], weights, values);
                if (include > exclude) {
                    sack[i][j] = include;
                }
                else {
                    sack[i][j] = exclude;
                }
            }
        }
        return sack[i][j];
    }

    // DP
    public static int knapsackNonRecursive(int[][] sack, int[] weights,int[] values, int numItems, int W) {
        for (int i = 1; i <= numItems; i++) {
            for (int j = 1; j <= W; j++) {
                if (weights[i - 1] > j) {
                    sack[i][j] = sack[i - 1][j];
                } else {
                    int exclude = sack[i - 1][j];
                    int include = values[i - 1] + sack[i - 1][j - weights[i - 1]];
                    if (include > exclude) {
                        sack[i][j] = include;
                    } else {
                        sack[i][j] = exclude;
                    }
                }
            }
        }
        return sack[numItems][W];
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter the size of knapsack. Small = 1, Medium = 2, Large = 3: ");
        int size = scanner.nextInt();

        makeFiles(size);

        int[] capacities = new int[30];
        int[][][] allItems = readFile("knapsack.csv", capacities);

        for (int instance = 0; instance < 30; instance++) {
            int W = capacities[instance];
            int numItems = allItems[instance].length;

            // getting the values for the first instance for the recursive algorithm
            int[] weights = new int[numItems];
            int[] values = new int[numItems];
            for (int i = 0; i < numItems; i++) {
                weights[i] = allItems[instance][i][0];
                values[i] = allItems[instance][i][1];
            }

/*          making sure it actually works
            System.out.printf("Instance %d: W=%d, numItems=%d%n", instance, W, numItems);
            for (int i = 0; i < numItems; i++) {
                System.out.printf("  Item %d: weight=%d, value=%d%n", i, weights[i], values[i]);
            }
*/
            // DP with memory
            int[][] sack = knapsackInitial(numItems, W);
            long start = System.nanoTime();
            int optimal = knapsackRecursive(sack, numItems, W, weights, values);
            double recurTime = (System.nanoTime() - start) / 1_000_000.0;

            System.out.printf("instance %d: [recursive] optimal value = %d, time = %.4f ms%n", instance, optimal, recurTime);

            // DP
            int[][] sackNonRecursive = knapsackInitial(numItems, W);
            long startNon = System.nanoTime();
            int optimalNon = knapsackNonRecursive(sackNonRecursive, weights, values, numItems, W);
            double timeNon = (System.nanoTime() - startNon) / 1_000_000.0;

            System.out.printf("instance %d: [non recursive] optimal value = %d, time = %.4f ms%n", instance, optimalNon, timeNon);

        }
    }

}