public class EncryptionService {

    // Basic Caesar cipher encryption
    public static String encryptCaesar(String text, int key) {
        StringBuilder sb = new StringBuilder();
        key = key % 26;
        for (char c : text.toCharArray()) {
            if (c >= 'a' && c <= 'z') {
                int base = 'a';
                char enc = (char) (base + (c - base + key + 26) % 26);
                sb.append(enc);
            } else if (c >= 'A' && c <= 'Z') {
                int base = 'A';
                char enc = (char) (base + (c - base + key + 26) % 26);
                sb.append(enc);
            } else {
                // keep non-letters as-is
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String decryptCaesar(String text, int key) {
        // Decryption is just encryption with negative key
        return encryptCaesar(text, -key);
    }
}
