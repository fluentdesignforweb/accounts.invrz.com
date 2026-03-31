package app.invrz.accounts.userpreference.contracts;

public class UserPreferenceResponse {
    private boolean success;
    private String message;
    private UserPreferenceResult data;

    public UserPreferenceResponse(boolean success, String message, UserPreferenceResult data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // Getters and Setters
    
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UserPreferenceResult getData() {
        return data;
    }

    public void setData(UserPreferenceResult data) {
        this.data = data;
    }
}
