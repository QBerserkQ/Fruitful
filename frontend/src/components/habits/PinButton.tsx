interface PinButtonProps {
    pinned: boolean;
    position?: number | null;   // slot 1 or 2, shown when pinned
    canPin: boolean;
    onToggle: () => void;
}

export function PinButton({ pinned, position, canPin, onToggle }: PinButtonProps) {
    const title = pinned
        ? "Unpin from profile"
        : canPin
            ? "Pin to profile"
            : "Unpin another habit first (max 2)";

    return (
        <button
            type="button"
            onClick={onToggle}
            disabled={!pinned && !canPin}
            title={title}
            aria-pressed={pinned}
            className={`rounded-lg border px-3 py-1 text-sm font-medium transition disabled:cursor-not-allowed disabled:opacity-40 ${
                pinned
                    ? "border-green-600 bg-green-600 text-white hover:bg-green-700"
                    : "border-gray-300 bg-white text-gray-600 hover:border-gray-400 hover:bg-gray-50"
            }`}
        >
            {pinned ? `Pinned${position ? ` ${position}` : ""}` : "Pin"}
        </button>
    );
}