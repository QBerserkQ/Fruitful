import type { Habit } from "../../api/types";
import { PinButton } from "./PinButton";

interface Props {
    habit: Habit;
    pending: boolean;
    canPin: boolean;                       // new
    onToggle: (habit: Habit) => void;
    onTogglePin: (habit: Habit) => void;   // new
    onEdit: (habit: Habit) => void;
    onArchive: (habit: Habit) => void;
}

function days(n: number) {
    return `${n} ${n === 1 ? "day" : "days"}`;
}

export default function HabitCard({
                                      habit,
                                      pending,
                                      canPin,
                                      onToggle,
                                      onTogglePin,
                                      onEdit,
                                      onArchive,
                                  }: Props) {
    return (
        <div className="flex items-center gap-4 rounded-2xl bg-white/80 p-4 shadow-sm">
            <button
                type="button"
                aria-pressed={habit.checkedInToday}
                aria-label={habit.checkedInToday ? "Undo check-in" : "Check in"}
                disabled={pending}
                onClick={() => onToggle(habit)}
                className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-full border-2 text-xl transition disabled:opacity-50 ${
                    habit.checkedInToday
                        ? "border-green-500 bg-green-500 text-white"
                        : "border-gray-300 bg-white text-transparent hover:border-green-400"
                }`}
            >
                ✓
            </button>

            <div className="min-w-0 flex-1">
                <h3 className="truncate font-semibold text-gray-900">{habit.title}</h3>
                {habit.description && (
                    <p className="truncate text-sm text-gray-500">{habit.description}</p>
                )}
                <p className="mt-1 text-sm text-gray-600">
                    🔥 {days(habit.currentStreak)}
                    <span className="ml-3 text-gray-400">Best: {days(habit.longestStreak)}</span>
                </p>
            </div>

            <div className="flex shrink-0 items-center gap-1">
                <PinButton
                    pinned={habit.pinPosition != null}
                    position={habit.pinPosition}
                    canPin={canPin}
                    onToggle={() => onTogglePin(habit)}
                />
                <button
                    type="button"
                    aria-label="Edit habit"
                    onClick={() => onEdit(habit)}
                    className="rounded-lg px-2 py-1 text-sm text-gray-400 hover:bg-gray-100 hover:text-gray-700"
                >
                    Edit
                </button>
                <button
                    type="button"
                    aria-label="Archive habit"
                    onClick={() => onArchive(habit)}
                    className="rounded-lg px-2 py-1 text-sm text-gray-400 hover:bg-gray-100 hover:text-red-500"
                >
                    Archive
                </button>
            </div>
        </div>
    );
}