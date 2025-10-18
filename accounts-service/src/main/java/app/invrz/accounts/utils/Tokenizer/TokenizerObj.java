package app.invrz.accounts.utils.Tokenizer;

public class TokenizerObj {
    private String username;
    private String usertype;
    private String tokentype;
    private long timestamp;

    public TokenizerObj(String username, String usertype, String tokentype, long timestamp) {
        this.username = username;
        this.usertype = usertype;
        this.tokentype = tokentype;
        this.timestamp = timestamp;
    }

    public String getUsername() { return username; }
    public String getUsertype() { return usertype; }
    public String getTokentype() { return tokentype; }
    public long getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return "TokenizerObj{" +
                "username='" + username + '\'' +
                ", usertype='" + usertype + '\'' +
                ", tokentype='" + tokentype + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
