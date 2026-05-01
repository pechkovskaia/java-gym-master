package ru.yandex.practicum.gym;

import java.util.*;
import java.util.stream.Collectors;


public class Timetable {

    private Map<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable;

    public Timetable() {
        this.timetable = new HashMap<>();
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek dayOfWeek = trainingSession.getDayOfWeek();
        TimeOfDay timeOfDay = trainingSession.getTimeOfDay();

        if (!timetable.containsKey(dayOfWeek)) {
            timetable.put(dayOfWeek, new TreeMap<>());
        }

        TreeMap<TimeOfDay, List<TrainingSession>> sessionsForDay = timetable.get(dayOfWeek);

        List<TrainingSession> sessionsAtTime = sessionsForDay.getOrDefault(timeOfDay, new ArrayList<>());
        sessionsAtTime.add(trainingSession);
        sessionsForDay.put(timeOfDay, sessionsAtTime);
    }


    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        TreeMap<TimeOfDay, List<TrainingSession>> sessionsForDay = timetable.get(dayOfWeek);
        if (sessionsForDay == null) {
            return new ArrayList<>();
        }

        List<TrainingSession> sortedSessions = new ArrayList<>();

        for (TimeOfDay time : sessionsForDay.navigableKeySet()) {
            sortedSessions.addAll(sessionsForDay.get(time));
        }

        return sortedSessions;
    }



    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        TreeMap<TimeOfDay, List<TrainingSession>> sessionsForDay = timetable.get(dayOfWeek);
        if (sessionsForDay == null) {
            return new ArrayList<>();
        } else {
            List<TrainingSession> sessionsAtTime = sessionsForDay.get(timeOfDay);
            if (sessionsAtTime == null) {
                return new ArrayList<>();
            } else {
                return sessionsAtTime;
            }
        }
    }

    public List<Map.Entry<Coach, Integer>> getCountByCoaches() {

        List<TrainingSession> allSessions = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            allSessions.addAll(getTrainingSessionsForDay(day));
        }

        Map<Coach, Integer> coachCountMap = new HashMap<>();
        for (TrainingSession session : allSessions) {
            Coach coach = session.getCoach();
            coachCountMap.put(coach, coachCountMap.getOrDefault(coach, 0) + 1);
        }

        return coachCountMap.entrySet().stream()
                .sorted(Map.Entry.<Coach, Integer>comparingByValue().reversed())
                .collect(Collectors.toList());
    }



}

