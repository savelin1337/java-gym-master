package ru.yandex.practicum.gym;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static ru.yandex.practicum.gym.DayOfWeek.*;

public class TimetableTest {

    private final Timetable timetable = new Timetable();
    private final Group children = new Group("Акробатика для детей", Age.CHILD, 60);
    private final Group adults = new Group("Акробатика для взрослых", Age.ADULT, 90);
    private final Coach coach = new Coach("Васильев", "Николай", "Сергеевич");
    private final Coach secondCoach = new Coach("Измайлов", "Кирилл", "Викторович");

    @Test
    void testGetTrainingSessionsForDaySingleSession() {
        TrainingSession session = addSession(children, coach, MONDAY, 13, 0);

        assertEquals(List.of(session), timetable.getTrainingSessionsForDay(MONDAY));
        assertTrue(timetable.getTrainingSessionsForDay(TUESDAY).isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayMultipleSessions() {
        TrainingSession evening = addSession(adults, coach, THURSDAY, 20, 0);
        TrainingSession monday = addSession(children, coach, MONDAY, 13, 0);
        TrainingSession afternoon = addSession(children, coach, THURSDAY, 13, 0);
        addSession(children, coach, SATURDAY, 10, 0);

        assertEquals(List.of(monday), timetable.getTrainingSessionsForDay(MONDAY));
        assertEquals(List.of(afternoon, evening), timetable.getTrainingSessionsForDay(THURSDAY));
        assertTrue(timetable.getTrainingSessionsForDay(TUESDAY).isEmpty());
    }

    @Test
    void testGetTrainingSessionsForDayAndTime() {
        TrainingSession session = addSession(children, coach, MONDAY, 13, 0);

        TimeOfDay start = new TimeOfDay(13, 0);
        TimeOfDay later = new TimeOfDay(14, 0);
        assertEquals(List.of(session), timetable.getTrainingSessionsForDayAndTime(MONDAY, start));
        assertTrue(timetable.getTrainingSessionsForDayAndTime(MONDAY, later).isEmpty());
    }

    @Test
    void testSameTime() {
        TrainingSession first = addSession(children, coach, FRIDAY, 18, 30);
        TrainingSession second = addSession(adults, secondCoach, FRIDAY, 18, 30);

        List<TrainingSession> expected = List.of(first, second);
        TimeOfDay time = new TimeOfDay(18, 30);
        assertEquals(expected, timetable.getTrainingSessionsForDay(FRIDAY));
        assertEquals(expected, timetable.getTrainingSessionsForDayAndTime(FRIDAY, time));
    }

    @Test
    void testDifferentMinutes() {
        TrainingSession later = addSession(adults, secondCoach, SUNDAY, 12, 45);
        TrainingSession earlier = addSession(children, coach, SUNDAY, 12, 5);

        assertEquals(List.of(earlier, later), timetable.getTrainingSessionsForDay(SUNDAY));
        TimeOfDay time = new TimeOfDay(12, 5);
        assertEquals(List.of(earlier), timetable.getTrainingSessionsForDayAndTime(SUNDAY, time));
    }

    @Test
    void testSameTimeOnDifferentDays() {
        TrainingSession monday = addSession(children, coach, MONDAY, 9, 0);
        addSession(children, coach, TUESDAY, 9, 0);
        TimeOfDay time = new TimeOfDay(9, 0);

        assertEquals(List.of(monday), timetable.getTrainingSessionsForDayAndTime(MONDAY, time));
        assertTrue(timetable.getTrainingSessionsForDayAndTime(WEDNESDAY, time).isEmpty());
    }

    @Test
    void testCountByCoachesEmptyTimetable() {
        assertTrue(timetable.getCountByCoaches().isEmpty());
    }

    @Test
    void testCountByCoachesOrder() {
        Coach sameCoach = new Coach("Васильев", "Николай", "Сергеевич");
        addSession(adults, secondCoach, MONDAY, 10, 0);
        addSession(children, coach, MONDAY, 13, 0);
        addSession(adults, sameCoach, SUNDAY, 18, 0);

        Map<Coach, Integer> counts = timetable.getCountByCoaches();
        List<Coach> coaches = new ArrayList<>(counts.keySet());

        assertEquals(List.of(coach, secondCoach), coaches);
        assertEquals(2, counts.get(coach));
        assertEquals(1, counts.get(secondCoach));
    }

    @Test
    void testCoachesWithEqualCounts() {
        Coach namesake = new Coach("Васильев", "Николай", "Петрович");
        addSession(children, coach, WEDNESDAY, 17, 0);
        addSession(adults, namesake, WEDNESDAY, 17, 0);

        Map<Coach, Integer> counts = timetable.getCountByCoaches();

        assertEquals(2, counts.size());
        assertEquals(1, counts.get(coach));
        assertEquals(1, counts.get(namesake));
    }

    private TrainingSession addSession(Group group, Coach trainer, DayOfWeek day, int hours, int minutes) {
        TrainingSession session = new TrainingSession(group, trainer, day, new TimeOfDay(hours, minutes));
        timetable.addNewTrainingSession(session);
        return session;
    }
}
