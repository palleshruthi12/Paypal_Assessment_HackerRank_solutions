package org.example;

public class Q1_PlanetSystem_ProblemSolving {
    public static int getPlanetToDestroy(int[] planets) {
        int n = planets.length;

        long totalOdd = 0, totalEven = 0;

        for (int i = 0; i < n; i++) {
            if ((i + 1) % 2 == 1) {
                totalOdd = totalOdd +  planets[i];
            } else {
                totalEven = totalEven + planets[i];
            }
        }

        long prefixOdd = 0, prefixEven = 0;

        for (int i = 0; i < n; i++) {
            if ((i + 1) % 2 == 1) {
                totalOdd = totalOdd - planets[i];
            } else {
                totalEven = totalEven - planets[i];
            }

            long newOdd = prefixOdd + totalEven;
            long newEven = prefixEven + totalOdd;

            if (newOdd == newEven) {
                return i + 1;
            }

            if ((i + 1) % 2 == 1) {
                prefixOdd += planets[i];
            } else {
                prefixEven += planets[i];
            }
        }

        return -1;
    }

    public static void main(String[] args) {
        int[] planets = {2, 4, 6, 5, 4};
        System.out.println(getPlanetToDestroy(planets)); // Output: 4
    }
}
