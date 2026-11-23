import { useState } from "react";

export interface HabitFormValues {
    title: string;
    description: string;
}

interface Props {
    initialValues?: HabitFormValues;
    submitLabel: string;
    onSubmit: (values: HabitFormValues) => Promise<void>;
    onCancel: () => void;
}

export default function HabitForm({
                                      initialValues,
                                      submitLabel,
                                      onSubmit,
                                      onCancel,
                                  }: Props) {
    const [title, setTitle] = useState(initialValues?.title ?? "");
    const [description, setDescription] = useState(initialValues?.description ?? "");
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState<string | null>(null);

    async function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
        e.preventDefault();

        const trimmedTitle = title.trim();
        if (!trimmedTitle) {
            setError("Title is required");
            return;
        }

        setSubmitting(true);
        setError(null);
        try {
            await onSubmit({ title: trimmedTitle, description: description.trim() });
            // success: the parent closes the form
        } catch (err) {
            setError(err instanceof Error ? err.message : "Something went wrong");
            setSubmitting(false);
        }
    }

    return (
        <form
            onSubmit={handleSubmit}
            className="flex flex-col gap-3 rounded-2xl bg-white/80 p-4 shadow-sm"
        >
            <input
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                maxLength={100}
                placeholder="Habit title"
                autoFocus
                className="rounded-lg border border-gray-300 px-3 py-2 outline-none focus:border-green-500"
            />
            <textarea
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                maxLength={500}
                rows={2}
                placeholder="Description (optional)"
                className="resize-none rounded-lg border border-gray-300 px-3 py-2 outline-none focus:border-green-500"
            />

            {error && <p className="text-sm text-red-600">{error}</p>}

            <div className="flex justify-end gap-2">
                <button
                    type="button"
                    onClick={onCancel}
                    disabled={submitting}
                    className="rounded-lg px-3 py-2 text-sm text-gray-600 hover:bg-gray-100 disabled:opacity-50"
                >
                    Cancel
                </button>
                <button
                    type="submit"
                    disabled={submitting}
                    className="rounded-lg bg-green-500 px-4 py-2 text-sm font-medium text-white hover:bg-green-600 disabled:opacity-50"
                >
                    {submitLabel}
                </button>
            </div>
        </form>
    );
}