package ph.edu.todolist_clone.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

@Dao
public interface UserDao {

    @Insert
    void insert(User user);

    @Update
    void update(User user);

    @Query("SELECT * FROM user LIMIT 1")
    LiveData<User> getUser();

    @Query("UPDATE user SET exp = exp + :amount WHERE userID = :userID")
    void addExp(int userID, int amount);

    @Query("UPDATE user SET taskCompletedCount = taskCompletedCount + 1 WHERE userID = :userID")
    void incrementCompleted(int userID);

    @Query("UPDATE user SET lateTaskCount = lateTaskCount + 1 WHERE userID = :userID")
    void incrementLate(int userID);

    @Query("SELECT * FROM user LIMIT 1")
    User getUserSync(); // non-LiveData for background thread

    @Query("UPDATE user SET exp = MAX(0, exp + :amount), taskCompletedCount = taskCompletedCount + 1 WHERE userID = :userID")
    void addExpAndIncrementCompleted(int userID, int amount);

    @Query("UPDATE user SET exp = MAX(0, exp + :amount), lateTaskCount = lateTaskCount + 1 WHERE userID = :userID")
    void deductExpAndIncrementLate(int userID, int amount);

    @Query("UPDATE user SET pendingTasksCount = pendingTasksCount + 1 WHERE userID = :userID")
    void incrementPending(int userID);

    @Query("UPDATE user SET pendingTasksCount = MAX(0, pendingTasksCount - 1) WHERE userID = :userID")
    void decrementPending(int userID);
}