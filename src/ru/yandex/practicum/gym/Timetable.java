package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private final Map<DayOfWeek, DaySchedule> timetable = new HashMap<>();

    private static class DaySchedule {
        private final Map<TimeOfDay, List<TrainingSession>> byTime = new HashMap<>();
        private final NavigableMap<TimeOfDay, List<TrainingSession>> sorted = new TreeMap<>();
    }

    public Map<String, Integer> getCountByCoaches() {
        Map<String, Integer> coachCounts = new HashMap<>();

        for (DaySchedule day : timetable.values()) {
            for (List<TrainingSession> sessions : day.byTime.values()) {
                for (TrainingSession session : sessions) {
                    String coachName = session.getCoach().getSurname() + " "
                            + session.getCoach().getName() + " "
                            + session.getCoach().getMiddleName();

                    coachCounts.put(coachName,
                            coachCounts.getOrDefault(coachName, 0) + 1);
                }
            }
        }

        List<Map.Entry<String, Integer>> entries =
                new ArrayList<>(coachCounts.entrySet());

        Collections.sort(entries, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> first,
                               Map.Entry<String, Integer> second) {
                return second.getValue().compareTo(first.getValue());
            }
        });

        Map<String, Integer> result = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : entries) {
            result.put(entry.getKey(), entry.getValue());
        }

        return result;
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek dayOfWeek = trainingSession.getDayOfWeek();
        TimeOfDay timeOfDay = trainingSession.getTimeOfDay();

        DaySchedule day = timetable.computeIfAbsent(dayOfWeek, key -> new DaySchedule());
        List<TrainingSession> sessions = day.byTime.get(timeOfDay);
        if (sessions == null) {
            sessions = new ArrayList<>();
            day.byTime.put(timeOfDay, sessions);
            day.sorted.put(timeOfDay, Collections.unmodifiableList(sessions));
        }
        sessions.add(trainingSession);
    }

    // Получение всех занятий за день в порядке времени начала.
    // Сложность O(1) в среднем: возвращаем представление без копирования.
    public NavigableMap<TimeOfDay, List<TrainingSession>> getTrainingSessionsForDay(
            DayOfWeek dayOfWeek) {
        DaySchedule day = timetable.get(dayOfWeek);
        if (day == null) {
            return Collections.emptyNavigableMap();
        }
        return Collections.unmodifiableNavigableMap(day.sorted);
    }

    // Получение занятий за конкретный день и время.
    // Сложность O(1) в среднем благодаря поиску в HashMap.
    public List<TrainingSession> getTrainingSessionsForDayAndTime(
            DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        DaySchedule day = timetable.get(dayOfWeek);
        if (day == null) {
            return Collections.emptyList();
        }
        List<TrainingSession> sessions = day.byTime.get(timeOfDay);
        return sessions == null ? Collections.emptyList() : Collections.unmodifiableList(sessions);
    }
}
