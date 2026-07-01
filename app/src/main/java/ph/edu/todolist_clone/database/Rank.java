package ph.edu.todolist_clone.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ranks")
public class Rank {

    @PrimaryKey(autoGenerate = true)
    public int rankID;
    public String rookie;        // 0 - 100
    public String disciplined;   // 101 - 200
    public String efficient;     // 201 - 300
    public String elite;         // 301 - 400
    public String focused;       // 401 - 500
    public String flowmaster;    // 501 - 600
    public String strategic;     // 601+
}