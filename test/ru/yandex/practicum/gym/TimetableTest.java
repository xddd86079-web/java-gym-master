
package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.*;

public class TimetableTest {

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        TrainingSession singleTrainingSession = new TrainingSession(
                group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        // Проверяем, что за понедельник вернулось одно занятие
        TreeMap<TimeOfDay, ArrayList<TrainingSession>> mondaySessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);

        Assertions.assertEquals(1, mondaySessions.size());
        Assertions.assertEquals(1,
                mondaySessions.get(new TimeOfDay(13, 0)).size());

        Assertions.assertEquals(singleTrainingSession,
                mondaySessions.get(new TimeOfDay(13, 0)).get(0));

        // Проверяем, что за вторник занятий нет
        TreeMap<TimeOfDay, ArrayList<TrainingSession>> tuesdaySessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);

        Assertions.assertTrue(tuesdaySessions.isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        Timetable timetable = new Timetable();

        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        Group groupAdult = new Group(
                "Акробатика для взрослых", Age.ADULT, 90);

        TrainingSession thursdayAdultTrainingSession = new TrainingSession(
                groupAdult, coach, DayOfWeek.THURSDAY, new TimeOfDay(20, 0));

        timetable.addNewTrainingSession(thursdayAdultTrainingSession);

        Group groupChild = new Group(
                "Акробатика для детей", Age.CHILD, 60);

        TrainingSession mondayChildTrainingSession = new TrainingSession(
                groupChild, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        TrainingSession thursdayChildTrainingSession = new TrainingSession(
                groupChild, coach, DayOfWeek.THURSDAY, new TimeOfDay(13, 0));

        TrainingSession saturdayChildTrainingSession = new TrainingSession(
                groupChild, coach, DayOfWeek.SATURDAY, new TimeOfDay(10, 0));

        timetable.addNewTrainingSession(mondayChildTrainingSession);
        timetable.addNewTrainingSession(thursdayChildTrainingSession);
        timetable.addNewTrainingSession(saturdayChildTrainingSession);

        // Проверяем понедельник
        TreeMap<TimeOfDay, ArrayList<TrainingSession>> mondaySessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);

        Assertions.assertEquals(1, mondaySessions.size());
        Assertions.assertEquals(mondayChildTrainingSession,
                mondaySessions.get(new TimeOfDay(13, 0)).get(0));

        // Проверяем четверг
        TreeMap<TimeOfDay, ArrayList<TrainingSession>> thursdaySessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.THURSDAY);

        Assertions.assertEquals(2, thursdaySessions.size());

        // Проверяем сортировку по времени
        Assertions.assertEquals(new TimeOfDay(13, 0),
                thursdaySessions.firstKey());

        Assertions.assertEquals(new TimeOfDay(20, 0),
                thursdaySessions.lastKey());

        Assertions.assertEquals(thursdayChildTrainingSession,
                thursdaySessions.get(new TimeOfDay(13, 0)).get(0));

        Assertions.assertEquals(thursdayAdultTrainingSession,
                thursdaySessions.get(new TimeOfDay(20, 0)).get(0));

        // Проверяем вторник
        TreeMap<TimeOfDay, ArrayList<TrainingSession>> tuesdaySessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY);

        Assertions.assertTrue(tuesdaySessions.isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика для детей", Age.CHILD, 60);
        Coach coach = new Coach("Васильев", "Николай", "Сергеевич");

        TrainingSession singleTrainingSession = new TrainingSession(
                group, coach, DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(singleTrainingSession);

        // Проверяем понедельник в 13:00
        ArrayList<TrainingSession> sessionsAt13 =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        Assertions.assertEquals(1, sessionsAt13.size());
        Assertions.assertEquals(singleTrainingSession, sessionsAt13.get(0));

        // Проверяем понедельник в 14:00
        ArrayList<TrainingSession> sessionsAt14 =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY, new TimeOfDay(14, 0));

        Assertions.assertTrue(sessionsAt14.isEmpty());

        // Проверяем день, в который нет занятий
        ArrayList<TrainingSession> sessionsOnTuesday =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.TUESDAY, new TimeOfDay(13, 0));

        Assertions.assertTrue(sessionsOnTuesday.isEmpty());
    }

    @Test
    void testGetCountByCoaches() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика", Age.CHILD, 60);

        Coach coach1 = new Coach("Иванов", "Иван", "Иванович");
        Coach coach2 = new Coach("Петров", "Пётр", "Петрович");

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach1, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach1, DayOfWeek.TUESDAY, new TimeOfDay(10, 0)));

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach2, DayOfWeek.WEDNESDAY, new TimeOfDay(10, 0)));

        Map<String, Integer> result = timetable.getCountByCoaches();

        Assertions.assertEquals(2,
                result.get("Иванов Иван Иванович"));

        Assertions.assertEquals(1,
                result.get("Петров Пётр Петрович"));
    }

    @Test
    void testGetCountByCoachesSortedDescending() {
        Timetable timetable = new Timetable();

        Group group = new Group("Акробатика", Age.CHILD, 60);

        Coach coach1 = new Coach("Иванов", "Иван", "Иванович");
        Coach coach2 = new Coach("Петров", "Пётр", "Петрович");

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach1, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach2, DayOfWeek.TUESDAY, new TimeOfDay(10, 0)));

        timetable.addNewTrainingSession(new TrainingSession(
                group, coach2, DayOfWeek.WEDNESDAY, new TimeOfDay(10, 0)));

        Map<String, Integer> result = timetable.getCountByCoaches();

        List<Map.Entry<String, Integer>> entries =
                new ArrayList<>(result.entrySet());

        Assertions.assertEquals(2, entries.size());

        Assertions.assertEquals("Петров Пётр Петрович",
                entries.get(0).getKey());

        Assertions.assertEquals(2, entries.get(0).getValue());

        Assertions.assertEquals("Иванов Иван Иванович",
                entries.get(1).getKey());

        Assertions.assertEquals(1, entries.get(1).getValue());
    }

    @Test
    void testGetCountByCoachesEmptyTimetable() {
        Timetable timetable = new Timetable();

        Map<String, Integer> result = timetable.getCountByCoaches();

        Assertions.assertTrue(result.isEmpty());
    }
}
