import {useCallback, useEffect, useState} from "react";
import {Navigate, useParams} from "react-router-dom";
import ProfileCard from "../components/ProfileCard.tsx";
import {apiGetUserPosts} from "../api/posts.ts";
import { getUserProfile } from "../api/users.ts";
import type { UserProfile } from "../api/types.ts";
import {useCurrentUser} from "../context/AuthContext.tsx";

export const UserProfilePage = () => {
    const { id } = useParams();
    const userId = Number(id);
    const currentUser = useCurrentUser();
    const isOwnProfile = userId === currentUser.id;

    const [user, setUser] = useState<UserProfile | null>(null);
    const [error, setError] = useState<string | null>(null);

    const fetchPosts = useCallback(
        (page: number, size: number) => apiGetUserPosts(userId, page, size),
        [userId]
    );

    useEffect(() => {
        if (isOwnProfile) return;
        if (Number.isNaN(userId)) {
            setError("User not found");
            return;
        }

        let cancelled = false;
        setUser(null);
        setError(null);

        getUserProfile(userId)
            .then((data) => {
                if (!cancelled) setUser(data);
            })
            .catch(() => {
                if (!cancelled) setError("User not found");
            });

        return () => {
            cancelled = true;
        };
    }, [userId]);

    if (isOwnProfile) return <Navigate to="/" replace />
    if (error) return <p>{error}</p>;
    if (!user || user.id !== userId) return <p>Loading profile...</p>;

    return (
        <ProfileCard key={userId} user={user} profile={user} isOwner={false} fetchPosts={fetchPosts}/>
    );
};