import { useCallback, useEffect, useState } from "react";
import { apiGetPinnedHabits } from "../api/habits";
import type { PinnedHabitsResponse } from "../api/types";
import { toLocalMonthString } from "../utils/date"; // adjust the path to where your date helper lives

export function usePinnedHabits(userId: number | undefined) {
    const [data, setData] = useState<PinnedHabitsResponse | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const load = useCallback(async () => {
        if (userId === undefined) return;
        try {
            setError(null);
            setData(await apiGetPinnedHabits(userId, toLocalMonthString()));
        } catch (e) {
            setError(e instanceof Error ? e.message : "Could not load pinned habits");
        } finally {
            setLoading(false);
        }
    }, [userId]);

    useEffect(() => {
        load();
    }, [load]);

    return { data, loading, error, reload: load };
}