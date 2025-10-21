import { useState, useEffect } from 'react';
const apiUrl = import.meta.env.VITE_URL;

const Hooks = () => {
    const [avatarUrl, setAvatarUrl] = useState<string | null>(null);
    const [newPassword, setNewPassword] = useState<string>("");
    const [email, setEmail] = useState<string>("defaultemail@domain");
    const [age, setAge] = useState<string>("21");
    const [isPasswordLess, setIsPasswordLess] = useState(true);
    const [isVerified, setIsVerified] = useState(true);
    const [name, setName] = useState<string>("Default Name");
    const [phoneNum, setPhoneNum] = useState<string>("2235624623");

    const [respData, setDataJson] = useState<any>(null);
    const [currData, setCurrData] = useState<any>(null);

    useEffect(() => {
        fetchUserSettings();
    }, []);

    const fetchUserSettings = async () => {
        try {
            const response = await fetch(apiUrl + "/api/userprofile/profile", {
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${localStorage.getItem("invrzAccessToken")}`
                }
            });
            const data = await response.json();
            setDataJson(data);
            setCurrData(data);
            setIsVerified(data.isVerified);
            setAvatarUrl(data.avatarUrl);
            setIsPasswordLess(data.isPasswordLess);
            setEmail(data.email);
            setAge(data.dateOfBirth);
            setName(data.name);
            setPhoneNum(data.phoneNum);
        } catch (err) {
            console.error("Failed to fetch user settings", err);
        }
    };

    const logoutUser = async () => {
        try {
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

    const handleBasicSettingsChange = () => {
        // Implement save basic settings logic here
        // Make an api call to save currData
    };

    const handleAgeChange = (age: string) => {
        setAge(age);
        let newData = { ...currData };
        newData.age = age;
        setCurrData(newData);
    };

    const handleNameChange = (name: string) => {
        setName(name);
        let newData = { ...currData };
        newData.name = name;
        setCurrData(newData);
    };

    const handleAuthMethodToggle = (checked: boolean) => {
        setIsPasswordLess(checked);
        let newData = { ...currData };
        newData.isPasswordLess = checked;
        setCurrData(newData);
    };

    const handleLogoutAllDevices = async () => {
        // Introduce a version field in user entity and token object
        // While validating tokens, check if token version matches user entity version
        // On logout from all devices, increment the version in user entity, effectively invalidating all existing tokens
        try {
            const token = localStorage.getItem("invrzAccessToken");
            const response = await fetch(apiUrl + "/api/twofa/logout-all", {
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                }
            });
            if(response.ok){
                alert("Logout from all devices successful, please login again.");
                localStorage.removeItem("invrzAccessToken");
                location.reload();
            }else{
                alert("Failed to logout from all devices");
                throw new Error("Failed to logout from all devices");
            }
        } catch (err) {
            console.error("Failed to logout from all devices", err);
        }
    };

    const goBack = () => {
        window.history.back();
    };

    return {
        avatarUrl,
        handleBasicSettingsChange,
        handleAvatarChange,
        isPasswordLess,
        isVerified,
        handleAuthMethodToggle,
        logoutUser,
        handleLogoutAllDevices,
        newPassword,
        setNewPassword,
        email,
        setEmail,
        age,
        setAge,
        handleAgeChange,
        name,
        setName,
        handleNameChange,
        phoneNum,
        setPhoneNum,
        goBack,
        currData,
        respData,
    };
};

export default Hooks;