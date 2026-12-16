import { useEffect, useState } from "react";
import { apiFollow, apiUnfollow, getUserProfile } from "../api/users.ts";
import type { UserProfile } from "../api/types.ts";

interface FollowStatsProps {
    userId: number;
    isOwner: boolean;
    initial?: UserProfile;
}

export default function FollowStats({ userId, isOwner, initial }: FollowStatsProps) {
    const [profile, setProfile] = useState<UserProfile | null>(initial ?? null);
    const [pending, setPending] = useState(false);
    const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        if (initial) return;

        let cancelled = false;
        getUserProfile(userId)
            .then((data) => {
                if (!cancelled) setProfile(data);
            })
            .catch(() => {
                if (!cancelled) setError("Couldn't load followers");
            });

        return () => {
            cancelled = true;
        };
    }, [userId, initial]);

    async function toggleFollow() {
        if (!profile) return;
        const follow = !profile.followedByMe;
        setPending(true);
        setError(null);

        try {
            await (follow ? apiFollow(userId) : apiUnfollow(userId));
            setProfile({
                ...profile,
                followedByMe: follow,
                followersCount: profile.followersCount + (follow ? 1 : -1),
            });
        } catch {
            setError("Something went wrong, try again");
        } finally {
            setPending(false);
        }
    }

    return (
        <>
            <span><b className="mr-1 text-lg text-gray-900">{profile?.followersCount ?? "–"}</b>Followers</span>
            <span><b className="mr-1 text-lg text-gray-900">{profile?.followingCount ?? "–"}</b>Following</span>

            {error && <span className="text-red-500">{error}</span>}

            {!isOwner && profile && (
                <button
                    onClick={() => void toggleFollow()}
                    disabled={pending}
                    className={`ml-auto rounded-full border px-5 py-1.5 font-medium disabled:opacity-50 ${
                        profile.followedByMe
                            ? "bg-white text-gray-700 hover:bg-gray-100"
                            : "border-purple-800 bg-purple-800 text-white hover:bg-purple-900"
                    }`}
                >
                    {profile.followedByMe ? "Unfollow" : "Follow"}
                </button>
            )}
        </>
    );
}