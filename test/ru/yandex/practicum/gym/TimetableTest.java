package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

public class TimetableTest {

    private Group group;
    private Coach coach;

    @BeforeEach
    void setUp() {
        group = new Group("Акробатика", Age.CHILD, 60);
        coach = new Coach("Иванов", "Иван", "Иванович");
    }

    // ---------- ВСПОМОГАТЕЛЬНЫЙ МЕТОД ----------
    private Timetable createFilledTimetable() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group("Акробатика для взрослых", Age.ADULT, 90);
        Group groupChild = new Group("Акробатика для детей", Age.CHILD, 60);

        timetable.addNewTrainingSession(
                new TrainingSession(groupAdult, coach, DayOfWeek.THURSDAY, new TimeOfDay(20, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(groupChild, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(groupChild, coach, DayOfWeek.THURSDAY, new TimeOfDay(13, 0))
        );

        return timetable;
    }

    // ---------- РАЗБИТЫЕ ТЕСТЫ ----------

    @Test
    void testGetTrainingSessionsForDay_MondayCount() {
        Timetable timetable = createFilledTimetable();

        List<TrainingSession> monday =
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);

        Assertions.assertEquals(1, monday.size());
    }

    @Test
    void testGetTrainingSessionsForDay_ThursdaySorted() {
        Timetable timetable = createFilledTimetable();

        List<TrainingSession> thursday =
                timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);

        Assertions.assertEquals(2, thursday.size());
        Assertions.assertEquals(13, thursday.get(0).getTimeOfDay().getHours());
        Assertions.assertEquals(20, thursday.get(1).getTimeOfDay().getHours());
    }

    @Test
    void testGetTrainingSessionsForDay_EmptyDay() {
        Timetable timetable = createFilledTimetable();

        List<TrainingSession> tuesday =
                timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);

        Assertions.assertTrue(tuesday.isEmpty());
    }

    // ---------- ОСТАЛЬНЫЕ ТЕСТЫ ----------

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        TrainingSession session = new TrainingSession(
                group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0)
        );

        timetable.addNewTrainingSession(session);

        List<TrainingSession> sessionsAt13 =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY,
                        new TimeOfDay(13, 0)
                );

        Assertions.assertEquals(1, sessionsAt13.size());

        List<TrainingSession> sessionsAt14 =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY,
                        new TimeOfDay(14, 0)
                );

        Assertions.assertTrue(sessionsAt14.isEmpty());
    }

    @Test
    void testNoSessionsForDay() {
        Timetable timetable = new Timetable();

        List<TrainingSession> sessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.SUNDAY);

        Assertions.assertTrue(sessions.isEmpty());
    }

    @Test
    void testSessionsSortedByTime() {
        Timetable timetable = new Timetable();

        TrainingSession s1 = new TrainingSession(group, coach,
                DayOfWeek.TUESDAY, new TimeOfDay(18, 0));

        TrainingSession s2 = new TrainingSession(group, coach,
                DayOfWeek.TUESDAY, new TimeOfDay(10, 0));

        TrainingSession s3 = new TrainingSession(group, coach,
                DayOfWeek.TUESDAY, new TimeOfDay(14, 0));

        timetable.addNewTrainingSession(s1);
        timetable.addNewTrainingSession(s2);
        timetable.addNewTrainingSession(s3);

        List<TrainingSession> sessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);

        Assertions.assertEquals(10, sessions.get(0).getTimeOfDay().getHours());
        Assertions.assertEquals(14, sessions.get(1).getTimeOfDay().getHours());
        Assertions.assertEquals(18, sessions.get(2).getTimeOfDay().getHours());
    }

    @Test
    void testMultipleSessionsSameDayAndTime() {
        Timetable timetable = new Timetable();

        TrainingSession s1 = new TrainingSession(
                group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0)
        );

        TrainingSession s2 = new TrainingSession(
                group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0)
        );

        timetable.addNewTrainingSession(s1);
        timetable.addNewTrainingSession(s2);

        List<TrainingSession> sessions =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY,
                        new TimeOfDay(13, 0)
                );

        Assertions.assertEquals(2, sessions.size());
    }

    // ---------- ГРАНИЧНЫЙ СЛУЧАЙ ----------

    @Test
    void testDuplicateSessionsAreStored() {
        Timetable timetable = new Timetable();

        TrainingSession session = new TrainingSession(
                group, coach, DayOfWeek.MONDAY, new TimeOfDay(10, 0)
        );

        timetable.addNewTrainingSession(session);
        timetable.addNewTrainingSession(session);

        List<TrainingSession> sessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);

        Assertions.assertEquals(2, sessions.size());
    }

    // ---------- getCountByCoaches ----------

    @Test
    void testGetCountByCoaches_EmptyTimetable() {
        Timetable timetable = new Timetable();

        List<Map.Entry<Coach, Integer>> result = timetable.getCountByCoaches();

        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    void testGetCountByCoaches_SameTrainingCount_WithOrderCheck() {
        Timetable timetable = new Timetable();

        Coach coachA = new Coach("Иванов", "Пётр", "Сергеевич");
        Coach coachB = new Coach("Петров", "Иван", "Алексеевич");

        timetable.addNewTrainingSession(
                new TrainingSession(group, coachA, DayOfWeek.MONDAY, new TimeOfDay(10, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(group, coachB, DayOfWeek.TUESDAY, new TimeOfDay(11, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(group, coachA, DayOfWeek.WEDNESDAY, new TimeOfDay(12, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(group, coachB, DayOfWeek.THURSDAY, new TimeOfDay(13, 0))
        );

        List<Map.Entry<Coach, Integer>> result = timetable.getCountByCoaches();

        Assertions.assertEquals(2, result.get(0).getValue());
        Assertions.assertEquals(2, result.get(1).getValue());

        Assertions.assertTrue(
                result.get(0).getKey().equals(coachA) ||
                        result.get(0).getKey().equals(coachB)
        );
    }

    @Test
    void testGetCountByCoaches_DifferentCounts() {
        Timetable timetable = new Timetable();

        Coach coachA = new Coach("Иванов", "Пётр", "Сергеевич");
        Coach coachB = new Coach("Петров", "Иван", "Алексеевич");
        Coach coachC = new Coach("Сидоров", "Максим", "Владимирович");

        timetable.addNewTrainingSession(
                new TrainingSession(group, coachA, DayOfWeek.MONDAY, new TimeOfDay(10, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(group, coachA, DayOfWeek.TUESDAY, new TimeOfDay(11, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(group, coachA, DayOfWeek.WEDNESDAY, new TimeOfDay(12, 0))
        );

        timetable.addNewTrainingSession(
                new TrainingSession(group, coachB, DayOfWeek.THURSDAY, new TimeOfDay(13, 0))
        );

        timetable.addNewTrainingSession(
                new TrainingSession(group, coachC, DayOfWeek.FRIDAY, new TimeOfDay(14, 0))
        );
        timetable.addNewTrainingSession(
                new TrainingSession(group, coachC, DayOfWeek.SATURDAY, new TimeOfDay(15, 0))
        );

        List<Map.Entry<Coach, Integer>> result = timetable.getCountByCoaches();

        Assertions.assertEquals(3, result.get(0).getValue());
        Assertions.assertEquals(2, result.get(1).getValue());
        Assertions.assertEquals(1, result.get(2).getValue());
    }
}