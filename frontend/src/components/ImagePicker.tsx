import { useEffect, useRef, useState, type ChangeEvent } from "react";

const MAX_SIZE = 5 * 1024 * 1024;
const ALLOWED_TYPES = ["image/jpeg", "image/png"];

interface ImagePickerProps {
    file: File | null;
    onChange: (file: File | null) => void;
    disabled?: boolean;
}

export default function ImagePicker({ file, onChange, disabled }: ImagePickerProps) {
    const inputRef = useRef<HTMLInputElement>(null);
    const [error, setError] = useState<string | null>(null);
    const [previewUrl, setPreviewUrl] = useState<string | null>(null);

    // local preview: nothing is sent to the server
    useEffect(() => {
        if (!file) {
            setPreviewUrl(null);
            if (inputRef.current) inputRef.current.value = ""; // parent cleared the file
            return;
        }
        const url = URL.createObjectURL(file);
        setPreviewUrl(url);
        return () => URL.revokeObjectURL(url); // release memory
    }, [file]);

    function handleChange(e: ChangeEvent<HTMLInputElement>) {
        const selected = e.target.files?.[0] ?? null;
        setError(null);
        if (!selected) return;

        if (!ALLOWED_TYPES.includes(selected.type)) {
            setError("Only JPEG and PNG images are allowed");
            e.target.value = "";
            return;
        }
        if (selected.size > MAX_SIZE) {
            setError("Image must be smaller than 5 MB");
            e.target.value = "";
            return;
        }
        onChange(selected);
    }

    return (
        <div className="mt-2">
            <label
                className={`inline-block cursor-pointer rounded-full border px-4 py-1.5 text-sm text-gray-600 hover:bg-gray-50 ${
                    disabled ? "pointer-events-none opacity-50" : ""
                }`}
            >
                Add image
                <input
                    ref={inputRef}
                    type="file"
                    accept="image/jpeg,image/png"
                    onChange={handleChange}
                    disabled={disabled}
                    className="hidden"
                />
            </label>
            {error && <p className="mt-2 text-sm text-red-500">{error}</p>}
            {previewUrl && (
                <div className="relative mt-3 inline-block">
                    <img src={previewUrl} alt="Preview" className="max-h-64 rounded-lg" />
                    <button
                        type="button"
                        onClick={() => onChange(null)}
                        disabled={disabled}
                        className="absolute right-2 top-2 rounded-full bg-black/60 px-3 py-1 text-xs text-white"
                    >
                        Remove
                    </button>
                </div>
            )}
        </div>
    );
}