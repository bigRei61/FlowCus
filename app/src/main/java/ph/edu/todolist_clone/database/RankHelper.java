package ph.edu.todolist_clone.database;

public class RankHelper {

    // Get rank name based on exp
    public static String getRank(int exp) {
        if (exp <= 100)       return "Disciplined";
        else if (exp <= 200)  return "Efficient";
        else if (exp <= 300)  return "Elite";
        else if (exp <= 400)  return "Flow Master";
        else if (exp <= 500)  return "Focused";
        else if (exp <= 600)  return "Rookie";
        else                  return "Strategic";
    }

    // Get EXP reward based on priority
    public static int getExpReward(int priority) {
        switch (priority) {
            case 3: return 20; // high
            case 2: return 10; // mid
            default: return 5; // low
        }
    }

    // Get EXP deduction based on priority
    public static int getExpDeduction(int priority) {
        switch (priority) {
            case 3: return -20; // high
            case 2: return -10; // mid
            default: return -5; // low
        }
    }
}