import { useState, useEffect } from 'react';
const apiUrl = import.meta.env.VITE_URL;

const Hooks = () => {
    const [avatarUrl, setAvatarUrl] = useState<string | null>(null);
    const [newPhone, setNewPhone] = useState<string>("");
    const [email, setEmail] = useState<string>("saurav.saurav7@gmail.com");
    const [age, setAge] = useState<string>("21");
    const [isPasswordLess, setIsPasswordLess] = useState(true);
    const [isVerified, setIsVerified] = useState(true);
    const [name, setName] = useState<string>("Default Name");
    const [phoneNum, setPhoneNum] = useState<string>("2235624623");
    const [isPhoneVerified, setIsPhoneVerified] = useState<boolean>(false);
    const [createdAt, setCreatedAt] = useState<string | null>(null);
    const [lastLoginAt, setLastLoginAt] = useState<string | null>(null);

    const [respData, setDataJson] = useState<any>(null);
    const [currData, setCurrData] = useState<any>(null);

    useEffect(() => {
        fetchUserSettings();
    }, []);

    const fetchUserSettings = async () => {
        try {
            const response = await fetch(apiUrl + "/api/userprofile/profile?username=" + email, {
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${localStorage.getItem("invrzAccessToken")}`
                }
            });
            const data = await response.json();
            setDataJson(data);
            setCurrData(data);
            setName(data.name);
            setAge(data.age);
            setAvatarUrl(data.profilePictureUrl);
            setPhoneNum(data.phoneNumber);
            setNewPhone(data.phoneNumber);
            setEmail(data.email);
            setIsVerified(data.verified);
            setCreatedAt(data.createdAt);
            setLastLoginAt(data.lastLoginAt);
            setIsPasswordLess(data.passwordless);
            setIsPhoneVerified(data.phoneVerified);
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
        input.accept = 'image/*'; // Accept only image files

        input.onchange = async (e) => {
            const file = (e.target as HTMLInputElement).files?.[0];
            if (!file) return;

            // Check if file size exceeds limit (e.g., 2MB)
            const MAX_FILE_SIZE = 2 * 1024 * 1024; // 2MB
            if (file.size > MAX_FILE_SIZE) {
                alert("File is too large. Please select an image smaller than 2MB.");
                return;
            }

            // Check file type
            const validImageTypes = ['image/jpeg', 'image/png', 'image/gif'];
            if (!validImageTypes.includes(file.type)) {
                alert("Invalid file type. Please select a JPG, PNG, or GIF image.");
                return;
            }

            const reader = new FileReader();

            reader.onload = () => {
                const base64String = reader.result as string;

                // Update avatar preview
                setAvatarUrl(base64String);

                // Update currData with new profilePictureUrl
                let updatedData = { ...currData };
                updatedData.profilePictureUrl = base64String;
                setCurrData(updatedData);
            };

            reader.onerror = () => {
                console.error("Failed to read avatar file.");
                alert("An error occurred while processing the image.");
            };

            reader.readAsDataURL(file); // Convert file to base64
        };

        input.click();
    };

    const handleBasicSettingsChange = async () => {
        const token = localStorage.getItem("invrzAccessToken");

        const updatedFields: any = {
            // always required
            username: currData.username,

            name: currData.name !== respData.name ? currData.name : null,
            age: currData.age !== respData.age ? currData.age : null,
            passwordless: currData.passwordless !== respData.passwordless ? currData.passwordless : null,
            profilePictureUrl: currData.profilePictureUrl !== respData.profilePictureUrl ? currData.profilePictureUrl : null,

            // These are not editable in basic settings flow — always send as null
            password: null,
            phoneNumber: null
        };

        try {
            const response = await fetch(apiUrl + "/api/userprofile/update-profile", {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify(updatedFields)
            });

            const data = await response.json();

            if (response.ok && data.success) {
                alert("Profile updated successfully.");
                setDataJson(data);      // refresh baseline response
                setCurrData(data);      // updated user data                    
                setName(data.name);
                setAge(data.age);
                setAvatarUrl(data.profilePictureUrl);
                setPhoneNum(data.phoneNumber);
                setNewPhone(data.phoneNumber);
                setEmail(data.email);
                setIsVerified(data.verified);
                setCreatedAt(data.createdAt);
                setLastLoginAt(data.lastLoginAt);
                setIsPasswordLess(data.passwordless);
                setIsPhoneVerified(data.phoneVerified);
            } else {
                console.error("Update failed:", data.message || "Unknown error");
                alert("Update failed: " + (data.message || "Unknown error"));
            }

        } catch (err) {
            console.error("Profile update request failed", err);
            alert("Network or server error while updating profile.");
        }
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
        newData.passwordless = checked;
        setCurrData(newData);
    };

    const handlePhoneNumChange = (number: string) => {
        setNewPhone(number);
    };

    const verifyNewPhoneNumber = async () => {
        try{
            // Disable submit button to prevent multiple submissions and show loading state
            document.getElementById("phonenumberupdatebutton")!.setAttribute("disabled", "true");
            document.getElementById("phonenumberupdatebutton")!.innerText = "Verifying Phone Number...";

            const updatePhoneNumberBody = {
                username: email,
                phoneNumber: newPhone,
    
                name: null,
                age: null,
                passwordless: null,
                profilePictureUrl: null,
                password: null,
            }
        
            const token = localStorage.getItem("invrzAccessToken");

            const response = await fetch(apiUrl + "/api/userprofile/verify-phone-number", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                },
                body: JSON.stringify(updatePhoneNumberBody)
            });

            const data = await response.json();

            if (response.ok && data.success) {
                // Handle successful phone number verification, e.g., redirect to twofascreen with phone number as user
                if(data.phoneNumber){
                    location.replace(`/twofa/${data.phoneNumber}`)
                }
            } else {
                console.error("Update failed:", data.message || "Unknown error");
                alert("Update failed: " + (data.message || "Unknown error"));
                
                document.getElementById("phonenumberupdatebutton")!.removeAttribute("disabled");
            }
        } catch (err) {
            console.error("Login error:", err);
        }
    }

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
        isPhoneVerified,
        lastLoginAt,
        createdAt,
        handleAuthMethodToggle,
        logoutUser,
        handleLogoutAllDevices,
        newPhone,
        setNewPhone,
        email,
        setEmail,
        age,
        setAge,
        handleAgeChange,
        name,
        setName,
        handleNameChange,
        handlePhoneNumChange,
        verifyNewPhoneNumber,
        phoneNum,
        setPhoneNum,
        goBack,
        currData,
        respData,
        setIsPhoneVerified,
    };
};

export default Hooks;