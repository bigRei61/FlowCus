package ph.edu.todolist_clone.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "task")
public class Task {
    @PrimaryKey(autoGenerate = true)
    public int taskID;
    public String task;
    public String deadline;
    public String category;
    public int priority;
    public int status;
    public boolean isLate;
    public String completedDate;
}
