interface Props {
    daysInMonth: number;
    checkedDays: number[];
    today?: number; // day number to highlight, optional
}

export default function HabitMonthGrid({ daysInMonth, checkedDays, today }: Props) {
    const checked = new Set(checkedDays);
    const allDays = Array.from({ length: daysInMonth }, (_, i) => i + 1);

    return (
        <div className="flex flex-wrap gap-1">
            {allDays.map((day) => (
                <div
                    key={day}
                    title={`Day ${day}`}
                    className={`h-4 w-4 rounded-sm ${
                        checked.has(day) ? "bg-green-500" : "bg-gray-300"
                    } ${day === today ? "ring-2 ring-gray-100" : ""}`}
                />
            ))}
        </div>
    );
}