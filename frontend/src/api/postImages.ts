import type { PostResponse } from "./types.ts";
import {tokenStorage} from "./tokenStorage.ts";

const API_BASE: string = import.meta.env.VITE_API_URL ?? "";

export function resolveImageUrl(imageUrl: string | null): string | null {
    return imageUrl ? `${API_BASE}${imageUrl}` : null;
}

export async function uploadPostImage(postId: number, file: File): Promise<PostResponse> {
    const formData = new FormData();
    formData.append("image", file); // must match @RequestParam("image")

    const response = await fetch(`${API_BASE}/api/posts/${postId}/image`, {
        method: "PUT",
        // NO Content-Type here: the browser adds multipart/form-data + boundary
        headers: { Authorization: `Bearer ${tokenStorage.getAccess()}` },
        body: formData,
    });

    if (!response.ok) {
        const body = await response.json().catch(() => null);
        throw new Error(body?.message ?? "Failed to upload image");
    }
    return response.json();
}