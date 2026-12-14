import { resolveImageUrl } from "../../api/postImages.ts"; // ADAPT

export default function PostImage({ imageUrl }: { imageUrl: string | null }) {
    const src = resolveImageUrl(imageUrl);
    if (!src) return null;
    return (
        <img
            src={src}
            alt="Post attachment"
            loading="lazy"
            className="mt-3 max-h-96 w-full rounded-lg object-cover"
        />
    );
}