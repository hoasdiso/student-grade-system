import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class VerifyHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = "$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi";
        System.out.println("Hash: " + hash);
        System.out.println("Matches 123456: " + encoder.matches("123456", hash));
        // Generate a new one
        String newHash = encoder.encode("123456");
        System.out.println("New hash: " + newHash);
        System.out.println("New matches 123456: " + encoder.matches("123456", newHash));
    }
}
