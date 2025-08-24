import { getCurrentUserId } from "@/utils/userUtils";
import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

const OAuthCallback = () => {
    const navigate = useNavigate();

    useEffect(() => {
        const params = new URLSearchParams(window.location.search);
        const needRegister = params.get("error");
        console.log(needRegister);

        if (!needRegister) {
            const token = params.get("token");
            const refreshToken = params.get("refreshToken");
            const user = {
                username: params.get("username"),
                roles: params.get("roles")?.split(","),
                email: params.get("email"),
            };
            if (token && refreshToken) {
                localStorage.setItem("accessToken", token);
                localStorage.setItem("refreshToken", refreshToken);
                localStorage.setItem("user", JSON.stringify(user));
                getCurrentUserId();
                navigate("/customer/service");
            } else {
                navigate("/login");
            }
        } else {
            navigate("/register");
            toast.info(
                "Your email account has not yet registered, please register by your email"
            );
        }
    }, []);

    return <p></p>;
};

export default OAuthCallback;
