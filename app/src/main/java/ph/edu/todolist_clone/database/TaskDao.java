package ph.edu.todolist_clone.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TaskDao {

    @Insert
    void insert(Task task);

    @Update
    void update(Task task);

    @Delete
    void delete(Task task);

    @Query("SELECT * FROM task WHERE status != -1 ORDER BY status ASC")
    LiveData<List<Task>> getAllTasks();

    @Query("SELECT * FROM task WHERE status = 0")
    LiveData<List<Task>> getPendingTasks();

    @Query("SELECT * FROM task WHERE status = 1")
    LiveData<List<Task>> getCompletedTasks();

    @Query("SELECT * FROM task WHERE category = :category AND status != -1")
    LiveData<List<Task>> getTasksByCategory(String category);

    @Query("SELECT * FROM task WHERE isLate = 1")
    LiveData<List<Task>> getLateTasks();

    @Query("UPDATE task SET status = -1 WHERE taskID = :taskID")
    void softDelete(int taskID);

    @Query("UPDATE task SET status = :status WHERE taskID = :taskID")
    void updateStatus(int taskID, int status);

    @Query("UPDATE task SET status = :status, completedDate = :completedDate WHERE taskID = :taskID")
    void updateStatusWithDate(int taskID, int status, String completedDate);

    @Query("SELECT * FROM task WHERE (status = 0) OR (status = 1 AND completedDate = :today) ORDER BY status ASC, priority DESC")
    LiveData<List<Task>> getTasksForToday(String today);

    @Query("UPDATE task SET task = :task, deadline = :deadline, category = :category, priority = :priority WHERE taskID = :taskID")
    void updateTask(int taskID, String task, String deadline, String category, int priority);

    @Query("SELECT * FROM task WHERE deadline = :date AND status != -1 ORDER BY priority DESC")
    LiveData<List<Task>> getTasksByDate(String date);

    @Query("UPDATE task SET isLate = :isLate WHERE taskID = :taskID")
    void updateTaskIsLate(int taskID, boolean isLate);
}
