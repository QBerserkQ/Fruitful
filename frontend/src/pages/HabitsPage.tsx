import { useState } from "react";
import HabitForm from "../components/habits/HabitForm";
import HabitList from "../components/habits/HabitList";
import { useHabits } from "../hooks/useHabits";

export default function HabitsPage() {
    const {
        habits,
        loading,
        error,
        pendingIds,
        toggleCheckIn,
        createHabit,
        updateHabit,
        archiveHabit,
        reload,
    } = useHabits();

    const [creating, setCreating] = useState(false);
    const [editingId, setEditingId] = useState<number | null>(null);
    const [actionError, setActionError] = useState<string | null>(null);

    async function handleArchive(habit: { id: number; title: string }) {
        if (!window.confirm(`Archive "${habit.title}"?`)) return;
        try {
            setActionError(null);
            await archiveHabit(habit.id);
        } catch (e) {
            setActionError(e instanceof Error ? e.message : "Could not archive habit");
        }
    }

    return (
        <div className="flex flex-col gap-4">
            <div className="flex items-center justify-between">
                <h1 className="text-2xl font-bold">Habits</h1>
                {!creating && (
                    <button
                        type="button"
                        onClick={() => {
                            setEditingId(null);
                            setCreating(true);
                        }}
                        className="rounded-lg bg-green-500 px-4 py-2 text-sm font-medium text-white hover:bg-green-600"
                    >
                        New habit
                    </button>
                )}
            </div>

            {actionError && <p className="text-sm text-red-600">{actionError}</p>}

            {creating && (
                <HabitForm
                    submitLabel="Create"
                    onSubmit={async (values) => {
                        await createHabit({
                            title: values.title,
                            description: values.description || undefined,
                        });
                        setCreating(false);
                    }}
                    onCancel={() => setCreating(false)}
                />
            )}

            <HabitList
                habits={habits}
                loading={loading}
                error={error}
                pendingIds={pendingIds}
                editingId={editingId}
                onToggle={toggleCheckIn}
                onEdit={(h) => {
                    setCreating(false);
                    setEditingId(h.id);
                }}
                onCancelEdit={() => setEditingId(null)}
                onUpdate={async (id, values) => {
                    await updateHabit(id, values);
                    setEditingId(null);
                }}
                onArchive={handleArchive}
                onRetry={reload}
            />
        </div>
    );
}