import { useCallback, useEffect, useState } from "react";
import {
    apiArchiveHabit,
    apiCheckIn,
    apiCreateHabit,
    apiGetHabits,
    apiUndoCheckIn,
    apiUpdateHabit,
} from "../api/habits";
import type { CreateHabitRequest, Habit, UpdateHabitRequest } from "../api/types";

function getMessage(e: unknown): string {
    return e instanceof Error ? e.message : "Something went wrong";
}

export function useHabits() {
    const [habits, setHabits] = useState<Habit[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [pendingIds, setPendingIds] = useState<Set<number>>(new Set());

    const load = useCallback(async () => {
        try {
            setError(null);
            setHabits(await apiGetHabits());
        } catch (e) {
            setError(getMessage(e));
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        load();
    }, [load]);

    const toggleCheckIn = useCallback(
        async (habit: Habit) => {
            if (pendingIds.has(habit.id)) return;

            setPendingIds((prev) => new Set(prev).add(habit.id));
            // optimistic flip
            setHabits((prev) =>
                prev.map((h) =>
                    h.id === habit.id ? { ...h, checkedInToday: !h.checkedInToday } : h
                )
            );

            try {
                if (habit.checkedInToday) {
                    await apiUndoCheckIn(habit.id);
                } else {
                    await apiCheckIn(habit.id);
                }
                await load(); // real streaks from the server
            } catch (e) {
                setError(getMessage(e));
                await load(); // roll back to the real state
            } finally {
                setPendingIds((prev) => {
                    const next = new Set(prev);
                    next.delete(habit.id);
                    return next;
                });
            }
        },
        [pendingIds, load]
    );

    // create/update/archive let errors propagate, so the form can show them
    const createHabit = useCallback(async (body: CreateHabitRequest) => {
        const created = await apiCreateHabit(body);
        setHabits((prev) => [...prev, created]);
        return created;
    }, []);

    const updateHabit = useCallback(async (id: number, body: UpdateHabitRequest) => {
        const updated = await apiUpdateHabit(id, body);
        setHabits((prev) => prev.map((h) => (h.id === id ? updated : h)));
        return updated;
    }, []);

    const archiveHabit = useCallback(async (id: number) => {
        await apiArchiveHabit(id);
        setHabits((prev) => prev.filter((h) => h.id !== id));
    }, []);

    return {
        habits,
        loading,
        error,
        pendingIds,
        toggleCheckIn,
        createHabit,
        updateHabit,
        archiveHabit,
        reload: load,
    };
}