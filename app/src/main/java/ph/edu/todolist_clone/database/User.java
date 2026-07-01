package ph.edu.todolist_clone.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int userID;
    public String userName;
    public int taskCompletedCount;
    public int pendingTasksCount;
    public int lateTaskCount;
    public int workCount;
    public int homeCount;
    public int personalCount;
    public int exp;
}