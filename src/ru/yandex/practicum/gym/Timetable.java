package ru.yandex.practicum.gym;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Timetable {

    private final Map<DayOfWeek, DaySchedule> timetable = new HashMap<>();

    public Timetable() {
        for (DayOfWeek day : DayOfWeek.values()) {
            timetable.put(day, new DaySchedule());
        }
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DaySchedule day = timetable.get(trainingSession.getDayOfWeek());
        TimeOfDay time = trainingSession.getTimeOfDay();

        // в одно время могут заниматься несколько групп
        if (!day.byTime.containsKey(time)) {
            day.byTime.put(time, new ArrayList<>());
        }
        day.byTime.get(time).add(trainingSession);

        // собираем список на день в порядке времени, чтобы не сортировать его при каждом запросе
        day.sessions.clear();
        for (List<TrainingSession> sessions : day.byTime.values()) {
            day.sessions.addAll(sessions);
        }
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        return Collections.unmodifiableList(timetable.get(dayOfWeek).sessions);
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        DaySchedule day = timetable.get(dayOfWeek);
        List<TrainingSession> sessions = day.byTime.getOrDefault(timeOfDay, List.of());
        return Collections.unmodifiableList(sessions);
    }

    public Map<Coach, Integer> getCountByCoaches() {
        Map<Coach, Integer> counts = new HashMap<>();
        for (DaySchedule day : timetable.values()) {
            for (TrainingSession session : day.sessions) {
                Coach coach = session.getCoach();
                int count = counts.getOrDefault(coach, 0);
                counts.put(coach, count + 1);
            }
        }

        // сначала идут тренеры, у которых больше занятий за неделю
        List<Coach> coaches = new ArrayList<>(counts.keySet());
        coaches.sort((first, second) -> Integer.compare(counts.get(second), counts.get(first)));

        Map<Coach, Integer> result = new LinkedHashMap<>();
        for (Coach coach : coaches) {
            result.put(coach, counts.get(coach));
        }
        return result;
    }

    private static class DaySchedule {
        private final Map<TimeOfDay, List<TrainingSession>> byTime = new TreeMap<>();
        private final List<TrainingSession> sessions = new ArrayList<>();
    }
}
