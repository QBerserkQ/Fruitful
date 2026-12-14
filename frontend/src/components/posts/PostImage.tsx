import { useEffect, useState } from "react";
import { createPortal } from "react-dom";

interface PostImageProps {
    src: string;
    alt?: string;
}

export default function PostImage({ src, alt = "Post image" }: PostImageProps) {
    const [isOpen, setIsOpen] = useState(false);

    useEffect(() => {
        if (!isOpen) return;

        const onKeyDown = (e: KeyboardEvent) => {
            if (e.key === "Escape") setIsOpen(false);
        };
        window.addEventListener("keydown", onKeyDown);

        // lock page scroll while the overlay is open
        const prevOverflow = document.body.style.overflow;
        document.body.style.overflow = "hidden";

        return () => {
            window.removeEventListener("keydown", onKeyDown);
            document.body.style.overflow = prevOverflow;
        };
    }, [isOpen]);

    return (
        <>
            <img
                src={src}
                alt={alt}
                onClick={() => setIsOpen(true)}
                className="max-h-96 w-full cursor-pointer rounded-lg object-cover"
            />

            {isOpen &&
                createPortal(
                    <div
                        role="dialog"
                        aria-modal="true"
                        onClick={() => setIsOpen(false)}
                        className="fixed inset-0 z-50 flex items-center justify-center bg-black/90 p-4"
                    >
                        <button
                            type="button"
                            aria-label="Close"
                            onClick={() => setIsOpen(false)}
                            className="absolute right-4 top-4 rounded-full bg-white/10 px-3 py-1 text-2xl leading-none text-white hover:bg-white/20"
                        >
                            ×
                        </button>
                        <img
                            src={src}
                            alt={alt}
                            onClick={(e) => e.stopPropagation()}
                            className="max-h-full max-w-full object-contain"
                        />
                    </div>,
                    document.body
                )}
        </>
    );
}