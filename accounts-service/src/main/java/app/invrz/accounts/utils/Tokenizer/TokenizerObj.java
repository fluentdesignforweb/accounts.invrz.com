package app.invrz.accounts.utils.Tokenizer;

public class TokenizerObj {
    private String username;
    private String usertype;
    private String tokentype;
    private long timestamp;
    private int version;

    public TokenizerObj(String username, String usertype, String tokentype, long timestamp, int version) {
        this.username = username;
        this.usertype = usertype;
        this.tokentype = tokentype;
        this.timestamp = timestamp;
        this.version = version;
    }

    public String getUsername() { return username; }
    public String getUsertype() { return usertype; }
    public String getTokentype() { return tokentype; }
    public long getTimestamp() { return timestamp; }
    public int getVersion() { return version; }

    @Override
    public String toString() {
        return "TokenizerObj{" +
                "username='" + username + '\'' +
                ", usertype='" + usertype + '\'' +
                ", tokentype='" + tokentype + '\'' +
                ", timestamp=" + timestamp +
                ", version=" + version +
                '}';
    }
}
