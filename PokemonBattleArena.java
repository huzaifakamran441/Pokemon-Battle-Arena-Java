import java.io.*;
import java.util.Scanner;

public class PokemonBattleArena {
    static Scanner sc = new Scanner(System.in);

    static String[] names = {
        "Pikachu", "Charizard", "Blastoise", "Venusaur",
        "Gengar", "Snorlax", "Lucario", "Greninja"
    };
    static int[][] stats = {
        {100, 25, 10},
        {120, 30, 12},
        {130, 25, 15},
        {125, 27, 13},
        {90, 35, 8},
        {150, 20, 20},
        {110, 32, 12},
        {105, 33, 10}
    };

    static String player = "";
    static int score = 0;
    static int wins = 0;
    static int losses = 0;
    static int escapes = 0;

    static int nextEnemyIndex = 0;
    static int enemyTurnCounter = 0;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("     WELCOME TO POKEMON BATTLE ARENA");
        System.out.println("=========================================");

        switchUser();

        int ch;
        do {
            showMenu();
            ch = getNum();

            if (ch == 1) {
                startBattle();
            } else if (ch == 2) {
                showPokemon();
            } else if (ch == 3) {
                showStats();
            } else if (ch == 4) {
                showHistory();
            } else if (ch == 5) {
                showLeaderboard();
            } else if (ch == 6) {
                switchUser();
            } else if (ch == 7) {
                syncPlayerToFile();
                System.out.println("Progress saved. Thanks for playing, " + player + "!");
            } else {
                System.out.println("Wrong option, try again.");
            }
        } while (ch != 7);

