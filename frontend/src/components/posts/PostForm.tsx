import { useState } from "react";
import { apiCreatePost } from "../../api/posts.ts";
import { uploadPostImage } from "../../api/postImages.ts"; // ADAPT: the file where you put uploadPostImage
import type { PostResponse } from "../../api/types.ts";
import ImagePicker from "../ImagePicker.tsx";

const MAX_LENGTH = 5000;   // same limit as the backend

interface PostFormProps {
    onCreated: (post: PostResponse) => void;
}

export default function PostForm({ onCreated }: PostFormProps) {
    const [content, setContent] = useState("");
    const [image, setImage] = useState<File | null>(null);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState<string | null>(null);
    // set when the post exists on the server but its image upload failed
    const [createdPost, setCreatedPost] = useState<PostResponse | null>(null);

    const trimmed = content.trim();
    const canSubmit =
        (createdPost !== null || (trimmed.length > 0 && content.length <= MAX_LENGTH)) && !submitting;

    function finish(post: PostResponse) {
        onCreated(post);
        setContent("");   // clear only after success, so the text is not lost on error
        setImage(null);
        setCreatedPost(null);
        setError(null);
    }

    async function handleSubmit() {
        if (!canSubmit) return;
        setSubmitting(true);
        setError(null);

        let post: PostResponse;
        try {
            post = createdPost ?? (await apiCreatePost({ content: trimmed }));
        } catch (e) {
            setError(e instanceof Error ? e.message : "Failed to create post");
            setSubmitting(false);
            return;
        }

        if (!image) {
            finish(post);
            setSubmitting(false);
            return;
        }

        setCreatedPost(post); // remember it, so "Retry" does not create a duplicate
        try {
            finish(await uploadPostImage(post.id, image));
        } catch (e) {
            setError(
                `Post was created, but the image failed: ${
                    e instanceof Error ? e.message : "unknown error"
                }`
            );
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <div className="mb-6 rounded-2xl border bg-white p-4">
            <textarea
                value={content}
                onChange={(e) => setContent(e.target.value)}
                disabled={createdPost !== null}
                placeholder="What's on your mind?"
                rows={3}
                className="w-full resize-none rounded-lg border p-3 text-gray-800 outline-none focus:border-purple-500 disabled:bg-gray-50"
            />

            <ImagePicker file={image} onChange={setImage} disabled={submitting} />

            <div className="mt-2 flex items-center justify-between">
                <span className={`text-xs ${content.length > MAX_LENGTH ? "text-red-500" : "text-gray-400"}`}>
                    {content.length} / {MAX_LENGTH}
                </span>
                <div className="flex gap-2">
                    {createdPost && !submitting && (
                        <button
                            onClick={() => finish(createdPost)}
                            className="rounded-full border px-5 py-2 text-sm font-medium text-gray-600 hover:bg-gray-50"
                        >
                            Skip image
                        </button>
                    )}
                    <button
                        onClick={() => void handleSubmit()}
                        disabled={!canSubmit}
                        className="rounded-full bg-purple-800 px-5 py-2 text-sm font-medium text-white hover:bg-purple-700 disabled:opacity-50"
                    >
                        {submitting ? "Posting..." : createdPost ? "Retry image" : "Post"}
                    </button>
                </div>
            </div>
            {error && <p className="mt-2 text-sm text-red-500">{error}</p>}
        </div>
    );
}