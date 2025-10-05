import { useState, useEffect } from 'react';

const Hooks = () => {
    const [avatarUrl, setAvatarUrl] = useState<string | null>(null);
    const [newPassword, setNewPassword] = useState<string>("");
    const [newEmail, setNewEmail] = useState<string>("");
    const [dob, setDob] = useState<string>("");
    const [isPasswordLess, setIsPasswordLess] = useState(false);
    const [name, setName] = useState<string>("");
    const [phoneNum, setPhoneNum] = useState<string>("");

    useEffect(() => {
        // Fetch user settings on component mount
        fetchUserSettings();
    }, []);

    const fetchUserSettings = async () => {
        try {
            const response = await fetch("/api/user/getusersettings", {
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${localStorage.getItem("invrzAccessToken")}`
                }
            });
            const data = await response.json();
            setAvatarUrl(data.avatarUrl);
            setIsPasswordLess(data.isPasswordLess);
            setNewEmail(data.email);
            setDob(data.dateOfBirth);
            setName(data.name);
            setPhoneNum(data.phoneNum);
        } catch (err) {
            console.error("Failed to fetch user settings", err);
        }
    };

    const logoutUser = async () => {
        try {
            await fetch("/api/logout", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${localStorage.getItem("invrzAccessToken")}`
                }
            });
            localStorage.removeItem("invrzAccessToken");
            location.reload();
        } catch (err) {
            console.error("Logout failed", err);
            localStorage.removeItem("invrzAccessToken"); // Still clean up
        }
    };

    const handleAvatarChange = async () => {
        const input = document.createElement('input');
        input.type = 'file';
        input.accept = 'image/*';
        input.onchange = async (e) => {
            const file = (e.target as HTMLInputElement).files?.[0];
            if (file) {
                const formData = new FormData();
                formData.append('avatar', file);
                try {
                    const response = await fetch('/api/user/avatar', {
                        method: 'POST',
                        headers: {
                            "Content-Type": "application/json",
                            "Authorization": `Bearer ${localStorage.getItem("invrzAccessToken")}`
                        },
                        body: formData
                    });
                    if (response.ok) {
                        const data = await response.json();
                        setAvatarUrl(data.avatarUrl);
                    }
                } catch (err) {
                    console.error("Failed to upload avatar", err);
                }
            }
        };
        input.click();
    };

    const handleEmailChange = () => {
        // Implement email change flow
        // Show user an alert notifying them email can be changed only once a month and this will log them out of all devices and ask for confirmation
        // If user confirms, navigate them to /twofa/userEmailId/changeEmail
    };

    const handlePasswordChange = () => {
        // Implement password change flow
        // Show user an alert notifying them this will log them out of all devices and ask for confirmation
        // If user confirms, navigate them to /twofa/userEmailId/changePassword
    };

    const saveDateOfBirth = () => {
        // Implement save date of birth flow
        // This simply makes a request at given endpoint. The endpoint should be rate limited for once a month
        // If rate limit is reached show user rate limit error
    };

    const handleAuthMethodToggle = async (checked: boolean) => {
        try {
            const response = await fetch('/api/user/setauthmethod', {
                method: 'POST',
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${localStorage.getItem("invrzAccessToken")}`,
                },
                body: JSON.stringify({ isPasswordLess: checked })
            });
            
            if (response.ok) {
                setIsPasswordLess(checked);
            }
        } catch (err) {
            console.error("Failed to toggle auth method", err);
        }
    };

    const handleLogoutAllDevices = async () => {
        try {
            await fetch('/api/logout/all', {
                method: 'POST',
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${localStorage.getItem("invrzAccessToken")}`
                }
            });
            localStorage.removeItem("invrzAccessToken");
            location.reload();
        } catch (err) {
            console.error("Failed to logout from all devices", err);
        }
    };

    return {
        avatarUrl,
        handleAvatarChange,
        isPasswordLess,
        handleAuthMethodToggle,
        logoutUser,
        handleLogoutAllDevices,
        newPassword,
        setNewPassword,
        handlePasswordChange,
        newEmail,
        setNewEmail,
        handleEmailChange,
        dob,
        setDob,
        saveDateOfBirth,
        name,
        setName,
        phoneNum,
        setPhoneNum
    };
};

export default Hooks;