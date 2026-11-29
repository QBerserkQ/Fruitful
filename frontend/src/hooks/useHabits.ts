import { useCallback, useEffect, useState } from "react";
import {
    apiArchiveHabit,
    apiCheckIn,
    apiCreateHabit,
    apiGetHabits,
    apiPinHabit,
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

    // pin if the habit is not pinned (takes a free slot), unpin if it is.
    // Errors propagate so the page can show them.
    const togglePin = useCallback(
        async (habit: Habit) => {
            if (pendingIds.has(habit.id)) return;

            let position: 1 | 2 | null = null;
            if (habit.pinPosition == null) {
                const taken = habits.map((h) => h.pinPosition);
                const freeSlot = ([1, 2] as const).find((s) => !taken.includes(s));
                if (!freeSlot) return; // both slots are taken
                position = freeSlot;
            }

            setPendingIds((prev) => new Set(prev).add(habit.id));
            try {
                await apiPinHabit(habit.id, position);
                await load();
            } finally {
                setPendingIds((prev) => {
                    const next = new Set(prev);
                    next.delete(habit.id);
                    return next;
                });
            }
        },
        [habits, pendingIds, load]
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
        togglePin,
        createHabit,
        updateHabit,
        archiveHabit,
        reload: load,
    };
}