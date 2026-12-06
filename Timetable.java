
package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    private final Map<DayOfWeek, TreeMap<TimeOfDay, ArrayList<TrainingSession>>> timetable =
            new HashMap<>();

    public Map<String, Integer> getCountByCoaches() {
        Map<String, Integer> coachCounts = new HashMap<>();

        for (TreeMap<TimeOfDay, ArrayList<TrainingSession>> sessionsByTime
                : timetable.values()) {
            for (ArrayList<TrainingSession> sessions : sessionsByTime.values()) {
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

        timetable.putIfAbsent(dayOfWeek, new TreeMap<>());

        TreeMap<TimeOfDay, ArrayList<TrainingSession>> sessions =
                timetable.get(dayOfWeek);

        sessions.putIfAbsent(timeOfDay, new ArrayList<>());
        sessions.get(timeOfDay).add(trainingSession);
    }

    // Получение всех занятий за день
    // Сложность O(1) в среднем
    public TreeMap<TimeOfDay, ArrayList<TrainingSession>> getTrainingSessionsForDay(
            DayOfWeek dayOfWeek) {
        return timetable.getOrDefault(dayOfWeek, new TreeMap<>());
    }

    // Получение занятий за конкретный день и время
    // Сложность O(log n) из-за TreeMap
    public ArrayList<TrainingSession> getTrainingSessionsForDayAndTime(
            DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {

        TreeMap<TimeOfDay, ArrayList<TrainingSession>> sessions =
                timetable.get(dayOfWeek);

        if (sessions == null) {
            return new ArrayList<>();
        }

        return sessions.getOrDefault(timeOfDay, new ArrayList<>());
    }
}
