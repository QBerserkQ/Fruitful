import type { Habit } from "../../api/types";
import HabitCard from "./HabitCard";
import HabitForm, { type HabitFormValues } from "./HabitForm.tsx";

interface Props {
    habits: Habit[];
    loading: boolean;
    error: string | null;
    pendingIds: Set<number>;
    editingId: number | null;
    canPin: boolean;                       // new
    onToggle: (habit: Habit) => void;
    onTogglePin: (habit: Habit) => void;   // new
    onEdit: (habit: Habit) => void;
    onCancelEdit: () => void;
    onUpdate: (id: number, values: HabitFormValues) => Promise<void>;
    onArchive: (habit: Habit) => void;
    onRetry: () => void;
}

export default function HabitList({
                                      habits,
                                      loading,
                                      error,
                                      pendingIds,
                                      editingId,
                                      canPin,
                                      onToggle,
                                      onTogglePin,
                                      onEdit,
                                      onCancelEdit,
                                      onUpdate,
                                      onArchive,
                                      onRetry,
                                  }: Props) {
    if (loading) {
        return <p className="text-gray-500">Loading habits…</p>;
    }

    return (
        <div className="flex flex-col gap-3">
            {error && (
                <div className="flex items-center justify-between rounded-xl bg-red-50 px-4 py-3 text-sm text-red-700">
                    <span>{error}</span>
                    <button type="button" onClick={onRetry} className="font-medium underline">
                        Retry
                    </button>
                </div>
            )}

            {habits.length === 0 && !error ? (
                <p className="text-gray-500">No habits yet. Create your first one!</p>
            ) : (
                habits.map((habit) =>
                    habit.id === editingId ? (
                        <HabitForm
                            key={habit.id}
                            initialValues={{
                                title: habit.title,
                                description: habit.description ?? "",
                            }}
                            submitLabel="Save"
                            onSubmit={(values) => onUpdate(habit.id, values)}
                            onCancel={onCancelEdit}
                        />
                    ) : (
                        <HabitCard
                            key={habit.id}
                            habit={habit}
                            pending={pendingIds.has(habit.id)}
                            canPin={canPin}
                            onToggle={onToggle}
                            onTogglePin={onTogglePin}
                            onEdit={onEdit}
                            onArchive={onArchive}
                        />
                    )
                )
            )}
        </div>
    );
}