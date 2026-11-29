import HabitMonthGrid from "./HabitMonthGrid";
import { usePinnedHabits } from "../../hooks/usePinnedHabits";

interface Props {
    userId: number;
    emptyText?: string;
}

export default function PinnedHabits({
                                         userId,
                                         emptyText = "No pinned habits yet.",
                                     }: Props) {
    const { data, loading, error } = usePinnedHabits(userId);

    if (loading) return <p className="text-sm text-gray-500">Loading habits…</p>;
    if (error) return <p className="text-sm text-red-600">{error}</p>;
    if (!data || data.habits.length === 0) {
        return <p className="text-sm text-gray-500">{emptyText}</p>;
    }

    const today = new Date().getDate();

    return (
        <div className="flex flex-col gap-4 rounded-2xl bg-white/80 p-4 shadow-sm">
            {data.habits.map((habit) => (
                <div key={habit.id} className="flex flex-col gap-2">
                    <h3 className="font-semibold text-gray-900">{habit.title}</h3>
                    <HabitMonthGrid
                        daysInMonth={data.daysInMonth}
                        checkedDays={habit.checkedDays}
                        today={today}
                    />
                </div>
            ))}
        </div>
    );
}