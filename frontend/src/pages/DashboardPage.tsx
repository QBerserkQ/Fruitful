import ProfileCard from "../components/ProfileCard.tsx";
import {useCurrentUser} from "../context/AuthContext.tsx";
import {apiGetMyPosts} from "../api/posts.ts";

export const DashboardPage = ()=> {
    const user = useCurrentUser();
    return <ProfileCard user={user} email={user.email} isOwner={true} fetchPosts={apiGetMyPosts} />;
}