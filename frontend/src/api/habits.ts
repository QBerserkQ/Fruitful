import { authRequest } from "./client";
import type {Habit, CreateHabitRequest, UpdateHabitRequest, PinnedHabitsResponse} from "./types";
import { toLocalDateString } from "../utils/date";

export function apiGetHabits(date: string = toLocalDateString()) {
    return authRequest<Habit[]>(`/api/habits?today=${date}`);
}

export function apiCreateHabit(body: CreateHabitRequest) {
    return authRequest<Habit>("/api/habits", {
        method: "POST",
        body: JSON.stringify(body),
    });
}

export function apiUpdateHabit(
    id: number,
    body: UpdateHabitRequest,
    date: string = toLocalDateString()
) {
    return authRequest<Habit>(`/api/habits/${id}?today=${date}`, {
        method: "PATCH",
        body: JSON.stringify(body),
    });
}

export function apiArchiveHabit(id: number) {
    return authRequest<void>(`/api/habits/${id}`, { method: "DELETE" });
}

export function apiGetPinnedHabits(userId: number, month: string) {
    return authRequest<PinnedHabitsResponse>(
        `/api/users/${userId}/habits/pinned?month=${month}`
    );
}

export function apiPinHabit(habitId: number, position: 1 | 2 | null) {
    return authRequest<void>(`/api/habits/${habitId}/pin`, {
        method: 'PATCH',
        body: JSON.stringify({ position }),
    });
}

export function apiCheckIn(id: number, date: string = toLocalDateString()) {
    return authRequest<void>(`/api/habits/${id}/check-in/${date}`, { method: "PUT" });
}

export function apiUndoCheckIn(id: number, date: string = toLocalDateString()) {
    return authRequest<void>(`/api/habits/${id}/check-in/${date}`, { method: "DELETE" });
}