        sc.close();
    }

    static void showMenu() {
        System.out.println("\n--- Active Player: " + player + " (Score: " + score + ") ---");
        System.out.println("1. Start Battle");
        System.out.println("2. View Pokemon");
        System.out.println("3. My Match Records & Stats");
        System.out.println("4. Battle History");
        System.out.println("5. Leaderboard");
        System.out.println("6. Switch / Add Player");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    static int getNum() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    static void switchUser() {
        while (true) {
            System.out.print("\nEnter player name: ");
            String entered = sc.nextLine().trim().replace(",", " ");
            if (entered.isEmpty()) {
                System.out.println("Player name cannot be empty.");
                continue;
            }
            player = entered;
            loadPlayerProfile(player);
            System.out.println("Active trainer set to: " + player);
            break;
        }
    }

    static void loadPlayerProfile(String targetName) {
        score = 0;
        wins = 0;
        losses = 0;
        escapes = 0;

        File f = new File("players.txt");
        if (!f.exists()) {
            return;
        }

        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 4 && d[0].equalsIgnoreCase(targetName)) {
                    player = d[0];
                    score = Integer.parseInt(d[1]);
                    wins = Integer.parseInt(d[2]);
                    losses = Integer.parseInt(d[3]);
                    if (d.length >= 5) {
                        escapes = Integer.parseInt(d[4]);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not load existing player profile.");
        }
    }

    static void syncPlayerToFile() {
        try (PrintWriter s = new PrintWriter(new FileWriter("players.txt", true))) {
            s.println(player + "," + score + "," + wins + "," + losses + "," + escapes);
        } catch (IOException e) {
            System.out.println("Could not save player record.");
        }
    }

    static void showPokemon() {
        System.out.println("\n--- Pokemon List ---");
        for (int i = 0; i < names.length; i++) {
            System.out.println(
                (i + 1) + ". " + names[i] +
                " | Max HP: " + stats[i][0] +
                " | ATK: " + stats[i][1] +
                " | DEF: " + stats[i][2]
            );
        }
    }

    static int selectPokemon() {
        showPokemon();
        int c;
        do {
            System.out.print("Select your Pokemon (1-" + names.length + "): ");
            c = getNum();
            if (c < 1 || c > names.length) {
                System.out.println("Invalid choice. Pick between 1 and " + names.length + ".");
            }
        } while (c < 1 || c > names.length);
        return c - 1;
    }

    static void startBattle() {
        int p = selectPokemon();
        int e = nextEnemyIndex % names.length;
        nextEnemyIndex++;
        if (e == p) {
            e = nextEnemyIndex % names.length;
            nextEnemyIndex++;
        }

        System.out.println("\nBattle Start: " + names[p] + " vs " + names[e] + "!");
        battle(p, e);
    }

    static void battle(int p, int e) {
        int maxPHP = stats[p][0];
        int pHP = maxPHP;
        int eHP = stats[e][0];
        boolean def = false;
        int specialCharges = 2;
        int healsLeft = 2;
        String res = "LOSS";

        while (pHP > 0 && eHP > 0) {
            System.out.println("\nYour " + names[p] + " HP: " + pHP + "/" + maxPHP +
                               " | Enemy " + names[e] + " HP: " + eHP +
                               " | Special Left: " + specialCharges +
                               " | Heals Left: " + healsLeft);
            System.out.println("1. Quick Strike (Fast & Reliable)");
            System.out.println("2. Heavy Special (High Damage, limited uses)");
            System.out.println("3. Defend (Halves incoming damage)");
            System.out.println("4. Recover / Heal (+25 HP)");
            System.out.println("5. Run Away");
            System.out.print("Choose your move: ");
            int move = getNum();

            if (move == 1) {
                int variance = (enemyTurnCounter % 3) - 1;
                int dmg = stats[p][1] - (stats[e][2] / 2) + variance;
                if (dmg < 5) dmg = 5;
                eHP -= dmg;
                if (eHP < 0) eHP = 0;
                def = false;
                System.out.println(names[p] + " used Quick Strike and dealt " + dmg + " damage!");
            } else if (move == 2) {
                if (specialCharges <= 0) {
                    System.out.println("No Heavy Special charges left! Choose another move.");
                    continue;
                }
                specialCharges--;
                int dmg = (int) (stats[p][1] * 1.8) - (stats[e][2] / 2);
                if (dmg < 12) dmg = 12;
                eHP -= dmg;
                if (eHP < 0) eHP = 0;
                def = false;
                System.out.println(names[p] + " unleashed Heavy Special for " + dmg + " damage!");
            } else if (move == 3) {
                def = true;
                System.out.println(names[p] + " took a defensive stance! Incoming damage will be reduced.");
            } else if (move == 4) {
                if (healsLeft <= 0) {
                    System.out.println("No heals left in this battle! Choose another move.");
                    continue;
                }
                healsLeft--;
                int before = pHP;
                pHP += 25;
                if (pHP > maxPHP) pHP = maxPHP;
                def = false;
                System.out.println(names[p] + " recovered " + (pHP - before) + " HP!");
            } else if (move == 5) {
                escapes++;
                saveData(names[p], names[e], "ESCAPED");
                System.out.println("You ran away safely from the battle.");
                return;
            } else {
                System.out.println("Wrong option, try again.");
                continue;
            }

            if (eHP <= 0) {
                break;
            }

            int enemyPattern = enemyTurnCounter % 4;
            enemyTurnCounter++;
            int cpuDmg = 0;

            if (enemyPattern == 0 || enemyPattern == 1) {
                cpuDmg = stats[e][1] - (stats[p][2] / 2);
                if (cpuDmg < 5) cpuDmg = 5;
                System.out.println("Enemy " + names[e] + " used Quick Strike!");
            } else if (enemyPattern == 2) {
                cpuDmg = (int) (stats[e][1] * 1.6) - (stats[p][2] / 2);
                if (cpuDmg < 9) cpuDmg = 9;
                System.out.println("Enemy " + names[e] + " used Heavy Special!");
            } else {
                int eHeal = 10;
                eHP += eHeal;
                if (eHP > stats[e][0]) eHP = stats[e][0];
                System.out.println("Enemy " + names[e] + " restored " + eHeal + " HP!");
                def = false;
                continue;
            }

            if (def) {
                cpuDmg = cpuDmg / 2;
                System.out.println("Your defense softened the blow!");
            }
            pHP -= cpuDmg;
            if (pHP < 0) pHP = 0;
            def = false;
            System.out.println("Enemy " + names[e] + " hit you for " + cpuDmg + " damage!");
        }

        if (pHP > 0) {
            res = "WIN";
            wins++;
            score += 100;
            System.out.println("\nVictory! You won the match and earned +100 points!");
        } else {
            losses++;
            System.out.println("\nYour " + names[p] + " fainted. You lost this match.");
            System.out.println("Better luck next time! Keep training and try a different strategy.");
        }

        saveData(names[p], names[e], res);
    }

    static void saveData(String pName, String eName, String res) {
        try (PrintWriter h = new PrintWriter(new FileWriter("battleHistory.txt", true))) {
            h.println(player + "," + pName + "," + eName + "," + res + "," + score);
        } catch (IOException e) {
            System.out.println("Could not save battle history.");
        }
        syncPlayerToFile();
    }

    static void showHistory() {
        File f = new File("battleHistory.txt");
        if (!f.exists()) {
            System.out.println("No battle history found yet.");
            return;
        }

        System.out.println("\n--- Battle History for " + player + " ---");
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            boolean found = false;
            int matchNum = 0;

            while ((line = r.readLine()) != null) {
                String[] d = line.split(",");
                if (d.length >= 5 && d[0].equalsIgnoreCase(player)) {
                    matchNum++;
                    System.out.println(
                        matchNum + ". " + d[1] + " vs " + d[2] +
                        " -> " + d[3] + " (Score after match: " + d[4] + ")"
                    );
                    found = true;
                }
            }

            if (!found) {
                System.out.println("No matches recorded yet for " + player + ".");
            }
        } catch (IOException e) {
            System.out.println("Could not read battle history.");
        }
    }

    static void showStats() {
        int decidedMatches = wins + losses;
        int totalMatches = decidedMatches + escapes;
        double rate = 0.0;
        if (decidedMatches > 0) {
            rate = (wins * 100.0) / decidedMatches;
        }

        System.out.println("\n--- Match Records & Stats: " + player + " ---");
        System.out.println("Total Matches Played : " + totalMatches);
        System.out.println("Matches Won          : " + wins);
        System.out.println("Matches Lost         : " + losses);
        System.out.println("Matches Escaped      : " + escapes);
        System.out.println("Current Score        : " + score);
        System.out.printf("Win Rate (W/L)       : %.1f%%%n", rate);

        if (losses > wins && decidedMatches > 0) {
            System.out.println("Note: Better luck next time! Try mixing Heal and Defend when your HP gets low.");
        } else if (wins > 0) {
            System.out.println("Note: Great job, " + player + "! Keep pushing up the leaderboard.");
        }
    }

    static void showLeaderboard() {
        String[] pNames = new String[500];
        int[] pScores = new int[500];
        int n = 0;

        File f = new File("players.txt");
        if (!f.exists()) {
            System.out.println("No scores recorded yet.");
            return;
        }

        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null && n < 500) {
                String[] d = line.split(",");
                if (d.length < 2) {
                    continue;
                }
                String namePart = d[0].trim();
                int scorePart = Integer.parseInt(d[1].trim());

                int existingIdx = -1;
                for (int i = 0; i < n; i++) {
                    if (pNames[i].equalsIgnoreCase(namePart)) {
                        existingIdx = i;
                        break;
                    }
                }
                if (existingIdx != -1) {
                    pScores[existingIdx] = scorePart;
                } else {
                    pNames[n] = namePart;
                    pScores[n] = scorePart;
                    n++;
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read leaderboard.");
            return;
        }

        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (pScores[j] < pScores[j + 1]) {
                    int ts = pScores[j];
                    pScores[j] = pScores[j + 1];
                    pScores[j + 1] = ts;

                    String tn = pNames[j];
                    pNames[j] = pNames[j + 1];
                    pNames[j + 1] = tn;
                }
            }
        }

        System.out.println("\n--- Leaderboard ---");
        for (int i = 0; i < n; i++) {
            System.out.println((i + 1) + ". " + pNames[i] + " - " + pScores[i] + " pts");
        }
    }
}