import { Link } from "react-router-dom";

interface UserLinkProps {
    userId: number;
    username: string;
    className?: string;
}

export default function UserLink({ userId, username, className }: UserLinkProps) {
    return (
        <Link
            to={`/users/${userId}`}
            onClick={(e) => e.stopPropagation()}
            className={className ?? "font-semibold hover:underline"}
        >
            {username}
        </Link>
    );
}