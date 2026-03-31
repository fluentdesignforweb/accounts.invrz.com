package app.invrz.accounts.userprofile.contracts;

public class UserProfileResponse {
    private boolean success;
    private String message;
    private UserProfileResult data;
    private int viewLevel;

    public UserProfileResponse(boolean success, String message, UserProfileResult data, int viewLevel) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.viewLevel = viewLevel;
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

    public UserProfileResult getData() {
        return data;
    }

    public void setData(UserProfileResult data) {
        this.data = data;
    }

    public int getViewLevel() {
        return viewLevel;
    }

    public void setViewLevel(int viewLevel) {
        this.viewLevel = viewLevel;
    }
}
