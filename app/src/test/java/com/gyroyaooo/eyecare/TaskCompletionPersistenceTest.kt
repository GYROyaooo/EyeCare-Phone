package com.gyroyaooo.eyecare

import com.gyroyaooo.eyecare.data.db.TaskCompletionEntity
import com.gyroyaooo.eyecare.ui.today.TodayTask
import com.gyroyaooo.eyecare.ui.today.TaskType
import org.junit.Assert.*
import org.junit.Test

class TaskCompletionPersistenceTest {

    @Test
    fun taskEntity_hasRequiredFields() {
        val entity = TaskCompletionEntity(
            id = "task-1",
            userId = "user-a",
            taskType = "checkbox",
            taskDescription = "Complete gaze exercise",
            completedAt = System.currentTimeMillis(),
            pointsEarned = 5
        )
        assertEquals("task-1", entity.id)
        assertEquals("user-a", entity.userId)
        assertEquals("checkbox", entity.taskType)
        assertEquals(5, entity.pointsEarned)
    }

    @Test
    fun taskEntity_createdAtIsSet() {
        val before = System.currentTimeMillis()
        val entity = TaskCompletionEntity(
            id = "t1", userId = "u1", taskType = "progress",
            taskDescription = "test", completedAt = System.currentTimeMillis()
        )
        assertTrue(entity.createdAt >= before)
    }

    @Test
    fun taskCompletion_isolationPerUser() {
        val userA = TaskCompletionEntity("a1", "user-a", "checkbox", "Task A", 1000L, 10)
        val userB = TaskCompletionEntity("b1", "user-b", "progress", "Task B", 2000L, 20)
        assertEquals("user-a", userA.userId)
        assertEquals("user-b", userB.userId)
        assertNotEquals(userA.id, userB.id)
    }

    @Test
    fun todayTask_hasCorrectType() {
        val task = TodayTask("1", "target", "Gaze", "Look away", target = 3, current = 1, type = TaskType.PROGRESS)
        assertEquals(TaskType.PROGRESS, task.type)
        assertTrue(task.current < task.target)
    }

    @Test
    fun todayTask_checkboxCompletion() {
        val task = TodayTask("check", "icon", "Drink water", type = TaskType.CHECKBOX)
        assertEquals(0, task.current)
        val completed = task.copy(current = task.current + 1)
        assertEquals(1, completed.current)
        assertEquals(1, completed.target)
    }

    @Test
    fun taskEntity_defaultPointsEarned() {
        val entity = TaskCompletionEntity(
            id = "t1", userId = "u1", taskType = "progress",
            taskDescription = "test", completedAt = System.currentTimeMillis()
        )
        assertEquals(0, entity.pointsEarned)
    }
}
