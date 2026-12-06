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
        NavigableMap<TimeOfDay, List<TrainingSession>> mondaySessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);

        Assertions.assertEquals(1, mondaySessions.size());
        Assertions.assertEquals(1,
                mondaySessions.get(new TimeOfDay(13, 0)).size());

        Assertions.assertEquals(singleTrainingSession,
                mondaySessions.get(new TimeOfDay(13, 0)).get(0));

        // Проверяем, что за вторник занятий нет
        NavigableMap<TimeOfDay, List<TrainingSession>> tuesdaySessions =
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
        NavigableMap<TimeOfDay, List<TrainingSession>> mondaySessions =
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);

        Assertions.assertEquals(1, mondaySessions.size());
        Assertions.assertEquals(mondayChildTrainingSession,
                mondaySessions.get(new TimeOfDay(13, 0)).get(0));

        // Проверяем четверг
        NavigableMap<TimeOfDay, List<TrainingSession>> thursdaySessions =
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
        NavigableMap<TimeOfDay, List<TrainingSession>> tuesdaySessions =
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
        List<TrainingSession> sessionsAt13 =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY, new TimeOfDay(13, 0));

        Assertions.assertEquals(1, sessionsAt13.size());
        Assertions.assertEquals(singleTrainingSession, sessionsAt13.get(0));

        // Проверяем понедельник в 14:00
        List<TrainingSession> sessionsAt14 =
                timetable.getTrainingSessionsForDayAndTime(
                        DayOfWeek.MONDAY, new TimeOfDay(14, 0));

        Assertions.assertTrue(sessionsAt14.isEmpty());

        // Проверяем день, в который нет занятий
        List<TrainingSession> sessionsOnTuesday =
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

    @Test
    void testGetTrainingSessionsWithSameStartTime() {
        Timetable timetable = new Timetable();
        Coach coach = new Coach("Иванов", "Иван", "Иванович");
        Group firstGroup = new Group("Акробатика", Age.CHILD, 60);
        Group secondGroup = new Group("Гимнастика", Age.ADULT, 90);
        TimeOfDay time = new TimeOfDay(13, 0);
        TrainingSession first = new TrainingSession(firstGroup, coach, DayOfWeek.MONDAY, time);
        TrainingSession second = new TrainingSession(secondGroup, coach, DayOfWeek.MONDAY,
                new TimeOfDay(13, 0));

        timetable.addNewTrainingSession(first);
        timetable.addNewTrainingSession(second);

        List<TrainingSession> expected = Arrays.asList(first, second);
        Assertions.assertEquals(expected,
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, time));
        Assertions.assertEquals(1, timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).size());
        Assertions.assertEquals(expected,
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).get(time));
    }

    @Test
    void testGetTrainingSessionsAtAdjacentMinutes() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика", Age.CHILD, 60);
        Coach coach = new Coach("Иванов", "Иван", "Иванович");
        TimeOfDay firstTime = new TimeOfDay(13, 0);
        TimeOfDay secondTime = new TimeOfDay(13, 1);
        TrainingSession first = new TrainingSession(group, coach, DayOfWeek.MONDAY, firstTime);
        TrainingSession second = new TrainingSession(group, coach, DayOfWeek.MONDAY, secondTime);

        timetable.addNewTrainingSession(second);
        timetable.addNewTrainingSession(first);

        Assertions.assertEquals(Collections.singletonList(first),
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 0)));
        Assertions.assertEquals(Collections.singletonList(second),
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(13, 1)));
        Assertions.assertEquals(Arrays.asList(firstTime, secondTime),
                new ArrayList<>(timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).keySet()));
    }

    @Test
    void testGetTrainingSessionsAtSameTimeOnDifferentDays() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика", Age.CHILD, 60);
        Coach coach = new Coach("Иванов", "Иван", "Иванович");
        TimeOfDay time = new TimeOfDay(13, 0);
        TrainingSession monday = new TrainingSession(group, coach, DayOfWeek.MONDAY, time);
        TrainingSession tuesday = new TrainingSession(group, coach, DayOfWeek.TUESDAY, time);

        timetable.addNewTrainingSession(monday);
        timetable.addNewTrainingSession(tuesday);

        Assertions.assertEquals(Collections.singletonList(monday),
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, time));
        Assertions.assertEquals(Collections.singletonList(tuesday),
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.TUESDAY, time));
        Assertions.assertEquals(Collections.singletonList(monday),
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY).get(time));
        Assertions.assertEquals(Collections.singletonList(tuesday),
                timetable.getTrainingSessionsForDay(DayOfWeek.TUESDAY).get(time));
    }

    @Test
    void testReturnedScheduleIsReadOnly() {
        Timetable timetable = new Timetable();
        Group group = new Group("Акробатика", Age.CHILD, 60);
        Coach coach = new Coach("Иванов", "Иван", "Иванович");
        TimeOfDay time = new TimeOfDay(13, 0);
        TrainingSession session = new TrainingSession(group, coach, DayOfWeek.MONDAY, time);
        timetable.addNewTrainingSession(session);

        NavigableMap<TimeOfDay, List<TrainingSession>> day =
                timetable.getTrainingSessionsForDay(DayOfWeek.MONDAY);
        List<TrainingSession> sessions =
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, time);

        Assertions.assertThrows(UnsupportedOperationException.class, day::clear);
        Assertions.assertThrows(UnsupportedOperationException.class, () -> day.get(time).clear());
        Assertions.assertThrows(UnsupportedOperationException.class, sessions::clear);
        Assertions.assertEquals(Collections.singletonList(session), sessions);
        Assertions.assertEquals(Collections.singletonList(session),
                timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, time));
        Assertions.assertEquals(Collections.singletonMap("Иванов Иван Иванович", 1),
                timetable.getCountByCoaches());
    }
}
